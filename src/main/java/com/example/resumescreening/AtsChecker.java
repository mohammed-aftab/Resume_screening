package com.example.resumescreening;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AtsChecker {
    public void checkAtsFriendliness(Candidate candidate) {
        if (!candidate.isValid()) {
            candidate.setAtsScore(0);
            candidate.setAtsFriendly(false);
            candidate.setAtsReason(candidate.getErrorMessage());
            return;
        }

        String text = candidate.getResumeText() == null ? "" : candidate.getResumeText().toLowerCase(Locale.ROOT);
        int score = 0;
        List<String> reasons = new ArrayList<>();

        if (hasContactDetails(text)) {
            score += 20;
            reasons.add("contact details found");
        } else {
            reasons.add("missing contact details");
        }

        if (hasStandardSections(text)) {
            score += 25;
            reasons.add("standard resume sections found");
        } else {
            reasons.add("missing standard sections like skills, education, or experience");
        }

        if (!candidate.getSkills().isEmpty()) {
            score += 25;
            reasons.add("skills are clearly readable");
        } else {
            reasons.add("skills not clearly found");
        }

        if (candidate.getExperienceYears() > 0 || text.contains("project") || text.contains("intern")) {
            score += 15;
            reasons.add("experience or project details found");
        } else {
            reasons.add("experience/project details missing");
        }

        if (isReadableLength(text)) {
            score += 15;
            reasons.add("resume text is readable by parser");
        } else {
            reasons.add("resume text is too short or not readable enough");
        }

        candidate.setAtsScore(score);
        candidate.setAtsFriendly(score >= 70);
        candidate.setAtsReason(String.join("; ", reasons));
    }

    private boolean hasContactDetails(String text) {
        return text.matches("(?s).*\\b[\\w.%+-]+@[\\w.-]+\\.[a-z]{2,}\\b.*")
                || text.matches("(?s).*(\\+?\\d[\\d\\s-]{8,}\\d).*");
    }

    private boolean hasStandardSections(String text) {
        int sections = 0;
        if (text.contains("skill")) {
            sections++;
        }
        if (text.contains("education") || text.contains("qualification")) {
            sections++;
        }
        if (text.contains("experience") || text.contains("project")) {
            sections++;
        }
        return sections >= 2;
    }

    private boolean isReadableLength(String text) {
        return text.trim().length() >= 300;
    }
}
