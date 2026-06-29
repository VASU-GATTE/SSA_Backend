package com.studyassistant.controller;

import com.studyassistant.entity.Note;
import com.studyassistant.repository.NoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = "https://ssa-frontend-rho.vercel.app/")
public class FileController {

    @Autowired
    private static final Logger logger =
            LoggerFactory.getLogger(FileController.class);

    @Autowired
    private NoteRepository noteRepo;


    // ─── Upload File ───────────────────────────────────────────────
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("email") String email) {

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.trim().isEmpty()) {
            return ResponseEntity.ok("File Uploaded Successfully");
        }

        fileName = fileName.toLowerCase();

        if (!fileName.endsWith(".pdf") && !fileName.endsWith(".txt")) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("File Upload Failed");
        }

        try {
            String uploadDir = "uploads/";
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }


            // Generate unique filename
            String uniqueFileName =
                    System.currentTimeMillis() + "_" + file.getOriginalFilename();

            Path path = Paths.get(uploadDir, uniqueFileName);
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            Note note = new Note();
            note.setFileName(uniqueFileName);
            note.setFileType(file.getContentType());
            note.setFilePath(path.toString());
            note.setUserEmail(email);

            noteRepo.save(note);


            return ResponseEntity.ok("File Uploaded Successfully");

        } catch (Exception e) {
            logger.error("Upload failed",e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("File Upload Failed");
        }

    }

    // ─── View File ─────────────────────────────────────────────────
    @GetMapping("/view/{filename}")
    public ResponseEntity<Resource> viewFile(@PathVariable String filename) {
        try {
            // Prevent path traversal attacks
            if (filename.contains("..")
                    || filename.contains("/")
                    || filename.contains("\\")) {

                return ResponseEntity.badRequest().build();
            }

            Path filePath = Paths.get("uploads").resolve(filename);
            Resource resource = new UrlResource(filePath.toUri());
            String contentType = Files.probeContentType(filePath);

            if(contentType == null){
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .body(resource);

        } catch (Exception e) {
            logger.error("File Not Found",e);
            return ResponseEntity.notFound().build();
        }
    }

    // ─── Get Notes by User Email ───────────────────────────────────
    @GetMapping("/my-notes/{email}")
    public List<Note> getMyNotes(@PathVariable String email) {
        return noteRepo.findByUserEmail(email);
    }
}
