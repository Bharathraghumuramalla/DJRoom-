package com.bharath.DJRoom;

import com.bharath.DJRoom.DTO.UserLoginDTO;
import com.bharath.DJRoom.DTO.UserRegisteringDTO;
import com.bharath.DJRoom.Entities.Users;
import com.bharath.DJRoom.ExceptionsAndErrors.ErrorResponse;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import com.bharath.DJRoom.SecurityPackage.JWTUtil;

import com.bharath.DJRoom.ServicePackage.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTesting {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;



    @Test
    void shouldRegisterHostSuccessfully() {

        UserRegisteringDTO dto = new UserRegisteringDTO();
        dto.setName("bharath");
        dto.setEmail("bharath@gmail.com");
        dto.setPassword("password123");

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        userService.registerUser(dto);

        ArgumentCaptor<Users> captor =
                ArgumentCaptor.forClass(Users.class);

        verify(userRepository).save(captor.capture());

        Users savedUser = captor.getValue();

        assertEquals("bharath", savedUser.getUsername());
        assertEquals("bharath@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("HOST", savedUser.getRole());

        verify(passwordEncoder).encode("password123");
    }



    @Test
    void shouldRegisterParticipantSuccessfully() {

        UserRegisteringDTO dto = new UserRegisteringDTO();
        dto.setName("listener1");
        dto.setEmail("listener@gmail.com");
        dto.setPassword("password123");

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        userService.registerParticipant(dto);

        ArgumentCaptor<Users> captor =
                ArgumentCaptor.forClass(Users.class);

        verify(userRepository).save(captor.capture());

        Users savedUser = captor.getValue();

        assertEquals("listener1", savedUser.getUsername());
        assertEquals("listener@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("LISTENER", savedUser.getRole());
    }

    @Test
    void shouldLoginHostSuccessfully() {

        UserLoginDTO dto = new UserLoginDTO();
        dto.setName("bharath");
        dto.setPassword("password123");

        when(jwtUtil.generateToken("bharath"))
                .thenReturn("jwt-token");

        ResponseEntity<?> response = userService.login(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt-token", response.getBody());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verify(jwtUtil).generateToken("bharath");
    }

    @Test
    void shouldReturnUnauthorizedForInvalidHostCredentials() {

        UserLoginDTO dto = new UserLoginDTO();
        dto.setName("bharath");
        dto.setPassword("wrongPassword");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        ResponseEntity<?> response = userService.login(dto);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        ErrorResponse error =
                (ErrorResponse) response.getBody();

        assertNotNull(error);
        assertEquals("Invalid username or password", error.getMessage());
        assertEquals(401, error.getStatus());
        assertEquals("/login", error.getPath());
        assertNotNull(error.getTimestamp());

        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void shouldLoginParticipantSuccessfully() {

        UserLoginDTO dto = new UserLoginDTO();
        dto.setName("listener1");
        dto.setPassword("password123");

        when(jwtUtil.generateToken("listener1"))
                .thenReturn("participant-jwt-token");

        ResponseEntity<?> response = userService.ParticipantLogin(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("participant-jwt-token", response.getBody());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verify(jwtUtil).generateToken("listener1");
    }




    @Test
    void shouldReturnUnauthorizedForInvalidParticipantCredentials() {

        UserLoginDTO dto = new UserLoginDTO();
        dto.setName("listener1");
        dto.setPassword("wrongPassword");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        ResponseEntity<?> response =
                userService.ParticipantLogin(dto);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        ErrorResponse error =
                (ErrorResponse) response.getBody();

        assertNotNull(error);
        assertEquals("Invalid username or password", error.getMessage());
        assertEquals(401, error.getStatus());
        assertEquals("/login", error.getPath());
        assertNotNull(error.getTimestamp());

        verify(jwtUtil, never()).generateToken(anyString());
    }
}
