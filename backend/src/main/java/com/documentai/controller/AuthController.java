package com.documentai.controller;
import com.documentai.model.User;
import com.documentai.repo.UserRepository;
import com.documentai.security.JwtService;
import com.documentai.service.LogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 public record RegisterRequest(@NotBlank String name,@Email @NotBlank String email,@Size(min=8,max=100) String password){}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;private final LogService logs;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j,LogService l){users=u;encoder=e;jwt=j;logs=l;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  if(users.existsByEmail(r.email().toLowerCase()))return ResponseEntity.status(409).body(Map.of("message","Email already registered"));
  User u=new User();u.name=r.name().trim();u.email=r.email().toLowerCase();u.password=encoder.encode(r.password());u.role="USER";users.save(u);logs.activity(u.email,"REGISTER","Account created");
  return ResponseEntity.status(201).body(Map.of("message","Account created. Please log in."));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r){
  User u=users.findByEmail(r.email().toLowerCase()).orElse(null);
  if(u==null||!u.enabled||!encoder.matches(r.password(),u.password))return ResponseEntity.status(401).body(Map.of("message","Invalid credentials or disabled account"));
  logs.activity(u.email,"LOGIN","Successful login");
  return ResponseEntity.ok(Map.of("token",jwt.generate(u.email,u.role),"user",Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role)));
 }
}
