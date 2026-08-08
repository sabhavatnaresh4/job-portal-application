package com.naresh.jobportal.config;

import com.naresh.jobportal.model.Job;
import com.naresh.jobportal.repository.JobRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Instant;

@Configuration
public class DataLoader {
    @Bean CommandLineRunner load(JobRepository jobs){
        return args -> {
            if(jobs.count()==0){
                jobs.save(new Job(null,"Java Backend Developer","TechNova Solutions","Hyderabad",
                    "Build scalable REST APIs and backend services using Spring Boot.",
                    "Java, Spring Boot, MongoDB, REST API","6 - 10 LPA","Full Time","1 - 3 Years",
                    "Software Development","demo-employer","TechNova Solutions",Instant.now().toString()));
                jobs.save(new Job(null,"React Frontend Developer","PixelWorks","Bangalore",
                    "Create modern responsive web applications for millions of users.",
                    "ReactJS, JavaScript, HTML, CSS","5 - 9 LPA","Full Time","0 - 2 Years",
                    "Frontend","demo-employer","PixelWorks",Instant.now().toString()));
                jobs.save(new Job(null,"Data Analyst","Insight Analytics","Hyderabad",
                    "Analyze business data and create actionable dashboards.",
                    "Python, Pandas, Excel, Power BI","5 - 8 LPA","Full Time","0 - 2 Years",
                    "Data Science","demo-employer","Insight Analytics",Instant.now().toString()));
            }
        };
    }
}
