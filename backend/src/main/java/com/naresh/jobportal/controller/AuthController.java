package com.naresh.jobportal.controller;

import com.naresh.jobportal.model.User;
import com.naresh.jobportal.repository.UserRepository;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins="http://localhost:5173")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AuthController(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User request){
        if(request.getName()==null||request.getEmail()==null||request.getPassword()==null)
            return ResponseEntity.badRequest().body(Map.of("message","Name, email and password are required."));
        if(users.findByEmailIgnoreCase(request.getEmail()).isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Email already registered."));
        String role=(request.getRole()==null||request.getRole().isBlank())?"JOB_SEEKER":request.getRole().toUpperCase();
        if(!role.equals("JOB_SEEKER")&&!role.equals("EMPLOYER")&&!role.equals("ADMIN"))
            role="JOB_SEEKER";
        User user=new User(UUID.randomUUID().toString(),request.getName(),request.getEmail().toLowerCase(),
                encoder.encode(request.getPassword()),role,Instant.now().toString());
        users.save(user);
        return ResponseEntity.ok(publicUser(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User request){
        var found=users.findByEmailIgnoreCase(request.getEmail()==null?"":request.getEmail());
        if(found.isEmpty()||!encoder.matches(request.getPassword(),found.get().getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Invalid email or password."));
        User u=found.get();
        return ResponseEntity.ok(Map.of("token",UUID.randomUUID().toString(),"user",publicUser(u)));
    }

    private Map<String,Object> publicUser(User u){
        return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole());
    }
}
