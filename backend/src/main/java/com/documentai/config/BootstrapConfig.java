package com.documentai.config;
import com.documentai.model.User;
import com.documentai.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class BootstrapConfig {
 @Bean CommandLineRunner bootstrap(UserRepository users,PasswordEncoder encoder){return args->{
  // Optional initial admin. Set BOOTSTRAP_ADMIN_EMAIL/PASSWORD only for first startup, then remove them.
  String email=System.getenv("BOOTSTRAP_ADMIN_EMAIL"),password=System.getenv("BOOTSTRAP_ADMIN_PASSWORD");
  if(email!=null&&!email.isBlank()&&password!=null&&password.length()>=12&&!users.existsByEmail(email.toLowerCase())){
   User u=new User();u.name="System Administrator";u.email=email.toLowerCase();u.password=encoder.encode(password);u.role="ADMIN";users.save(u);
  }
 };}
}
