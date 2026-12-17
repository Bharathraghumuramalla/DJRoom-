package com.bharath.DJRoom.ControllerPackage;

import com.bharath.DJRoom.DTO.UserLoginDTO;
import com.bharath.DJRoom.DTO.UserRegisteringDTO;
import com.bharath.DJRoom.ServicePackage.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsersController
{
    @Autowired
    UserService userService;

    @PostMapping("/hostRegister")
    public String registerUser(@Valid @RequestBody UserRegisteringDTO registeringDTO)
    {
        userService.registerUser(registeringDTO);
        return "User Registered Successfully";
    }

    @PostMapping("/hostLogin")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO userLoginDTO)
    {
        return userService.login(userLoginDTO);
    }

    @PostMapping("/listenerRegister")
    public String registerParticipant(@Valid @RequestBody UserRegisteringDTO registeringDTO)
    {
        userService.registerParticipant(registeringDTO);
        return "User Registered Successfully";
    }

    @PostMapping("listenerLogin")
    public ResponseEntity<?> ParticipantLogin(@Valid @RequestBody UserLoginDTO userLoginDTO)
    {
        return userService.ParticipantLogin(userLoginDTO);
    }
}
