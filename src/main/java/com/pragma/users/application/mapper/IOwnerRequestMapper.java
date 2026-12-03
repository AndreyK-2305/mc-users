package com.pragma.users.application.mapper;

import com.pragma.users.application.constants.UserFieldNames;
import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.domain.model.User;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface IOwnerRequestMapper {

    @Mapping(target = UserFieldNames.ID, ignore = true)
    @Mapping(target = UserFieldNames.ROLE, ignore = true)
    @Mapping(target = UserFieldNames.ENABLED, ignore = true)
    User toUser(OwnerRequestDto ownerRequestDto);

}
