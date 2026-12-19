package com.notes.app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.notes.app.dto.request.TagRequest;
import com.notes.app.exception.ConflictException;
import com.notes.app.exception.NotFoundException;
import com.notes.app.model.Tag;
import com.notes.app.model.User;
import com.notes.app.repository.TagRepository;
import com.notes.app.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class TagServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    void createTag_whenNameAlreadyExists_throwsConflictException() {

        Long userId = 1L;
        String tagName = "Работа";
        Tag tag = new Tag(1L, tagName, null, null);
        TagRequest request = new TagRequest();
        request.setTagName(tagName);

        when(tagRepository.findByNameAndUserId(tagName, userId)).thenReturn(Optional.of(tag));

        assertThrows(ConflictException.class, () -> tagService.createTag(request, userId));
        verify(tagRepository, never()).save(any());
    }

    @Test
    void createTag_whenNameIsFree_saveAndReturnsTag() {

        Long userId = 1L;
        String tagName = "Работа";
        User user = new User(userId, "user", "qwerty123", null, null);
        TagRequest request = new TagRequest();
        request.setTagName(tagName);

        when(tagRepository.findByNameAndUserId(tagName, userId)).thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        Tag result = tagService.createTag(request, userId);

        assertEquals(tagName, result.getName());
        assertEquals(user, result.getUser());
        verify(tagRepository, times(1)).save(any(Tag.class));
    }

    @Test
    void deleteTagById_whenTagNotFound_throwsNotFoundException() {

        Long userId = 1L;
        Long tagId = 1L;

        when(tagRepository.findByIdAndUserId(tagId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> tagService.deleteTagById(tagId, userId));
    }

    @Test
    void deleteTagById_whenTagExists_deletesTag() {

        Long userId = 1L;
        Long tagId = 1L;
        Tag tag = new Tag(tagId, "Работа", null, null);

        when(tagRepository.findByIdAndUserId(tagId, userId)).thenReturn(Optional.of(tag));

        tagService.deleteTagById(tagId, userId);
        verify(tagRepository, times(1)).delete(tag);
    }
}