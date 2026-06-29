package com.studyassistant.controller;

import com.studyassistant.entity.QuizResult;
import com.studyassistant.repository.QuizResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = "https://ssa-frontend-rho.vercel.app/")
public class ResultController {

    @Autowired
    private static final Logger logger =
            LoggerFactory.getLogger(ResultController.class);

    private final QuizResultRepository quizResultRepo;

    public ResultController(QuizResultRepository quizResultRepo) {
        this.quizResultRepo = quizResultRepo;
    }


    // ─── Save Quiz Result ──────────────────────────────────────────
    @PostMapping("/save-result")
    public String saveResult(@RequestBody QuizResult request) {
        try {
            QuizResult result = new QuizResult();
            result.setUserEmail(request.getUserEmail());
            result.setScore(request.getScore());
            result.setTotalQuestions(request.getTotalQuestions());
            result.setQuizDate(LocalDateTime.now());

            quizResultRepo.save(result);

            return "Result Saved";

        } catch (Exception e) {
            logger.error("Failed to save Result",e);
            return "Failed to save result.";
        }
    }

    // ─── Get Quiz Results by User Email ───────────────────────────
    @GetMapping("/results/{email}")
    public List<QuizResult> getResultsByEmail(@PathVariable String email) {
        return quizResultRepo.findByUserEmail(email);
    }

    // ─── Get All Quiz Results (optional admin endpoint) ────────────
    @GetMapping("/results")
    public List<QuizResult> getAllResults() {
        return quizResultRepo.findAll();
    }

}
