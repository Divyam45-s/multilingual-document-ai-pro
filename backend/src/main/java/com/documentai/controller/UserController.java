package com.documentai.controller;
import com.documentai.model.User;
import com.documentai.repo.*;
import com.documentai.service.LogService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;
import java.util.*;
@RestController @RequestMapping("/api")
public class UserController {
 private final UserRepository users;private final DocumentRepository docs;private final AiUsageLogRepository usage;private final ActivityLogRepository activities;private final LogService logs;
 public UserController(UserRepository u,DocumentRepository d,AiUsageLogRepository a,ActivityLogRepository l,LogService s){users=u;docs=d;usage=a;activities=l;logs=s;}
 @GetMapping("/me") public Map<String,Object> me(Principal p){User u=users.findByEmail(p.getName()).orElseThrow();return Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role);}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(Principal p){return Map.of("documents",docs.countByOwnerEmail(p.getName()),"message","Welcome to your document workspace");}
 @PreAuthorize("hasRole('ADMIN')")
 @GetMapping("/admin/dashboard") public Map<String,Object> admin(){return Map.of("users",users.count(),"documents",docs.count(),"aiRequests",usage.count(),"successfulAiRequests",usage.countBySuccessful(true),"recentActivity",activities.findTop100ByOrderByCreatedAtDesc().stream().limit(12).map(a->Map.of("actor",Objects.toString(a.actorEmail,""),"action",Objects.toString(a.action,""),"detail",Objects.toString(a.detail,""),"createdAt",a.createdAt.toString())).toList());}
 @PreAuthorize("hasRole('ADMIN')")
 @GetMapping("/admin/users") public List<Map<String,Object>> allUsers(){return users.findAll().stream().map(u->Map.<String,Object>of("id",u.id,"name",u.name,"email",u.email,"role",u.role,"enabled",u.enabled,"createdAt",u.createdAt.toString())).toList();}
 @PreAuthorize("hasRole('ADMIN')")
 @PatchMapping("/admin/users/{id}") public ResponseEntity<?> updateUser(@PathVariable Long id,@RequestBody Map<String,Object> body,Principal p){
  User u=users.findById(id).orElse(null);if(u==null)return ResponseEntity.notFound().build();
  if(body.containsKey("role")){String role=String.valueOf(body.get("role")).toUpperCase();if(!List.of("USER","ADMIN","MODERATOR").contains(role))return ResponseEntity.badRequest().body(Map.of("message","Invalid role"));u.role=role;}
  if(body.containsKey("enabled"))u.enabled=Boolean.parseBoolean(String.valueOf(body.get("enabled")));
  users.save(u);logs.activity(p.getName(),"USER_UPDATE","Updated "+u.email);return ResponseEntity.ok(Map.of("message","User updated"));
 }
}
