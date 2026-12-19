package com.notes.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.notes.app.dto.request.TagRequest;
import com.notes.app.dto.response.TagResponse;
import com.notes.app.model.Tag;
import com.notes.app.security.services.UserDetailsImpl;
import com.notes.app.service.TagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTagById(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        Tag tag = tagService.getTagById(id, userDetailsImpl.getId());
        return ResponseEntity.ok(convertToResponse(tag));
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAllTag(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity
                .ok(tagService.getAllTags(userDetailsImpl.getId()).stream().map(this::convertToResponse).toList());
    }

    @PostMapping()
    public ResponseEntity<TagResponse> createTag(@Valid @RequestBody TagRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        Tag tag = tagService.createTag(request, userDetailsImpl.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponse(tag));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> updateTagById(@PathVariable Long id, @Valid @RequestBody TagRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        return ResponseEntity.ok(convertToResponse(tagService.updateTagById(id, request, userDetailsImpl.getId())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTagById(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetailsImpl) {
        tagService.deleteTagById(id, userDetailsImpl.getId());
        return ResponseEntity.noContent().build();
    }

    private TagResponse convertToResponse(Tag tag) {

        TagResponse response = new TagResponse();
        response.setId(tag.getId());
        response.setColor(tag.getColor());
        response.setTagName(tag.getName());

        return response;
    }
}
