package com.naresh.jobportal.repository;
import com.naresh.jobportal.model.Job;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface JobRepository extends MongoRepository<Job,String>{
    List<Job> findByEmployerId(String employerId);
    List<Job> findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCaseOrLocationContainingIgnoreCase(String a,String b,String c);
}
