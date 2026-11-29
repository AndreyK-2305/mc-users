package com.pragma.users.infrastructure.out.jpa.adapter;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;

import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class RoleJpaAdapter implements IRolePersistencePort {

    private final IRoleRepository roleRepository;
    private final IRoleEntityMapper roleEntityMapper;

    @Override
    public Optional<Role> findRoleByName(String name) {
        return roleRepository.findByName(name)
                .map(roleEntityMapper::toRole);
    }

    @Override
    public Optional<Role> findRoleById(Long id) {
        return roleRepository.findById(id).map(roleEntityMapper::toRole);
    }
}
