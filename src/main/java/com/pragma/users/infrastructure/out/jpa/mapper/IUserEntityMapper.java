package com.pragma.users.infrastructure.out.jpa.mapper;

import com.pragma.users.domain.model.User;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.InjectionStrategy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = IRoleEntityMapper.class,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface IUserEntityMapper {

    UserEntity toEntity(User user);

    User toUser(UserEntity userEntity);
}
