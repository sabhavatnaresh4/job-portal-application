package com.naresh.jobportal.controller;

import com.naresh.jobportal.model.Application;
import com.naresh.jobportal.repository.ApplicationRepository;
import com.naresh.jobportal.repository.JobRepository;
import com.naresh.jobportal.repository.UserRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/applications")
@CrossOrigin(origins="http://localhost:5173")
public class ApplicationController {
    private final ApplicationRepository apps; private final JobRepository jobs; private final UserRepository users;
    public ApplicationController(ApplicationRepository apps,JobRepository jobs,UserRepository users){this.apps=apps;this.jobs=jobs;this.users=users;}

    @PostMapping("/apply/{jobId}")
    public ResponseEntity<?> apply(@PathVariable String jobId,@RequestHeader("X-User-Id") String seekerId,@RequestBody(required=false) Map<String,String> body){
        var user=users.findById(seekerId);
        var job=jobs.findById(jobId);
        if(user.isEmpty()||!user.get().getRole().equals("JOB_SEEKER")) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Only job seekers can apply."));
        if(job.isEmpty()) return ResponseEntity.notFound().build();
        if(apps.existsByJobIdAndSeekerId(jobId,seekerId)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","You already applied for this job."));
        String note=body==null?"":body.getOrDefault("resumeNote","");
        var u=user.get(); var j=job.get();
        Application a=new Application(null,j.getId(),j.getTitle(),j.getCompany(),u.getId(),u.getName(),u.getEmail(),"APPLIED",Instant.now().toString(),note);
        return ResponseEntity.ok(apps.save(a));
    }

    @GetMapping("/my") public List<Application> mine(@RequestHeader("X-User-Id") String id){return apps.findBySeekerIdOrderByAppliedAtDesc(id);}
    @GetMapping("/employer/{company}") public List<Application> employer(@PathVariable String company,@RequestHeader("X-User-Id") String id){
        var u=users.findById(id); if(u.isEmpty()||(!u.get().getRole().equals("EMPLOYER")&&!u.get().getRole().equals("ADMIN"))) return List.of();
        return apps.findByCompanyOrderByAppliedAtDesc(company);
    }
    @GetMapping("/all") public List<Application> all(@RequestHeader("X-User-Id") String id){
        var u=users.findById(id); return u.isPresent()&&u.get().getRole().equals("ADMIN")?apps.findAll():List.of();
    }
    @PutMapping("/{id}/status") public ResponseEntity<?> status(@PathVariable String id,@RequestBody Map<String,String> body,@RequestHeader("X-User-Id") String userId){
        var app=apps.findById(id); var u=users.findById(userId);
        if(app.isEmpty()||u.isEmpty()||(!u.get().getRole().equals("EMPLOYER")&&!u.get().getRole().equals("ADMIN")))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Not authorized."));
        app.get().setStatus(body.getOrDefault("status","APPLIED")); return ResponseEntity.ok(apps.save(app.get()));
    }
}
