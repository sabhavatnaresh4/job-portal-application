package com.naresh.jobportal.repository;
import com.naresh.jobportal.model.Application;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface ApplicationRepository extends MongoRepository<Application,String>{
    List<Application> findBySeekerIdOrderByAppliedAtDesc(String seekerId);
    List<Application> findByCompanyOrderByAppliedAtDesc(String company);
    boolean existsByJobIdAndSeekerId(String jobId,String seekerId);
}
