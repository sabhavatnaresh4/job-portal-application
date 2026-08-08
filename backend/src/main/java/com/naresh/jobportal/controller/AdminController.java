package com.naresh.jobportal.controller;

import com.naresh.jobportal.repository.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins="http://localhost:5173")
public class AdminController {
    private final UserRepository users; private final JobRepository jobs; private final ApplicationRepository apps;
    public AdminController(UserRepository users,JobRepository jobs,ApplicationRepository apps){this.users=users;this.jobs=jobs;this.apps=apps;}
    @GetMapping("/stats")
    public ResponseEntity<?> stats(@RequestHeader("X-User-Id") String id){
        var u=users.findById(id);
        if(u.isEmpty()||!u.get().getRole().equals("ADMIN")) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(Map.of("users",users.count(),"jobs",jobs.count(),"applications",apps.count()));
    }
    @DeleteMapping("/jobs/{id}") public ResponseEntity<?> deleteJob(@PathVariable String id,@RequestHeader("X-User-Id") String idUser){
        var u=users.findById(idUser); if(u.isEmpty()||!u.get().getRole().equals("ADMIN")) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        jobs.deleteById(id); return ResponseEntity.noContent().build();
    }
}
