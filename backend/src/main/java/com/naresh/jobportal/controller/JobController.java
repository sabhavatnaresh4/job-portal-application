package com.naresh.jobportal.controller;

import com.naresh.jobportal.model.Job;
import com.naresh.jobportal.model.User;
import com.naresh.jobportal.repository.JobRepository;
import com.naresh.jobportal.repository.UserRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/jobs")
@CrossOrigin(origins="http://localhost:5173")
public class JobController {
    private final JobRepository jobs; private final UserRepository users;
    public JobController(JobRepository jobs,UserRepository users){this.jobs=jobs;this.users=users;}

    @GetMapping public List<Job> all(){return jobs.findAll();}
    @GetMapping("/search") public List<Job> search(@RequestParam String keyword){
        return jobs.findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword,keyword,keyword);
    }
    @GetMapping("/{id}") public ResponseEntity<Job> one(@PathVariable String id){
        return jobs.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/employer/{employerId}") public List<Job> employerJobs(@PathVariable String employerId){return jobs.findByEmployerId(employerId);}

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Job job,@RequestHeader("X-User-Id") String userId){
        var user=users.findById(userId);
        if(user.isEmpty()||(!user.get().getRole().equals("EMPLOYER")&&!user.get().getRole().equals("ADMIN")))
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Only employers can post jobs."));
        job.setId(null); job.setEmployerId(userId); job.setEmployerName(user.get().getName()); job.setCreatedAt(Instant.now().toString());
        if(job.getCompany()==null||job.getCompany().isBlank()) job.setCompany(user.get().getName());
        return ResponseEntity.ok(jobs.save(job));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id,@RequestBody Job incoming,@RequestHeader("X-User-Id") String userId){
        return jobs.findById(id).map(existing->{
            if(!isOwnerOrAdmin(existing,userId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Not authorized."));
            copy(incoming,existing); return ResponseEntity.ok(jobs.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id,@RequestHeader("X-User-Id") String userId){
        var found=jobs.findById(id);
        if(found.isEmpty()) return ResponseEntity.notFound().build();
        if(!isOwnerOrAdmin(found.get(),userId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Not authorized."));
        jobs.deleteById(id); return ResponseEntity.noContent().build();
    }

    private boolean isOwnerOrAdmin(Job j,String id){
        var u=users.findById(id);
        return u.isPresent()&&(u.get().getRole().equals("ADMIN")||id.equals(j.getEmployerId()));
    }
    private void copy(Job a,Job b){
        b.setTitle(a.getTitle());b.setCompany(a.getCompany());b.setLocation(a.getLocation());b.setDescription(a.getDescription());
        b.setSkills(a.getSkills());b.setSalary(a.getSalary());b.setJobType(a.getJobType());b.setExperience(a.getExperience());b.setCategory(a.getCategory());
    }
}
