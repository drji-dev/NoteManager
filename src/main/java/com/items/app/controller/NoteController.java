package com.items.app.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.items.app.dto.request.NoteRequest;
import com.items.app.dto.response.NoteResponse;
import com.items.app.model.Note;
import com.items.app.service.NoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class NoteController {
    
    private final NoteService itemService;

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getItemById(@PathVariable Long id) {
        return itemService.getItemById(id).map(item -> ResponseEntity.ok(convertToResponse(item))).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<NoteResponse>> getAllItems(@RequestParam(required = false) String tag, @RequestParam(required = false) String q) {    
        return ResponseEntity.ok(itemService.search(q, tag).stream().map(this::convertToResponse).toList());
    }

    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody NoteRequest request) {
        Note item = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponse(item));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNoteById(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {
        Note updateNote = itemService.updateItem(id, request);
        
        if (updateNote != null) {
            return ResponseEntity.ok(convertToResponse(updateNote));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoteById(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/favorite")
    public ResponseEntity<NoteResponse> toogleFavorite(@PathVariable Long id) {
        Note item = itemService.toggleFavorite(id);
        if(item != null) {
            return ResponseEntity.ok(convertToResponse(item));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<NoteResponse>> getFavoriteNotes() {
        List<Note> notes = itemService.getFavoriteItems();
        List<NoteResponse> response = notes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    private NoteResponse convertToResponse(Note item) {
        
           NoteResponse response = new NoteResponse();
           
            response.setId(item.getId());
            response.setTitle(item.getTitle());
            response.setContent(item.getContent());
            response.setCreatedAt(item.getCreatedAt());
            response.setUpdatedAt(item.getUpdatedAt());
            response.setIsFavorite(item.getIsFavorite());
            response.setTagName(item.getTagName() != null ? item.getTagName() : null);
            response.setTagColor(item.getTagColor());

            return response;
    }

}
