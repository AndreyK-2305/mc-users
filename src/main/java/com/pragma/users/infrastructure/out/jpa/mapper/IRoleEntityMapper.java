package com.pragma.users.infrastructure.out.jpa.mapper;

import com.pragma.users.domain.model.Role;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface IRoleEntityMapper {

    RoleEntity toEntity(Role role);

    Role toRole(RoleEntity roleEntity);
}
