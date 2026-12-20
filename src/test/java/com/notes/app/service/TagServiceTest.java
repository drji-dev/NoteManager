package com.notes.app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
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

    private static final Long USER_ID = 1L;
    private static final Long TAG_ID = 10L;
    private static final String TAG_NAME = "Работа";
    private static final Long OTHER_TAG_ID = 20L;
    private static final String OTHER_TAG_NAME = "Дом";

    @Test
    void getTagById_whenTagExists_returnsTag() {

        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.of(tag));

        Tag result = tagService.getTagById(TAG_ID, USER_ID);
        assertEquals(tag, result);
    }

    @Test
    void getTagById_whenTagNotFound_throwsNotFoundException() {

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> tagService.getTagById(TAG_ID, USER_ID));
    }

    @Test
    void getAllTags_whenUserHasTags_returnsAllTags() {

        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        Tag otherTag = new Tag(OTHER_TAG_ID, OTHER_TAG_NAME, null, null);

        when(tagRepository.findAllByUserId(USER_ID)).thenReturn(List.of(tag, otherTag));

        List<Tag> result = tagService.getAllTags(USER_ID);

        assertEquals(2, result.size());
        assertEquals(tag, result.get(0));
        assertEquals(otherTag, result.get(1));
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void getAllTags_whenUserHasNoTags_returnsEmptyList() {

        when(tagRepository.findAllByUserId(USER_ID)).thenReturn(List.of());

        List<Tag> result = tagService.getAllTags(USER_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createTag_whenNameAlreadyExists_throwsConflictException() {

        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        TagRequest request = new TagRequest();
        request.setTagName(TAG_NAME);

        when(tagRepository.findByNameAndUserId(TAG_NAME, USER_ID)).thenReturn(Optional.of(tag));

        assertThrows(ConflictException.class, () -> tagService.createTag(request, USER_ID));
        verify(tagRepository, never()).save(any());
    }

    @Test
    void createTag_whenNameIsFree_saveAndReturnsTag() {

        User user = new User(USER_ID, "user", "qwerty123", null, null);
        TagRequest request = new TagRequest();
        request.setTagName(TAG_NAME);

        when(tagRepository.findByNameAndUserId(TAG_NAME, USER_ID)).thenReturn(Optional.empty());
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        Tag result = tagService.createTag(request, USER_ID);

        assertEquals(TAG_NAME, result.getName());
        assertEquals(user, result.getUser());
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    void updateTagById_whenNewNameIsFree_updatesName() {

        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        TagRequest request = new TagRequest();
        request.setTagName(OTHER_TAG_NAME);

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.of(tag));
        when(tagRepository.findByNameAndUserId(OTHER_TAG_NAME, USER_ID)).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        Tag result = tagService.updateTagById(TAG_ID, request, USER_ID);
        assertEquals(OTHER_TAG_NAME, result.getName());
        assertNull(request.getColor());
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    void updateTagById_whenOnlyColorProvided_updatesColorKeepsName() {

        String color = "#ffffff";
        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        TagRequest request = new TagRequest();
        request.setColor(color);

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.of(tag));
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        Tag result = tagService.updateTagById(TAG_ID, request, USER_ID);
        assertEquals(TAG_NAME, result.getName());
        assertEquals(color, result.getColor());
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    void updateTagById_whenTagNotFound_throwsNotFoundException() {

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> tagService.updateTagById(TAG_ID, new TagRequest(), USER_ID));
        verify(tagRepository, never()).save(any());
    }

    @Test
    void updateTagById_whenNewNameAlreadyExists_throwsConflictException() {

        Tag tag = new Tag(TAG_ID, TAG_NAME, null, null);
        Tag tagWithNewName = new Tag(OTHER_TAG_ID, OTHER_TAG_NAME, null, null);
        TagRequest request = new TagRequest();
        request.setTagName(OTHER_TAG_NAME);

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.of(tag));
        when(tagRepository.findByNameAndUserId(OTHER_TAG_NAME, USER_ID)).thenReturn(Optional.of(tagWithNewName));

        assertEquals(TAG_NAME, tag.getName());
        assertThrows(ConflictException.class, () -> tagService.updateTagById(TAG_ID, request, USER_ID));
        verify(tagRepository, never()).save(any());
    }

    @Test
    void deleteTagById_whenTagNotFound_throwsNotFoundException() {

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> tagService.deleteTagById(TAG_ID, USER_ID));
        verify(tagRepository, never()).delete(any());
    }

    @Test
    void deleteTagById_whenTagExists_deletesTag() {

        Tag tag = new Tag(TAG_ID, "Работа", null, null);

        when(tagRepository.findByIdAndUserId(TAG_ID, USER_ID)).thenReturn(Optional.of(tag));

        tagService.deleteTagById(TAG_ID, USER_ID);
        verify(tagRepository).delete(tag);
    }
}