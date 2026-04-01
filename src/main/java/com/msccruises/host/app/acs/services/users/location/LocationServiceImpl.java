package com.msccruises.host.app.acs.services.users.location;

import com.msccruises.host.app.acs.config.client.pelago.commons.CommonsProxy;
import com.msccruises.host.app.acs.config.client.pelago.commons.dto.PortDto;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.ShipItineraryProxy;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto.ShipPortTimelineDto;
import com.msccruises.host.app.acs.config.client.pelago.travel.TravelProxy;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.services.users.location.cache.UserLocationRepository;
import com.msccruises.host.app.acs.services.users.location.dto.AddressInfo;
import com.msccruises.host.app.acs.services.users.location.dto.LocationType;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import com.msccruises.host.app.acs.services.users.location.properties.LocationProperties;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Point;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static com.msccruises.host.app.acs.services.users.location.TimeUtils.isBetween;

@Slf4j
@Component
@AllArgsConstructor
public class LocationServiceImpl implements UserLocationService {
    private static final UUID SEA_PORT = UUID.fromString("6B6B1772-DBED-44E0-AE85-3BE1D4D8EC37");

    private final LocationProperties properties;
    private final EmergencyNumberResolver emergencyNumberResolver;

    private final ShipItineraryProxy shipItineraryProxy;
    private final CommonsProxy commonsProxy;
    private final TravelProxy travelProxy;

    private final UserRepository userRepository;
    private final UserLocationRepository userLocationRepository;

    private static Point getPortCoordinates(PortDto port) {
        final var latitude = port.getLatitude();
        final var longitude = port.getLongitude();

        if (latitude == null || longitude == null)
            return null;

        return new Point(latitude, port.getLongitude());
    }

    @NonNull
    @Override
    public UserLocationInfo getUserLocation(@NonNull UUID uiBusinessUnit, @NonNull UUID uiUser) {
        final var user = userRepository.findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found"));

        return getUserLocation(uiBusinessUnit, user);
    }


    @NonNull
    @Override
    public UserLocationInfo getUserLocation(@NonNull UUID uiBusinessUnit, @NonNull User user) {
        final var uiUser = user.getId();
        final var cachedUserLocationInfo = userLocationRepository.get(uiUser);

        if (cachedUserLocationInfo != null)
            return cachedUserLocationInfo;

        final UserLocationInfo userLocationInfo = computeUserLocationInfo(uiBusinessUnit, user);

        if (userLocationInfo.getExpire() != null)
            userLocationRepository.save(uiUser, userLocationInfo);

        return userLocationInfo;
    }

