# AI-Powered Resume Screening System

A simple Spring Boot web application that ranks PDF/DOC/DOCX/TXT resumes against a job description using Apache Tika and a readable scoring engine.

## Features

- Accepts a resume directory path from a web form.
- Accepts job description text from a web form or a text file upload.
- Parses resumes using Apache Tika.
- Extracts skills, experience, education, and matched job keywords.
- Checks ATS friendliness and shows how many resumes are ATS friendly.
- Scores candidates using:
  - Skill match: 50%
  - Experience: 30%
  - Education: 20%
- Ranks candidates from highest score to lowest score.
- Handles empty files, unsupported formats, unreadable files, and missing data.

## Project Structure

```text
src/main/java/com/example/resumescreening/
├── AtsChecker.java
├── Candidate.java
├── ResumeParser.java
├── ResumeScreeningController.java
├── ResumeScreeningApplication.java
└── ScoringEngine.java

src/main/resources/
├── application.properties
├── static/css/styles.css
└── templates/
    ├── index.html
    └── results.html
```

## Requirements

- Java 17 or later
- Maven 3.8 or later

## Run

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

## Web Input Example

```text
Resume Directory Path:
C:\Users\shifa\resumes

Job Description Text:
Looking for Java Spring Boot developer with SQL, REST API, Git, and 3 years experience. B.Tech preferred.
```

## Output Example

```text
Candidate Ranking
=================
ATS Friendly Resumes: 3 out of 5
Rank: 1
Candidate Name: Rahul Sharma
Score: 86.0/100
Skill Score: 50.0/50
Experience Score: 24.0/30
Education Score: 12.0/20
ATS: Friendly 85/100
Reason: Strong Java + Spring Boot + SQL + REST API match; 3 years of experience found
```
