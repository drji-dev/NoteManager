package com.notes.app.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notes.app.dto.request.TagRequest;
import com.notes.app.exception.ConflictException;
import com.notes.app.exception.NotFoundException;
import com.notes.app.model.Tag;
import com.notes.app.model.User;
import com.notes.app.repository.TagRepository;
import com.notes.app.repository.UserRepository;
import com.notes.app.security.services.UserDetailsImpl;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TagService {

    private final TagRepository tagRepository;

    private final UserRepository userRepository;

    private static final String DEFAULT_COLOR = "#FFFFFF";

    public Tag getTagById(Long id) {
        return (tagRepository.findByIdAndUserId(id, getUserId()))
                .orElseThrow(() -> new NotFoundException("Tag not found"));
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAllByUserId(getUserId());
    }

    public Tag createTag(TagRequest request) {

        if (tagRepository.findByNameAndUserId(request.getTagName(), getUserId()).isPresent()) {
            throw new ConflictException("Тег с таким именем уже существует");
        }

        Tag tag = new Tag();

        User user = userRepository.findById(getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        tag.setName(request.getTagName());
        tag.setUser(user);

        if (request.getColor() != null) {
            tag.setColor(request.getColor());
        } else {
            tag.setColor(DEFAULT_COLOR);
        }

        return tagRepository.save(tag);
    }

    public Tag updateTagById(Long tagId, TagRequest request) {

        Tag tag = tagRepository.findByIdAndUserId(tagId, getUserId())
                .orElseThrow(() -> new NotFoundException("Tag not found"));

        String newName = request.getTagName();
        if (request.getTagName() != null && !request.getTagName().equals(tag.getName())) {

            if (tagRepository.findByNameAndUserId(newName, getUserId()).isPresent()) {
                    throw new ConflictException("Tag with name '" + newName + "' already exists");
            }

            tag.setName(newName);
        }

        if (request.getColor() != null) {
                tag.setColor(request.getColor());
            }
        return tagRepository.save(tag);
    }

    public void deleteTagById(Long id) {
        Tag tag = tagRepository.findByIdAndUserId(id, getUserId())
                .orElseThrow(() -> new NotFoundException("Tag not found"));
        tagRepository.delete(tag);
    }

    public Tag findTagByTagName(String tagName) {
        return tagRepository.findByNameAndUserId(tagName, getUserId())
                .orElseThrow(() -> new NotFoundException("Tag not found"));
    }

    private Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        return userDetails.getId();
    }
}
