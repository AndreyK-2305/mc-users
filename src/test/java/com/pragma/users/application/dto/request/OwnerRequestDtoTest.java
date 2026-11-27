package com.pragma.users.application.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.function.Consumer;
import java.util.stream.Stream;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OwnerRequestDtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private OwnerRequestDto ownerRequestDto;

    static Stream<Arguments> invalidOwnerRequests() {
        return Stream.of(
                Arguments.of(
                        "name",
                        (Consumer<OwnerRequestDto>) dto -> dto.setName("")
                ),
                Arguments.of(
                        "lastName",
                        (Consumer<OwnerRequestDto>) dto -> dto.setLastName("")
                ),
                Arguments.of(
                        "documentNumber",
                        (Consumer<OwnerRequestDto>) dto -> dto.setDocumentNumber("123ABC")
                ),
                Arguments.of(
                        "phoneNumber",
                        (Consumer<OwnerRequestDto>) dto -> dto.setPhoneNumber("123ABC")
                ),
                Arguments.of(
                        "phoneNumber",
                        (Consumer<OwnerRequestDto>) dto -> dto.setPhoneNumber("12345678901234")
                ),
                Arguments.of(
                        "birthDate",
                        (Consumer<OwnerRequestDto>) dto -> dto.setBirthDate(null)
                ),
                Arguments.of(
                        "password",
                        (Consumer<OwnerRequestDto>) dto -> dto.setPassword("")
                )
        );
    }

    @BeforeAll
    static void initializeValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    @BeforeEach
    void setUp() {
        this.ownerRequestDto = new OwnerRequestDto(
                "Carlos",
                "Perez",
                "1092000000",
                "+573000000000",
                LocalDate.of(2000, 1, 10),
                "test@gmail.com",
                "1234"
        );
    }

    @Test
    void shouldAcceptValidOwnerRequest() {
        // Act
        Set<ConstraintViolation<OwnerRequestDto>> violations =
                validator.validate(ownerRequestDto);
        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {

        // Arrange
        ownerRequestDto.setEmail("invalid-mail");
        // Act
        Set<ConstraintViolation<OwnerRequestDto>> violations =
                validator.validate(ownerRequestDto);
        // Assert
        assertEquals(1, violations.size());
        assertEquals("email", violations.iterator().next().getPropertyPath().toString());
    }

    @ParameterizedTest
    @MethodSource("invalidOwnerRequests")
    void shouldRejectInvalidOwnerRequest(
            String expectedField,
            Consumer<OwnerRequestDto> modifier
    ) {
        // Arrange
        modifier.accept(ownerRequestDto);
        // Act
        Set<ConstraintViolation<OwnerRequestDto>> violations =
                validator.validate(ownerRequestDto);
        // Assert
        assertEquals(1, violations.size());
        assertEquals(expectedField, violations.iterator().next().getPropertyPath().toString());

    }

    @ParameterizedTest
    @CsvSource({
            "a, 72, true",
            "a, 73, false",
            "ñ, 36, true",
            "ñ, 37, false"
    })
    void shouldValidatePasswordByteLength(
            String character,
            int repetitions,
            boolean expected
    ) {
        // Arrange
        ownerRequestDto.setPassword(character.repeat(repetitions));

        // Act
        var violations = validator.validateProperty(
                ownerRequestDto, "password"
        );

        // Assert
        assertEquals(expected, violations.isEmpty());
    }
}