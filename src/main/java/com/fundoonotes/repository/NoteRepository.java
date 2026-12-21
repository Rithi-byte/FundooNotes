package com.fundoonotes.repository;

import com.fundoonotes.entity.Note;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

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

    // Keyword in the title or the description, trashed notes left out
    @Query("select n from Note n where n.user.id = :userId and n.trashed = false and "
            + "(lower(n.title) like lower(concat('%', :keyword, '%')) "
            + "or lower(n.description) like lower(concat('%', :keyword, '%'))) "
            + "order by n.pinned desc, n.updatedAt desc")
    List<Note> searchNotes(@Param("userId") Long userId, @Param("keyword") String keyword);

    List<Note> findByUserIdAndReminderIsNotNullAndTrashedFalseOrderByReminderAsc(Long userId);

    // Reminders whose time has come and that were not sent yet
    List<Note> findByReminderLessThanEqualAndReminderSentFalseAndTrashedFalse(LocalDateTime time);
}
