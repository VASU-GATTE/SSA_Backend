package com.studyassistant.service;

import com.studyassistant.entity.Note;
import com.studyassistant.repository.NoteRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class NoteService{
    @Autowired
    private NoteRepository noteRepo;

    public Note save(Note note){
        return noteRepo.save(note);
    }
    public String extractText(String filename) {

        try {

            File file = new File("uploads/" + filename);

            PDDocument document = Loader.loadPDF(file);

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            document.close();

            return text;

        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to read PDF";
        }
    }
    
}
