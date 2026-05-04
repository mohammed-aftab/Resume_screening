package com.example.resumescreening;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScoringEngine {
    private static final double SKILL_WEIGHT = 50.0;
    private static final double EXPERIENCE_WEIGHT = 30.0;
    private static final double EDUCATION_WEIGHT = 20.0;

    public void calculateScore(Candidate candidate, List<String> requiredSkills, List<String> requiredEducationKeywords, String jobDescription) {
        if (!candidate.isValid()) {
            candidate.setSkillScore(0);
            candidate.setExperienceScore(0);
            candidate.setEducationScore(0);
            candidate.setTotalScore(0);
            candidate.setReason(candidate.getErrorMessage());
            return;
        }

        List<String> matchedSkills = findMatches(candidate.getSkills(), requiredSkills);
        List<String> missingSkills = new ArrayList<>(requiredSkills);
        missingSkills.removeAll(matchedSkills);

        double skillScore = requiredSkills.isEmpty()
                ? SKILL_WEIGHT
                : ((double) matchedSkills.size() / requiredSkills.size()) * SKILL_WEIGHT;
        double experienceScore = calculateExperienceScore(candidate);
        double educationScore = calculateEducationScore(candidate, requiredEducationKeywords, jobDescription);

        candidate.setMatchedKeywords(matchedSkills);
        candidate.setMissingSkills(missingSkills);
        candidate.setSkillScore(round(skillScore));
        candidate.setExperienceScore(round(experienceScore));
        candidate.setEducationScore(round(educationScore));
        candidate.setTotalScore(round(skillScore + experienceScore + educationScore));
        candidate.setReason(generateReason(candidate));
    }

    public String generateReason(Candidate candidate) {
        List<String> reasons = new ArrayList<>();

        if (!candidate.getMatchedKeywords().isEmpty()) {
            reasons.add("Strong " + String.join(" + ", candidate.getMatchedKeywords()) + " match");
        }

        if (candidate.getExperienceYears() < 2) {
            reasons.add("Low experience");
        } else {
            reasons.add(candidate.getExperienceYears() + " years of experience found");
        }

        if (candidate.getEducation().isEmpty()) {
            reasons.add("Education details missing");
        }

        if (!candidate.getMissingSkills().isEmpty()) {
            reasons.add("Missing required skills: " + String.join(", ", candidate.getMissingSkills()));
        }

        if (reasons.isEmpty()) {
            reasons.add("Good overall match");
        }

        return String.join("; ", reasons);
    }

    private double calculateExperienceScore(Candidate candidate) {
        int years = candidate.getExperienceYears();
        if (years >= 5) {
            return EXPERIENCE_WEIGHT;
        }
        if (years >= 3) {
            return EXPERIENCE_WEIGHT * 0.8;
        }
        if (years >= 1) {
            return EXPERIENCE_WEIGHT * 0.5;
        }
        return 0;
    }

    private double calculateEducationScore(Candidate candidate, List<String> requiredEducationKeywords, String jobDescription) {
        if (candidate.getEducation().isEmpty()) {
            return 0;
        }

        if (requiredEducationKeywords.isEmpty()) {
            return EDUCATION_WEIGHT;
        }

        List<String> matches = findMatches(candidate.getEducation(), requiredEducationKeywords);
        if (matches.isEmpty() && containsAnyEducationSignal(candidate, jobDescription)) {
            return EDUCATION_WEIGHT * 0.5;
        }

        return ((double) matches.size() / requiredEducationKeywords.size()) * EDUCATION_WEIGHT;
    }

    private boolean containsAnyEducationSignal(Candidate candidate, String jobDescription) {
        String normalizedJobDescription = jobDescription.toLowerCase(Locale.ROOT);
        return candidate.getEducation().stream()
                .anyMatch(education -> normalizedJobDescription.contains(education.toLowerCase(Locale.ROOT)));
    }

    private List<String> findMatches(List<String> candidateValues, List<String> requiredValues) {
        List<String> matches = new ArrayList<>();
        for (String required : requiredValues) {
            for (String candidateValue : candidateValues) {
                if (candidateValue.equalsIgnoreCase(required)) {
                    matches.add(required);
                    break;
                }
            }
        }
        return matches;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
