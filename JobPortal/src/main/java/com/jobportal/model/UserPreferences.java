package com.jobportal.model;

import java.time.Instant;
import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_preferences")
public class UserPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String roleTitle;
    private String skills;
    private String location;
    private Boolean remote;
    private String experienceLevel;

    @Column(columnDefinition = "TEXT")
    private String preferredSources;
    
    

    public Long getId() {
		return id;
	}



	public void setId(Long id) {
		this.id = id;
	}



	public User getUser() {
		return user;
	}



	public void setUser(User user) {
		this.user = user;
	}



	public String getRoleTitle() {
		return roleTitle;
	}



	public void setRoleTitle(String roleTitle) {
		this.roleTitle = roleTitle;
	}



	public String getSkills() {
		return skills;
	}



	public void setSkills(String skills) {
		this.skills = skills;
	}



	public String getLocation() {
		return location;
	}



	public void setLocation(String location) {
		this.location = location;
	}



	public Boolean getRemote() {
		return remote;
	}



	public void setRemote(Boolean remote) {
		this.remote = remote;
	}



	public String getExperienceLevel() {
		return experienceLevel;
	}



	public void setExperienceLevel(String experienceLevel) {
		this.experienceLevel = experienceLevel;
	}



	public String getPreferredSources() {
		return preferredSources;
	}



	public void setPreferredSources(String preferredSources) {
		this.preferredSources = preferredSources;
	}



	public Timestamp getCreatedAt() {
		return createdAt;
	}



	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}



	private Timestamp createdAt = Timestamp.from(Instant.now());
}
