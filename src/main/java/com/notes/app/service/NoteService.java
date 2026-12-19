package com.notes.app.service;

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

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteService {

    private final NoteRepository noteRepository;

    private final UserRepository userRepository;

    private final TagService tagService;

    public Note getNoteById(Long id, Long userId) {
        return noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));
    }

    public Note createNote(NoteRequest request, Long userId) {

        Note note = new Note();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        applyTag(note, request, userId);

        note.setUser(user);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());

        return noteRepository.save(note);
    }

    public Note updateNote(Long noteId, NoteRequest request, Long userId) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));

        applyTag(note, request, userId);

        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setUpdatedAt(LocalDateTime.now());

        return noteRepository.save(note);
    }

    public void deleteNote(Long id, Long userId) {
        Note note = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));
        noteRepository.delete(note);
    }

    public List<Note> getFavoriteNotes(Long userId) {
        return noteRepository.findFavoriteNotesByUserId(userId);
    }

    public Note toggleFavorite(Long id, Long userId) {
        Note note = noteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Note not found"));
        note.setIsFavorite(!note.getIsFavorite());
        return noteRepository.save(note);
    }

    public List<Note> search(String query, String tagName, Long userId) {
        if (query != null && !query.isBlank()) {
            return noteRepository.findByQueryAndUserId(query, userId);
        }
        if (tagName != null && !tagName.isBlank()) {
            return noteRepository.findByTagNameAndUserId(tagName, userId);
        }
        return noteRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    private void applyTag(Note note, NoteRequest request, Long userId) {
        String name = request.getTagName();
        if (name == null) {
            return;
        }
        if (name.isBlank()) {
            note.setTagName(null);
            note.setTagColor(null);
        } else if (request.getTagColor() != null) {
            note.setTagName(name);
            note.setTagColor(request.getTagColor());
        } else if (!name.equals(note.getTagName())) {
            Tag tag = tagService.findTagByTagName(request.getTagName(), userId);
            note.setTagName(tag.getName());
            note.setTagColor(tag.getColor());
        }
    }
}
