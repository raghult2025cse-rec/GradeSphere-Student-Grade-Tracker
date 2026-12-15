package com.gradesphere.controller;
import com.gradesphere.model.Student;
import com.gradesphere.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final StudentService students;
 @Value("${gradesphere.staff.username}") private String staffUser;
 @Value("${gradesphere.staff.password}") private String staffPass;
 public AuthController(StudentService students){this.students=students;}
 @PostMapping("/student") public ResponseEntity<?> student(@RequestBody Map<String,String> body,HttpSession session){
  try{Student s=students.login(body.getOrDefault("fullName",""),body.getOrDefault("registerNumber",""));session.setAttribute("role","STUDENT");session.setAttribute("studentId",s.id());return ResponseEntity.ok(s);}
  catch(IllegalArgumentException e){return ResponseEntity.status(401).body(Map.of("message",e.getMessage()));}
 }
 @PostMapping("/staff") public ResponseEntity<?> staff(@RequestBody Map<String,String> b,HttpSession s){
  if(staffUser.equals(b.get("username"))&&staffPass.equals(b.get("password"))){s.setAttribute("role","STAFF");s.removeAttribute("studentId");return ResponseEntity.ok(Map.of("role","STAFF","message","Welcome to GradeSphere."));}
  return ResponseEntity.status(401).body(Map.of("message","Invalid staff username or password."));
 }
 @PostMapping("/logout") public Map<String,String> logout(HttpSession s){s.invalidate();return Map.of("message","Logged out.");}
}
