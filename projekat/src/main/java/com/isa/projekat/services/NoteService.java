package com.isa.projekat.services;

import com.isa.projekat.models.Note;
import com.isa.projekat.repositories.NoteRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Note createNote(Note note) {
        note.setCreatedAt(java.time.LocalDateTime.now());
        return noteRepository.save(note);
    }

    public List<Note> getNotesByUserId(Long userId) {
        return noteRepository.findByUserId(userId);
    }

    public void deleteNote(Long noteId) {
        noteRepository.deleteById(noteId);
    }

    public Note updateNote(Long noteId, Note noteDetails) {
        Note existingNote = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found with id: " + noteId));

        existingNote.setTitle(noteDetails.getTitle());
        existingNote.setContent(noteDetails.getContent());

        if (noteDetails.getCategory() != null) {
            existingNote.setCategory(noteDetails.getCategory());
        }

        return noteRepository.save(existingNote);
    }
}
