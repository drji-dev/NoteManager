package com.notes.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.notes.app.dto.request.NoteRequest;
import com.notes.app.dto.response.NoteResponse;
import com.notes.app.model.Note;
import com.notes.app.security.services.UserDetailsImpl;
import com.notes.app.service.NoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        Note note = noteService.getNoteById(id, userDetailsImpl.getId());
        return ResponseEntity.ok(convertToResponse(note));
    }

    @GetMapping
    public ResponseEntity<List<NoteResponse>> getAllNotes(@RequestParam(required = false) String tag,
            @RequestParam(required = false) String q, @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity
                .ok(noteService.search(q, tag, userDetailsImpl.getId()).stream().map(this::convertToResponse).toList());
    }

    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody NoteRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        Note note = noteService.createNote(request, userDetailsImpl.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponse(note));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNoteById(@PathVariable Long id, @Valid @RequestBody NoteRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity.ok(convertToResponse(noteService.updateNote(id, request, userDetailsImpl.getId())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoteById(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        noteService.deleteNote(id, userDetailsImpl.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<NoteResponse>> getFavoriteNotes(
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity.ok(
                noteService.getFavoriteNotes(userDetailsImpl.getId()).stream().map(this::convertToResponse).toList());
    }

    @PutMapping("/{id}/favorite")
    public ResponseEntity<NoteResponse> toggleFavorite(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity.ok(convertToResponse(noteService.toggleFavorite(id, userDetailsImpl.getId())));
    }

    private NoteResponse convertToResponse(Note note) {

        NoteResponse response = new NoteResponse();

        response.setId(note.getId());
        response.setTitle(note.getTitle());
        response.setContent(note.getContent());
        response.setCreatedAt(note.getCreatedAt());
        response.setUpdatedAt(note.getUpdatedAt());
        response.setIsFavorite(note.getIsFavorite());
        response.setTagName(note.getTagName());
        response.setTagColor(note.getTagColor());

        return response;
    }

}
