package com.jobportal.model;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Entity

@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;
    private String title;
    private String company;
    private String location;
    private String salary;
    private String source;

    @Column(columnDefinition = "TEXT")
    private String applyLink;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Timestamp fetchedAt = new Timestamp(System.currentTimeMillis());

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getSalary() {
		return salary;
	}

	public void setSalary(String salary) {
		this.salary = salary;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getApplyLink() {
		return applyLink;
	}

	public void setApplyLink(String applyLink) {
		this.applyLink = applyLink;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Timestamp getFetchedAt() {
		return fetchedAt;
	}

	public void setFetchedAt(Timestamp fetchedAt) {
		this.fetchedAt = fetchedAt;
	}
    
    
    
    
    
    
}
