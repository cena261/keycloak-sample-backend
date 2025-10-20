package com.sample.keycloak.mapper;

import com.sample.keycloak.dto.request.RegistrationRequest;
import com.sample.keycloak.dto.response.ProfileResponse;
import com.sample.keycloak.entity.Profile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    Profile toProfile(RegistrationRequest request);

    ProfileResponse toProfileResponse(Profile profile);
}
