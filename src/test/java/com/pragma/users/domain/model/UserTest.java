package com.pragma.users.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {
    private User user;
    @BeforeEach
    void setUp() {
        Role role = Role.builder()
                .name("Owner")
                .description("Restaurant owner")
                .build();
        this.user = User.builder()
                .name("Kevin")
                .lastName("Jaimes")
                .documentNumber("1092000000")
                .phoneNumber("+573000000000")
                .birthDate(LocalDate.of(2000, 1, 10))
                .email("test@gmail.com")
                .password("1234")
                .role(role)
                .build();
    }
    @ParameterizedTest
    @CsvSource({
            "1, false",
            "0, true",
            "-1, true"
    })


    void shouldValidateAdultAge(int days, boolean expected) {

        // Arrange
        user.setBirthDate((LocalDate.now().minusYears(18).plusDays(days)));
        // Act && Assert
        assertEquals(expected, user.isAdult());
    }
}
