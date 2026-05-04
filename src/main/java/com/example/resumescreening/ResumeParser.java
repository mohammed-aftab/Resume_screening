package com.example.resumescreening;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class ResumeParser {
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "docx", "doc", "txt");
    private static final List<String> KNOWN_SKILLS = List.of(
            "Java", "Spring Boot", "Spring", "Python", "SQL", "MySQL", "PostgreSQL", "MongoDB",
            "Machine Learning", "ML", "AI", "REST API", "REST", "Microservices", "Docker", "Kubernetes",
            "AWS", "Azure", "Git", "HTML", "CSS", "JavaScript", "React", "Angular", "Node.js",
            "Data Structures", "Algorithms", "Hibernate", "JPA", "Linux", "Excel"
    );
    private static final List<String> EDUCATION_KEYWORDS = List.of(
            "B.Tech", "B.E", "Bachelor", "M.Tech", "M.E", "Master", "MCA", "BCA", "B.Sc", "M.Sc",
            "MBA", "PhD", "Diploma", "Computer Science", "Information Technology", "Engineering"
    );
    private static final Pattern EXPERIENCE_PATTERN = Pattern.compile("(\\d+)\\s*\\+?\\s*(years?|yrs?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", Pattern.CASE_INSENSITIVE);

    private final Tika tika = new Tika();

    public List<Candidate> parseResumes(Path resumeDirectory) throws IOException {
        if (!Files.isDirectory(resumeDirectory)) {
            throw new IOException("Resume path is not a valid directory: " + resumeDirectory);
        }

        try (Stream<Path> paths = Files.list(resumeDirectory)) {
            return paths
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .map(this::parseResume)
                    .toList();
        }
    }

    public Candidate parseResume(Path resumePath) {
        Candidate candidate = new Candidate(resumePath.getFileName().toString());
        String extension = getExtension(resumePath);

        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            candidate.setValid(false);
            candidate.setErrorMessage("Unsupported format: " + extension);
            return candidate;
        }

        try {
            if (Files.size(resumePath) == 0) {
                candidate.setValid(false);
                candidate.setErrorMessage("Empty file");
                return candidate;
            }

            String text = tika.parseToString(resumePath);
            if (text == null || text.isBlank()) {
                candidate.setValid(false);
                candidate.setErrorMessage("No readable text found");
                return candidate;
            }

            candidate.setResumeText(text);
            candidate.setName(extractName(text, candidate.getName()));
            candidate.setSkills(extractSkills(text));
            candidate.setExperienceYears(extractExperienceYears(text));
            candidate.setEducation(extractEducation(text));
            return candidate;
        } catch (IOException | TikaException e) {
            candidate.setValid(false);
            candidate.setErrorMessage("Failed to parse resume: " + e.getMessage());
            return candidate;
        }
    }

    public List<String> extractSkills(String text) {
        String normalizedText = normalize(text);
        List<String> skills = new ArrayList<>();

        for (String skill : KNOWN_SKILLS) {
            String normalizedSkill = normalize(skill);
            if (normalizedText.contains(normalizedSkill)) {
                skills.add(skill);
            }
        }

        return skills;
    }

    public List<String> extractEducation(String text) {
        String normalizedText = normalize(text);
        List<String> education = new ArrayList<>();

        for (String keyword : EDUCATION_KEYWORDS) {
            if (normalizedText.contains(normalize(keyword))) {
                education.add(keyword);
            }
        }

        return education;
    }

    public int extractExperienceYears(String text) {
        Matcher matcher = EXPERIENCE_PATTERN.matcher(text);
        int maxYears = 0;

        while (matcher.find()) {
            maxYears = Math.max(maxYears, Integer.parseInt(matcher.group(1)));
        }

        String normalizedText = normalize(text);
        if (maxYears == 0 && (normalizedText.contains("intern") || normalizedText.contains("internship"))) {
            return 1;
        }
        if (maxYears == 0 && normalizedText.contains("project")) {
            return 1;
        }

        return maxYears;
    }

    public List<String> extractJobKeywords(String jobDescription) {
        Set<String> keywords = new LinkedHashSet<>();
        keywords.addAll(extractSkills(jobDescription));
        keywords.addAll(extractEducation(jobDescription));
        return new ArrayList<>(keywords);
    }

    private String extractName(String text, String fallbackName) {
        String[] lines = text.split("\\R");
        for (String line : lines) {
            String candidateLine = line.trim();
            if (candidateLine.length() >= 3
                    && candidateLine.length() <= 60
                    && !EMAIL_PATTERN.matcher(candidateLine).find()
                    && !candidateLine.toLowerCase(Locale.ROOT).contains("resume")
                    && candidateLine.matches("[A-Za-z][A-Za-z .'-]+")) {
                return candidateLine;
            }
        }
        return fallbackName;
    }

    private String getExtension(Path path) {
        String fileName = path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return "unknown";
        }
        return fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#.]+", " ").trim();
    }
}
