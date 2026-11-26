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
        Role role = new Role("Owner", "Restaurant owner");
        this.user = new User(
                "Kevin",
                "Jaimes",
                "1092000000",
                "+573000000000",
                LocalDate.of(2000,1,10),
                "test@gmail.com",
                "1234",
                role
        );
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