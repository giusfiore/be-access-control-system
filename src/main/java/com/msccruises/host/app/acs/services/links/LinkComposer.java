package com.msccruises.host.app.acs.services.links;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.users.dto.user.nested.LinksDto;

import java.util.List;

public interface LinkComposer {
    List<LinksDto> compose(User user);
}
