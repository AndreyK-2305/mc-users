package com.pragma.users.application.mapper;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.domain.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OwnerRequestMapperTest {

    private final IOwnerRequestMapper mapper =
            Mappers.getMapper(IOwnerRequestMapper.class);

    private OwnerRequestDto ownerRequestDto;

    @BeforeEach
    void setUp() {
        this.ownerRequestDto = new OwnerRequestDto(
                "Kevin",
            "Jaimes",
            "1092000000",
            "+573000000000",
            LocalDate.of(2000, 1, 10),
            "test@gmail.com",
            "1234"

        );
    }

    @Test
    void shouldMapOwnerRequestToUser() {

        // Act
        User user = mapper.toUser(ownerRequestDto);

        // Assert
        assertNotNull(user);
        assertEquals(ownerRequestDto.getName(), user.getName());
        assertEquals(ownerRequestDto.getLastName(), user.getLastName());
        assertEquals(ownerRequestDto.getDocumentNumber(), user.getDocumentNumber());
        assertEquals(ownerRequestDto.getPhoneNumber(), user.getPhoneNumber());
        assertEquals(ownerRequestDto.getBirthDate(), user.getBirthDate());
        assertEquals(ownerRequestDto.getEmail(), user.getEmail());
        assertEquals(ownerRequestDto.getPassword(), user.getPassword());
        assertNull(user.getId());
        assertNull(user.getRole());
    }
}