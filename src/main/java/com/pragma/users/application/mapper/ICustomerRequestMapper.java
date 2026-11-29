package com.pragma.users.application.mapper;

import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ICustomerRequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "birthDate", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    User toUser(CustomerRequestDto request);
}
