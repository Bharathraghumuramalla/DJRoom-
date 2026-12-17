package com.bharath.DJRoom.ServicePackage;

import com.bharath.DJRoom.DTO.UserLoginDTO;
import com.bharath.DJRoom.DTO.UserRegisteringDTO;
import com.bharath.DJRoom.Entities.Users;
import com.bharath.DJRoom.ExceptionsAndErrors.ErrorResponse;
import com.bharath.DJRoom.RepositoryPackage.UserRepository;
import com.bharath.DJRoom.SecurityPackage.JWTUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class UserService
{
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JWTUtil jwtUtil;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    public ResponseEntity<?> login(@Valid UserLoginDTO userLoginDTO)
    {
        try
        {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userLoginDTO.getName(), userLoginDTO.getPassword()));
            return ResponseEntity.ok(jwtUtil.generateToken(userLoginDTO.getName()));
        }
        catch (BadCredentialsException e)
        {
            ErrorResponse errorResponse = new ErrorResponse();

            errorResponse.setMessage("Invalid username or password");
            errorResponse.setTimestamp(LocalDateTime.now());
            errorResponse.setPath("/login");
            errorResponse.setStatus(HttpStatus.UNAUTHORIZED.value());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    public void registerUser(@Valid UserRegisteringDTO registeringDTO)
    {
        Users user = new Users();

        user.setUsername(registeringDTO.getName());
        user.setPassword(passwordEncoder.encode(registeringDTO.getPassword()));
        user.setEmail(registeringDTO.getEmail());
        user.setRole("HOST");

        userRepository.save(user);
    }

    public void registerParticipant(@Valid UserRegisteringDTO registeringDTO)
    {
        Users user = new Users();

        user.setUsername(registeringDTO.getName());
        user.setPassword(passwordEncoder.encode(registeringDTO.getPassword()));
        user.setEmail(registeringDTO.getEmail());
        user.setRole("LISTENER");

        userRepository.save(user);
    }

    public ResponseEntity<?> ParticipantLogin(@Valid UserLoginDTO userLoginDTO)
    {
        try
        {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userLoginDTO.getName(), userLoginDTO.getPassword()));
            return ResponseEntity.ok(jwtUtil.generateToken(userLoginDTO.getName()));
        }
        catch (BadCredentialsException e)
        {
            ErrorResponse errorResponse = new ErrorResponse();

            errorResponse.setMessage("Invalid username or password");
            errorResponse.setTimestamp(LocalDateTime.now());
            errorResponse.setPath("/login");
            errorResponse.setStatus(HttpStatus.UNAUTHORIZED.value());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

    }
}