    @NonNull
    private UserLocationInfo computeUserLocationInfo(@NonNull UUID uiBusinessUnit, @NonNull User user) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null) {
            log.info("User {} is not a host, returning unknown location", user.getId());
            return UserLocationInfo.unknown();
        }

        final var engagement = getClosestEngagement(hostUserInfo.getEngagements());
        if (engagement == null) {
            log.info("User {} has no engagement, returning unknown location", user.getId());
            return UserLocationInfo.atHome(emergencyNumberResolver.getNumber(uiBusinessUnit));
        }

        final var subLocationType = computeSubLocationType(engagement);
        if (SubLocation.ASHORE.equals(subLocationType))
            return UserLocationInfo.atHome(emergencyNumberResolver.getNumber(uiBusinessUnit));

        final var locationInfo = getLocationInfo(engagement.getUiShip(), subLocationType);
        final var portAgency = getPortAgency(locationInfo.uiPort());

        return new UserLocationInfo(
                locationInfo.locationType(),
                engagement.getUiShip(),
                engagement.getShipName(),
                locationInfo.uiPort(),
                locationInfo.portName(),
                locationInfo.portCode(),
                locationInfo.countryName(),
                locationInfo.portCoordinates(),
                getEmergencyNumber(uiBusinessUnit, subLocationType),
                locationInfo.expire(),
                engagement.getCheckIn(),
                engagement.getCheckOut(),
                portAgency);
    }

    private AddressInfo getPortAgency(UUID uiPort) {
        if (uiPort == null)
            return null;
        try {
            final var response = travelProxy.getAgencyByUiPort(uiPort);
            if (response == null || response.getResult() == null)
                return null;

            final var agency = response.getResult();
            final var agencyDto = new AddressInfo();

            agencyDto.setAddress(agency.getAddress());
            agencyDto.setPostalCode(agency.getPostalCode());
            agencyDto.setCity(agency.getCity());
            agencyDto.setTelephoneNumber(agency.getPhoneContact());
            agencyDto.setEmail(agency.getEmail());

            return agencyDto;
        } catch (Exception e) {
            log.error("Error while getting port agency for port with ui " + uiPort, e);
            return null;
        }
    }

    private @NonNull LocationInfo getLocationInfo(@NonNull UUID uiShip, SubLocation subLocation) {
        final var itinerary = getNearestShipPortTimeline(uiShip);
        if (itinerary == null)
            return LocationInfo.unknown(properties.getDefaultCacheDuration());


        if (itinerary.getPort() == null || itinerary.getPort().getUiPort() == null)
            return LocationInfo.unknown(properties.getDefaultCacheDuration());

        final var port = getPort(itinerary.getPort().getUiPort());
        if (port == null)
            return LocationInfo.unknown(properties.getDefaultCacheDuration());

        final var uiPort = port.getUiPort();
        final var portName = port.getDescription();
        final var portCode = port.getIso23();
        final var country = port.getCountry();
        final var countryName = country == null ? null : country.getDescription();
        final var portCoordinates = getPortCoordinates(port);

        if (SubLocation.PRE_EMBARK.equals(subLocation))
            return new LocationInfo(
                    uiPort,
                    portName,
                    portCode,
                    countryName,
                    portCoordinates,
                    LocationType.BOARDING,
                    properties.getDefaultCacheDuration());

        final var fineLocation = getFineLocation(itinerary, port.getUiPort());
        return new LocationInfo(
                port.getUiPort(),
                portName,
                portCode,
                countryName,
                portCoordinates,
                fineLocation.locationType(),
                fineLocation.expire());
    }

    private PortDto getPort(@NonNull UUID uiPort) {
        try {
            return commonsProxy.getPortByUi(uiPort);
        } catch (Exception e) {
            log.error("Error while getting port with ui " + uiPort, e);
            return null;
        }
    }

    @NonNull
    private FineLocation getFineLocation(ShipPortTimelineDto itinerary, UUID uiPort) {
        if (SEA_PORT.equals(uiPort))
            return new FineLocation(LocationType.AT_SEA, properties.getDefaultCacheDuration());

        final var arrival = itinerary.getUtcArrival();
        final var departure = itinerary.getUtcDeparture();
        final var endOfTheDay = itinerary.getUtcEndOfDay();
        if (arrival == null || departure == null || endOfTheDay == null)
            return new FineLocation(LocationType.AT_PORT, properties.getDefaultCacheDuration());

        final var now = OffsetDateTime.now(ZoneId.of("UTC")).toLocalDateTime();
        if (now.isBefore(arrival))
            return new FineLocation(LocationType.AT_SEA, Duration.between(now, arrival));
        else if (now.isAfter(departure))
            return new FineLocation(LocationType.AT_SEA, Duration.between(now, endOfTheDay));
        else return new FineLocation(LocationType.AT_PORT, Duration.between(now, departure));
    }

    private @Nullable Engagement getClosestEngagement(@NonNull List<Engagement> engagements) {
        if (engagements.isEmpty())
            return null;

        final var today = LocalDate.now();

        Engagement closestEngagement = null;
        long minimumDistance = Long.MAX_VALUE;

        for (Engagement currentEngagement : engagements) {
            final var checkIn = currentEngagement.getCheckIn();
            final var checkOut = currentEngagement.getCheckOut();

            if (!today.isBefore(checkIn) && !today.isAfter(checkOut))
                return currentEngagement;

            long currentDistance = Math.min(
                    Math.abs(ChronoUnit.DAYS.between(today, checkIn)),
                    Math.abs(ChronoUnit.DAYS.between(today, checkOut)));

            if (currentDistance < minimumDistance) {
                minimumDistance = currentDistance;
                closestEngagement = currentEngagement;
            }
        }

        return closestEngagement;
    }

    @NonNull
    private SubLocation computeSubLocationType(@NonNull Engagement engagement) {
        final var today = LocalDate.now();
        final var checkIn = engagement.getCheckIn();
        final var checkOut = engagement.getCheckOut();
        final var boardingLowerBound = checkIn.minus(properties.getBoarding().getLower());
        final var boardingUpperBound = checkIn.plus(properties.getBoarding().getUpper());
        final var landingLowerBound = checkOut.minus(properties.getLanding().getLower());
        final var landingUpperBound = checkOut.plus(properties.getLanding().getUpper());

        if (!today.isBefore(boardingLowerBound) && today.isBefore(checkIn))
            return SubLocation.PRE_EMBARK;
        else if (!today.isBefore(checkIn) && today.isBefore(boardingUpperBound))
            return SubLocation.POST_EMBARK;
        else if (!today.isBefore(boardingUpperBound) && today.isBefore(landingLowerBound))
            return SubLocation.ON_BOARD;
        else if (!today.isBefore(landingLowerBound) && today.isBefore(checkOut))
            return SubLocation.PRE_DISEMBARK;
        else if (!today.isBefore(checkOut) && today.isBefore(landingUpperBound))
            return SubLocation.POST_DISEMBARK;
        else
            return SubLocation.ASHORE;
    }

    private ShipPortTimelineDto getNearestShipPortTimeline(UUID uiShip) {
        final var now = OffsetDateTime.now(ZoneId.of("UTC")).toLocalDateTime();
        final var today = now.toLocalDate();

        List<ShipPortTimelineDto> timelines;
        try {
            timelines = shipItineraryProxy.getShipPortTimeline(uiShip,
                    today.minusDays(1),
                    today.plusDays(1));
        } catch (Exception e) {
            log.error("Error while getting ship port timeline for ship with ui " + uiShip, e);
            return null;
        }

        if (timelines == null || timelines.isEmpty())
            return null;

        long bestMatchDistance = Long.MAX_VALUE;
        ShipPortTimelineDto bestMatch = null;
        for (ShipPortTimelineDto timeline : timelines) {
            final var utcStartOfDay = timeline.getUtcStartOfDay();
            final var utcEndOfDay = timeline.getUtcEndOfDay();
            if (utcStartOfDay != null && utcEndOfDay != null
                && isBetween(now, utcStartOfDay, utcEndOfDay))
                return timeline;

            final var distance = Math.abs(Period.between(today, timeline.getDate()).getDays());
            if (bestMatch == null || distance < bestMatchDistance) {
                bestMatch = timeline;
                bestMatchDistance = distance;
            }
        }

        return bestMatch;
    }

    private String getEmergencyNumber(@NonNull UUID uiBusinessUnit, @NonNull SubLocation subLocation) {
        if (subLocation.isNeedsEmergencyNumber())
            return emergencyNumberResolver.getNumber(uiBusinessUnit);

        return null;
    }

    @Getter
    @AllArgsConstructor
    private enum SubLocation {
        PRE_EMBARK(true, false), //between boardingLowerBound and checkIn
        POST_EMBARK(true, true), //between checkIn and boardingUpperBound
        ON_BOARD(false, true), //between boardingUpperBound and landingLowerBound
        PRE_DISEMBARK(false, true), //between landingLowerBound and checkOut
        POST_DISEMBARK(true, false), //between checkOut and landingUpperBound
        ASHORE(false, false); //between checkOut and landingUpperBound

        private final boolean needsEmergencyNumber;
        private final boolean isOnBoard;
    }

    private record LocationInfo(
            UUID uiPort,
            String portName,
            String portCode,
            String countryName,
            Point portCoordinates,
            LocationType locationType,
            Duration expire) {

        private LocationInfo(UUID uiPort, String portName, String portCode, String countryName, Point portCoordinates, LocationType locationType, Duration expire) {
            this.uiPort = uiPort;
            this.portName = portName;
            this.portCode = portCode;
            this.countryName = countryName;
            this.portCoordinates = "ZZXXX".equals(portCode) ? null : portCoordinates;
            this.locationType = locationType;
            this.expire = expire;
        }

        public LocationInfo(LocationType locationType, Duration expire) {
            this(null, null, null, null, null, locationType, expire);
        }

        public static LocationInfo unknown(Duration expire) {
            return new LocationInfo(LocationType.UNKNOWN, expire);
        }
    }

    private record FineLocation(
            LocationType locationType,
            Duration expire) {
    }
}
