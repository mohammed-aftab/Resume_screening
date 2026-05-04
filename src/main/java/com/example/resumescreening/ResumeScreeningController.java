package com.example.resumescreening;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class ResumeScreeningController {
    private final ResumeParser resumeParser = new ResumeParser();
    private final ScoringEngine scoringEngine = new ScoringEngine();
    private final AtsChecker atsChecker = new AtsChecker();

    @GetMapping("/")
    public String showForm() {
        return "index";
    }

    @PostMapping("/screen")
    public String screenResumes(@RequestParam String resumeDirectory,
                                @RequestParam(required = false) String jobDescription,
                                @RequestParam(required = false) MultipartFile jobDescriptionFile,
                                Model model) {
        try {
            Path resumeDirectoryPath = Path.of(resumeDirectory.trim());
            if (!Files.isDirectory(resumeDirectoryPath)) {
                model.addAttribute("error", "Invalid resume directory: " + resumeDirectory);
                return "index";
            }

            String finalJobDescription = resolveJobDescription(jobDescription, jobDescriptionFile);
            if (finalJobDescription.isBlank()) {
                model.addAttribute("error", "Job description cannot be empty.");
                return "index";
            }

            List<Candidate> candidates = resumeParser.parseResumes(resumeDirectoryPath);
            if (candidates.isEmpty()) {
                model.addAttribute("error", "No resume files found in the selected directory.");
                return "index";
            }

            List<String> requiredSkills = resumeParser.extractSkills(finalJobDescription);
            List<String> requiredEducation = resumeParser.extractEducation(finalJobDescription);

            for (Candidate candidate : candidates) {
                scoringEngine.calculateScore(candidate, requiredSkills, requiredEducation, finalJobDescription);
                atsChecker.checkAtsFriendliness(candidate);
            }

            candidates = new ArrayList<>(candidates);
            candidates.sort(Comparator.comparingDouble(Candidate::getTotalScore).reversed());
            long atsFriendlyCount = candidates.stream().filter(Candidate::isAtsFriendly).count();

            model.addAttribute("candidates", candidates);
            model.addAttribute("atsFriendlyCount", atsFriendlyCount);
            model.addAttribute("totalResumeCount", candidates.size());
            model.addAttribute("requiredSkills", requiredSkills);
            model.addAttribute("requiredEducation", requiredEducation);
            model.addAttribute("resumeDirectory", resumeDirectory);
            return "results";
        } catch (IOException e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "index";
        }
    }

    private String resolveJobDescription(String jobDescription, MultipartFile jobDescriptionFile) throws IOException {
        if (jobDescriptionFile != null && !jobDescriptionFile.isEmpty()) {
            return new String(jobDescriptionFile.getBytes(), StandardCharsets.UTF_8);
        }
        return jobDescription == null ? "" : jobDescription;
    }
}
