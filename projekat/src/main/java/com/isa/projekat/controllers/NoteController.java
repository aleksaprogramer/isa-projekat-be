package com.isa.projekat.controllers;

import com.isa.projekat.models.Note;
import com.isa.projekat.services.NoteService;
import com.isa.projekat.security.JwtUtil; // Dodaj import
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "*")
public class NoteController {

    private final NoteService noteService;
    private final JwtUtil jwtUtil;

    public NoteController(NoteService noteService, JwtUtil jwtUtil) {
        this.noteService = noteService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<?> createNote(@RequestBody Note note, @RequestHeader(value = "Authorization", required = false) String token) {

        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied: Invalid Token"));
        }

        return ResponseEntity.ok(noteService.createNote(note));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotesByUser(@PathVariable Long userId, @RequestHeader(value = "Authorization", required = false) String token) {

        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied: Invalid Token"));
        }

        return ResponseEntity.ok(noteService.getNotesByUserId(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, @RequestHeader(value = "Authorization", required = false) String token) {

        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied: Invalid Token"));
        }

        noteService.deleteNote(id);
        return ResponseEntity.ok(Map.of("message", "Note deleted successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @RequestBody Note noteDetails, @RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied"));
        }
        try {
            Note updatedNote = noteService.updateNote(id, noteDetails);
            return ResponseEntity.ok(updatedNote);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
