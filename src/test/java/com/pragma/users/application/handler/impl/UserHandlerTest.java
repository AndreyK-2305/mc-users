package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.response.UserEmailResponseDto;
import com.pragma.users.application.mapper.ICustomerRequestMapper;
import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.mapper.IOwnerRequestMapper;
import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.model.User;
import com.pragma.users.application.dto.response.CustomerContactResponseDto;
import com.pragma.users.domain.exception.UserNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserHandlerTest {

    @Mock
    private IUserServicePort userServicePort;

    @Mock
    private IOwnerRequestMapper ownerRequestMapper;

    @Mock
    private ICustomerRequestMapper customerRequestMapper;

    @InjectMocks
    private UserHandler userHandler;

    private OwnerRequestDto ownerRequestDto;
    private User user;

    @BeforeEach
    void setUp() {
        ownerRequestDto = new OwnerRequestDto(
                "Carlos",
                "Perez",
                "1092000000",
                "+573000000000",
                LocalDate.of(2000, 1, 10),
                "test@gmail.com",
                "1234"
        );

        user = User.builder()
                .name(ownerRequestDto.getName())
                .lastName(ownerRequestDto.getLastName())
                .documentNumber(ownerRequestDto.getDocumentNumber())
                .phoneNumber(ownerRequestDto.getPhoneNumber())
                .birthDate(ownerRequestDto.getBirthDate())
                .email(ownerRequestDto.getEmail())
                .password(ownerRequestDto.getPassword())
                .build();
    }

    @Test
    void shouldDelegateOwnerCreationToDomain() {

        // Arrange
        when(ownerRequestMapper.toUser(ownerRequestDto))
                .thenReturn(user);

        // Act
        userHandler.createOwner(ownerRequestDto);

        // Assert
        verify(ownerRequestMapper).toUser(ownerRequestDto);
        verify(userServicePort).createOwner(user);
    }

    @Test
    void shouldPropagateUnderageUserException() {

        // Arrange
        when(ownerRequestMapper.toUser(ownerRequestDto))
                .thenReturn(user);

        doThrow(new UnderAgeUserException())
                .when(userServicePort).createOwner(user);

        // Act & Assert
        assertThrows(
                UnderAgeUserException.class,
                () -> userHandler.createOwner(ownerRequestDto)
        );

        verify(ownerRequestMapper).toUser(ownerRequestDto);
        verify(userServicePort).createOwner(user);
    }

    @Test
    void shouldDelegateRoleLookupToDomainAndReturnRoleResponse() {
        // Arrange
        Long userId = 1L;
        when(userServicePort.getUserRole(userId)).thenReturn("OWNER");

        // Act
        UserRoleResponseDto response = userHandler.getUserRole(userId);

        // Assert
        assertEquals(new UserRoleResponseDto("OWNER"), response);
        verify(userServicePort).getUserRole(userId);
        verifyNoInteractions(ownerRequestMapper);
    }

    @Test
    void shouldMapAndDelegateCustomerRegistrationWithRoleId() {
        CustomerRequestDto request = new CustomerRequestDto();
        request.setRoleId(981L);
        when(customerRequestMapper.toUser(request)).thenReturn(user);

        userHandler.createCustomer(request);

        verify(userServicePort).createCustomer(user, 981L);
        verifyNoInteractions(ownerRequestMapper);
    }

    @Test
    void shouldReturnCustomerContactResponse() {

        // Arrange
        when(userServicePort.getCustomerPhoneNumber(7L))
                .thenReturn("+573001234567");

        // Act
        CustomerContactResponseDto response =
                userHandler.getCustomerContact(7L);

        // Assert
        assertEquals(7L, response.customerId());

        assertEquals(
                "+573001234567",
                response.phoneNumber()
        );

        verify(userServicePort)
                .getCustomerPhoneNumber(7L);

        verifyNoInteractions(
                ownerRequestMapper,
                customerRequestMapper
        );
    }

    @Test
    void shouldPropagateCustomerNotFoundException() {

        // Arrange
        when(userServicePort.getCustomerPhoneNumber(7L))
                .thenThrow(new UserNotFoundException());

        // Act & Assert
        assertThrows(
                UserNotFoundException.class,
                () -> userHandler.getCustomerContact(7L)
        );

        verify(userServicePort)
                .getCustomerPhoneNumber(7L);
    }

    @Test
    void shouldReturnCustomerEmailResponse() {

        // Arrange
        String email = "customer@example.com";

        when(userServicePort.getCustomerEmail(7L))
                .thenReturn(email);

        // Act
        UserEmailResponseDto response =
                userHandler.getCustomerEmail(7L);

        // Assert
        assertEquals(
                new UserEmailResponseDto(7L, email),
                response
        );

        verify(userServicePort).getCustomerEmail(7L);

        verifyNoInteractions(
                ownerRequestMapper,
                customerRequestMapper
        );
    }

    @Test
    void shouldReturnEmployeeEmailResponse() {

        // Arrange
        String email = "employee@example.com";

        when(userServicePort.getEmployeeEmail(8L))
                .thenReturn(email);

        // Act
        UserEmailResponseDto response =
                userHandler.getEmployeeEmail(8L);

        // Assert
        assertEquals(
                new UserEmailResponseDto(8L, email),
                response
        );

        verify(userServicePort).getEmployeeEmail(8L);

        verifyNoInteractions(
                ownerRequestMapper,
                customerRequestMapper
        );
    }
}
