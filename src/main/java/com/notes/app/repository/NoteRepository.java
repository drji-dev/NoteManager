package com.notes.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.notes.app.model.Note;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    Optional<Note> findByIdAndUserId(Long id, Long userId);

    List<Note> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @Query("SELECT n FROM Note n WHERE n.tagName = :tagName AND n.user.id = :userId ORDER BY n.updatedAt DESC")
    List<Note> findByTagNameAndUserId(@Param("tagName") String tagName, @Param("userId") Long userId);

    @Query("SELECT n FROM Note n WHERE n.isFavorite = true AND n.user.id = :userId ORDER BY n.updatedAt DESC")
    List<Note> findFavoriteNotesByUserId(@Param("userId") Long userId);

    @Query("SELECT n FROM Note n WHERE n.user.id = :userId AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(n.content) LIKE LOWER(CONCAT('%', :query, '%'))) ORDER BY n.updatedAt DESC")
    List<Note> findByQueryAndUserId(@Param("query") String query, @Param("userId") Long userId);
}
