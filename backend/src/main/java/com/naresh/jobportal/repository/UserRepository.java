package com.naresh.jobportal.repository;
import com.naresh.jobportal.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;
public interface UserRepository extends MongoRepository<User,String>{
    Optional<User> findByEmailIgnoreCase(String email);
}
