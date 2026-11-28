package com.notes.app.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import com.notes.app.dto.request.NoteRequest;
import com.notes.app.exception.NotFoundException;
import com.notes.app.model.Note;
import com.notes.app.model.Tag;
import com.notes.app.model.User;
import com.notes.app.repository.NoteRepository;
import com.notes.app.repository.UserRepository;
import com.notes.app.security.services.UserDetailsImpl;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteService {

    private final NoteRepository noteRepository;

    private final UserRepository userRepository;

    private final TagService tagService;

    public Note getNoteById(Long id) {
        return noteRepository.findByIdAndUserId(id, getUserId())
                .orElseThrow(() -> new NotFoundException("Note not found"));
    }

    public Note createNote(NoteRequest request) {

        Note note = new Note();
        User user = userRepository.findById(getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.getTagName() != null && !request.getTagName().isBlank()) {
            Tag tag = tagService.findTagByTagName(request.getTagName());
            note.setTagName(tag.getName());
            note.setTagColor(tag.getColor());
        }

        note.setUser(user);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());

        return noteRepository.save(note);
    }

    public Note updateNote(Long noteId, NoteRequest request) {
        Note note = noteRepository.findByIdAndUserId(noteId, getUserId())
                .orElseThrow(() -> new NotFoundException("Note not found"));

        if (request.getTagName() != null && !request.getTagName().isBlank()) {
            try {
                Tag tag = tagService.findTagByTagName(request.getTagName());
                note.setTagName(tag.getName());
                note.setTagColor(tag.getColor());
            } catch (RuntimeException e) {
                note.setTagName(null);
                note.setTagColor(null);
            }
        } else {
            note.setTagName(null);
            note.setTagColor(null);
        }

        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setUpdatedAt(LocalDateTime.now());

        return noteRepository.save(note);
    }

    public void deleteNote(Long id) {
        Note note = noteRepository.findByIdAndUserId(id, getUserId())
                .orElseThrow(() -> new NotFoundException("Note not found"));
        noteRepository.delete(note);
    }

    public Note toggleFavorite(Long id) {
        Note note = (noteRepository.findByIdAndUserId(id, getUserId()))
                .orElseThrow(() -> new NotFoundException("Note not found"));
            note.setIsFavorite(!note.getIsFavorite());
            return noteRepository.save(note);
    }

    public List<Note> search(String query, String tagName) {
        if (query != null && !query.isBlank()) {
            return noteRepository.findByQueryAndUserId(query, getUserId());
        }
        if (tagName != null && !tagName.isBlank()) {
            return noteRepository.findByTagNameAndUserId(tagName, getUserId());
        }
        return noteRepository.findByUserIdOrderByUpdatedAtDesc(getUserId());
    }

    private Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        return userDetails.getId();
    }
}
