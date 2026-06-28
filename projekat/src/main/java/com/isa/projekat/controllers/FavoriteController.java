package com.isa.projekat.controllers;

import com.isa.projekat.models.Favorite;
import com.isa.projekat.models.Note;
import com.isa.projekat.models.User;
import com.isa.projekat.repositories.FavoriteRepository;
import com.isa.projekat.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final JwtUtil jwtUtil;

    public FavoriteController(FavoriteRepository favoriteRepository, JwtUtil jwtUtil) {
        this.favoriteRepository = favoriteRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/toggle")
    public ResponseEntity<?> toggleFavorite(@RequestBody Map<String, Long> body, @RequestHeader("Authorization") String token) {
        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied"));
        }

        Long userId = body.get("userId");
        Long noteId = body.get("noteId");

        Optional<Favorite> existing = favoriteRepository.findByUserIdAndNoteId(userId, noteId);

        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return ResponseEntity.ok(Map.of("message", "Removed from favorites"));
        } else {
            Favorite fav = new Favorite();
            fav.setAddedAt(LocalDateTime.now());

            User u = new User(); u.setId(userId); fav.setUser(u);
            Note n = new Note(); n.setId(noteId); fav.setNote(n);

            favoriteRepository.save(fav);
            return ResponseEntity.ok(Map.of("message", "Added to favorites"));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getFavoritesByUser(@PathVariable Long userId, @RequestHeader("Authorization") String token) {
        if (token == null || jwtUtil.extractEmail(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Access Denied"));
        }
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        return ResponseEntity.ok(favorites);
    }
}
