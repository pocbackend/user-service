package com.company.controller;

import com.company.dto.UserDTO;
import com.company.model.User;
import com.company.service.UserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final String SECRET = "rF5n4k1A9H1Xr7JtKq2U5c8b9z7Z4Y3R1D2Q5F6A8B9C0D1E2F3==";

    @PostMapping("/register")
    public User register(@RequestBody UserDTO userDTO){
        return userService.register(userDTO);
    }

    @GetMapping
    public List<User> getAllUsers(){
        return userService.getAllUsers();
    }

    @PostMapping("/login")
    public String login(@RequestBody UserDTO userDTO) {

        Optional<User> user = userService.getAllUsers().stream()
                .filter(u -> u.getUserName().equals(userDTO.getUserName()))
                .findFirst();

        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));

        return Jwts.builder()
                .setSubject(user.get().getUserName())
                .claim("role", user.get().getRole())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(key, SignatureAlgorithm.HS256) // ✅ ONLY HS256
                .compact();
    }



}
