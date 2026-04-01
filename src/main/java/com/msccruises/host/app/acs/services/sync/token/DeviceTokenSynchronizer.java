package com.msccruises.host.app.acs.services.sync.token;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.services.sync.token.in.UserDeviceToken;
import com.msccruises.host.app.acs.services.sync.token.in.UserDevices;
import com.msccruises.host.app.acs.services.sync.token.out.Device;
import com.msccruises.host.app.acs.services.sync.token.out.Platform;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import com.msccruises.host.app.commons.properties.CommonsProperties;
import com.msccruises.host.app.commons.properties.Environment;
import lombok.extern.slf4j.Slf4j;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
public class DeviceTokenSynchronizer {
    public static final String TOKEN_SYNC = "Token Sync";

    private final MongoTemplate inMongo;
    private final MongoTemplate outMongo;
    private final UserRepository userRepository;

    public DeviceTokenSynchronizer(UserRepository userRepository,
                                   @Value("${spring.data.mongodb.uri}") String mongoUri,
                                   CommonsProperties commonsProperties) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        final var environment = commonsProperties.getEnvironment();
        final var isLower = Environment.UAT.equals(environment) || Environment.LOCAL.equals(environment);
        final var inMongoDatabase = isLower ? "uat-pushdevice-store" : "pushdevice-store";
        final var outMongoDatabase = isLower ? "hs-notification-center-uat" : "hs-notification-center";

        this.inMongo = new MongoTemplate(MongoClients.create(settings), inMongoDatabase);
        this.outMongo = new MongoTemplate(MongoClients.create(settings), outMongoDatabase);
        this.userRepository = userRepository;
    }

    public static String computeMd5Hex(String string) {
        try {
            var messageDigest = MessageDigest.getInstance("MD5");
            byte[] digest = messageDigest.digest(string.getBytes());
            var sb = new StringBuilder();
            for (byte b : digest)
                sb.append(String.format("%02x", b));

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    private static boolean hasPlatform(UserDeviceToken d) {
        try {
            Platform.fromString(d.getPlatform());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Async
    public void synkDeviceToken() {
        LoggingUtils.logRetrievingAsset(TOKEN_SYNC);
        final var devicesByEmployee = inMongo.findAll(UserDevices.class)
                .stream()
                .filter(d -> d.getEmployeeId() != null)
                .filter(d -> d.getEmployeeId() > 4)
                .collect(Collectors.toMap(
                        UserDevices::getEmployeeId,
                        UserDevices::getDevicesToken,
                        (list1, list2) -> {
                            final var merged = new ArrayList<>(list1);
                            merged.addAll(list2);
                            return merged;
                        }
                ));

        LoggingUtils.logAssetRetrieved(TOKEN_SYNC, devicesByEmployee.size());

        final var devices = userRepository
                .findBaseInfoByEmployeeIds(devicesByEmployee.keySet())
                .stream()
                .filter(u -> u.getId() != null)
                .filter(u -> u.getHostUserInfo() != null)
                .filter(u -> u.getHostUserInfo().getUiEmployee() != null)
                .filter(u -> u.getHostUserInfo().getEmployeeId() != null)
                .filter(u -> devicesByEmployee.containsKey(u.getHostUserInfo().getEmployeeId()))
                .map(u -> new UserRecord(u, clean(devicesByEmployee.get(u.getHostUserInfo().getEmployeeId()))))
                .filter(u -> !u.devicesToken().isEmpty())
                .flatMap(this::toDevices)
                .filter(Objects::nonNull)
                .toList();

        LoggingUtils.logAssetRetrieved(TOKEN_SYNC, devices.size());

        LoggingUtils.logFirstStage(TOKEN_SYNC);
        final var total = devices.size();
        for (int i = 0; i < total; i++) {
            final var query = new Query().addCriteria(where("_id").is(devices.get(i).getId()));
            final var alreadyExists = outMongo.exists(query, Device.class);
            if (!alreadyExists)
                outMongo.save(devices.get(i));
            LoggingUtils.logStage(TOKEN_SYNC, i, total);
        }

        LoggingUtils.logLastStage(TOKEN_SYNC);
    }

    private Stream<Device> toDevices(UserRecord userRecord) {
        return userRecord
                .devicesToken()
                .stream()
                .map(dt -> toDevice(userRecord, dt));
    }

    private Device toDevice(UserRecord userRecord, UserDeviceToken userDeviceToken) {
        final var id = computeMd5Hex(userDeviceToken.getDeviceId());
        if (id == null)
            return null;

        return new Device(
                id,
                userDeviceToken.getDeviceId(),
                userRecord.id(),
                userRecord.uiEmployee(),
                userRecord.employeeId(),
                userDeviceToken.getDeviceName(),
                userDeviceToken.getDeviceToken(),
                Platform.fromString(userDeviceToken.getPlatform()),
                userDeviceToken.getPlatformVersion(),
                userDeviceToken.getManufacturer(),
                userDeviceToken.getHardware(),
                userDeviceToken.getRegisteredAt().toInstant(ZoneOffset.UTC),
                true);
    }

    private Collection<UserDeviceToken> clean(List<UserDeviceToken> userDeviceTokens) {
        if (userDeviceTokens == null || userDeviceTokens.isEmpty())
            return List.of();

        return userDeviceTokens
                .stream()
                .filter(d -> d.getDeviceId() != null)
                .filter(d -> d.getDeviceToken() != null)
                .filter(DeviceTokenSynchronizer::hasPlatform)
                .filter(d -> d.getRegisteredAt() != null)
                .filter(d -> Boolean.TRUE.equals(d.getIsActive()))
                .collect(Collectors.toMap(
                        UserDeviceToken::getDeviceId,
                        Function.identity(),
                        (device1, device2) -> {
                            int i = device1.getRegisteredAt().compareTo(device2.getRegisteredAt());
                            return i >= 0 ? device1 : device2;
                        }
                )).values();
    }

    private record UserRecord(UUID id, UUID uiEmployee, Integer employeeId, Collection<UserDeviceToken> devicesToken) {
        private UserRecord(User user, Collection<UserDeviceToken> userDeviceTokens) {
            this(user.getId(), user.getHostUserInfo().getUiEmployee(), user.getHostUserInfo().getEmployeeId(), userDeviceTokens);
        }
    }
}
