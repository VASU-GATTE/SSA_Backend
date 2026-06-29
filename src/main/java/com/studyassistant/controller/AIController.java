package com.studyassistant.controller;

import com.studyassistant.entity.Note;
import com.studyassistant.repository.NoteRepository;
import com.studyassistant.service.GeminiService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = "https://ssa-frontend-rho.vercel.app/")
public class AIController {

    private final NoteRepository noteRepo;
    private final GeminiService geminiService;

    @Autowired
    private static final Logger logger =
            LoggerFactory.getLogger(AIController.class);

    public AIController(NoteRepository noteRepo, GeminiService geminiService) {
        this.noteRepo = noteRepo;
        this.geminiService = geminiService;
    }


    // ─── Generate Summary using Gemini ────────────────────────────
    @PostMapping("/generate-summary/{noteId}")
    public String generateSummary(@PathVariable Long noteId) {
        try {
            Note note = noteRepo.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Note not found"));

            String fileContent = extractText(note);
            String prompt = """
You are an AI Study Assistant.

Generate a concise study summary.

Requirements:
- Use simple English.
- Use bullet points.
- Highlight important concepts.
- Maximum 250 words.
- Do not use Markdown symbols like **, ## or *.
- Do not include introductions or conclusions.

Study Material:

""" + fileContent;

            return geminiService.askGemini(prompt);

        } catch (Exception e) {
            logger.error("Failed to generate summary. Please try again.",e);
            return "Failed to generate summary. Please try again.";
        }
    }

    // ─── Generate Quiz using Gemini ───────────────────────────────
    @PostMapping("/generate-quiz/{noteId}")
    public String generateQuiz(@PathVariable Long noteId) {
        try {
            Note note = noteRepo.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Note not found"));

            String fileContent = extractText(note);

            String prompt = """
Generate exactly 5 multiple-choice questions.

Rules:

Each question must follow this format exactly.

Q: Question here
A) Option A
B) Option B
C) Option C
D) Option D
Answer: A

Leave one blank line between questions.

Do NOT use Markdown.

Study Material:

""" + fileContent;

            return geminiService.askGemini(prompt);

        } catch (Exception e) {
            logger.error("Failed to generate quiz. Please try again.",e);
            return "Failed to generate quiz. Please try again.";
        }
    }

    // ─── Extract Text from PDF or TXT ─────────────────────────────
    private String extractText(Note note) throws IOException {
        String filePath = note.getFilePath();

        if (filePath.endsWith(".pdf")) {
            try (PDDocument doc =
                         Loader.loadPDF(new File(filePath))) {

                return new PDFTextStripper().getText(doc);
            }
        } else {
            return new String(Files.readAllBytes(Paths.get(filePath)));
        }
    }

}
