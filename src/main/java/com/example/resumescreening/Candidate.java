package com.example.resumescreening;

import java.util.ArrayList;
import java.util.List;

public class Candidate {
    private String name;
    private String fileName;
    private String resumeText;
    private List<String> skills = new ArrayList<>();
    private List<String> education = new ArrayList<>();
    private List<String> matchedKeywords = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();
    private int experienceYears;
    private double skillScore;
    private double experienceScore;
    private double educationScore;
    private double totalScore;
    private String reason;
    private int atsScore;
    private boolean atsFriendly;
    private String atsReason;
    private boolean valid = true;
    private String errorMessage;

    public Candidate(String fileName) {
        this.fileName = fileName;
        this.name = fileName.replaceFirst("[.][^.]+$", "").replaceAll("[_-]+", " ").trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public String getFileName() {
        return fileName;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getEducation() {
        return education;
    }

    public void setEducation(List<String> education) {
        this.education = education;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public double getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(double skillScore) {
        this.skillScore = skillScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(double educationScore) {
        this.educationScore = educationScore;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(int atsScore) {
        this.atsScore = atsScore;
    }

    public boolean isAtsFriendly() {
        return atsFriendly;
    }

    public void setAtsFriendly(boolean atsFriendly) {
        this.atsFriendly = atsFriendly;
    }

    public String getAtsReason() {
        return atsReason;
    }

    public void setAtsReason(String atsReason) {
        this.atsReason = atsReason;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
