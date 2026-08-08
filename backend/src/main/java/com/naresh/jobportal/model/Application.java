package com.naresh.jobportal.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="applications")
public class Application {
    @Id private String id;
    private String jobId, jobTitle, company;
    private String seekerId, seekerName, seekerEmail;
    private String status, appliedAt;
    private String resumeNote;

    public Application(){}
    public Application(String id,String jobId,String jobTitle,String company,String seekerId,String seekerName,
                       String seekerEmail,String status,String appliedAt,String resumeNote){
        this.id=id;this.jobId=jobId;this.jobTitle=jobTitle;this.company=company;this.seekerId=seekerId;
        this.seekerName=seekerName;this.seekerEmail=seekerEmail;this.status=status;this.appliedAt=appliedAt;this.resumeNote=resumeNote;
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getJobId(){return jobId;} public void setJobId(String v){jobId=v;}
    public String getJobTitle(){return jobTitle;} public void setJobTitle(String v){jobTitle=v;}
    public String getCompany(){return company;} public void setCompany(String v){company=v;}
    public String getSeekerId(){return seekerId;} public void setSeekerId(String v){seekerId=v;}
    public String getSeekerName(){return seekerName;} public void setSeekerName(String v){seekerName=v;}
    public String getSeekerEmail(){return seekerEmail;} public void setSeekerEmail(String v){seekerEmail=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getAppliedAt(){return appliedAt;} public void setAppliedAt(String v){appliedAt=v;}
    public String getResumeNote(){return resumeNote;} public void setResumeNote(String v){resumeNote=v;}
}
