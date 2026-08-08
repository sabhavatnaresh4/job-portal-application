package com.naresh.jobportal.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="jobs")
public class Job {
    @Id private String id;
    private String title, company, location, description, skills, salary, jobType, experience, category;
    private String employerId, employerName, createdAt;

    public Job(){}
    public Job(String id,String title,String company,String location,String description,String skills,String salary,
               String jobType,String experience,String category,String employerId,String employerName,String createdAt){
        this.id=id;this.title=title;this.company=company;this.location=location;this.description=description;
        this.skills=skills;this.salary=salary;this.jobType=jobType;this.experience=experience;this.category=category;
        this.employerId=employerId;this.employerName=employerName;this.createdAt=createdAt;
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getCompany(){return company;} public void setCompany(String v){company=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getSkills(){return skills;} public void setSkills(String v){skills=v;}
    public String getSalary(){return salary;} public void setSalary(String v){salary=v;}
    public String getJobType(){return jobType;} public void setJobType(String v){jobType=v;}
    public String getExperience(){return experience;} public void setExperience(String v){experience=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getEmployerId(){return employerId;} public void setEmployerId(String v){employerId=v;}
    public String getEmployerName(){return employerName;} public void setEmployerName(String v){employerName=v;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String v){createdAt=v;}
}
