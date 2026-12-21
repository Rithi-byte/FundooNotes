package com.fundoonotes.repository;

import com.fundoonotes.entity.Note;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // A note is found only if it belongs to this user
    Optional<Note> findByIdAndUserId(Long id, Long userId);

    List<Note> findByUserId(Long userId);

    // Notes on the main page: pinned first, newest first
    List<Note> findByUserIdAndArchivedFalseAndTrashedFalseOrderByPinnedDescUpdatedAtDesc(Long userId);

    List<Note> findByUserIdAndArchivedTrueAndTrashedFalseOrderByUpdatedAtDesc(Long userId);

    List<Note> findByUserIdAndTrashedTrueOrderByUpdatedAtDesc(Long userId);

    List<Note> findByUserIdAndLabelsIdAndTrashedFalseOrderByPinnedDescUpdatedAtDesc(Long userId, Long labelId);

    List<Note> findByLabelsId(Long labelId);
}
