package com.fundoonotes.service.impl;

import com.fundoonotes.dto.request.LabelRequestDto;
import com.fundoonotes.dto.response.LabelResponseDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.entity.Label;
import com.fundoonotes.entity.Note;
import com.fundoonotes.entity.User;
import com.fundoonotes.exception.LabelAlreadyExistsException;
import com.fundoonotes.exception.LabelNotFoundException;
import com.fundoonotes.exception.UserNotFoundException;
import com.fundoonotes.repository.LabelRepository;
import com.fundoonotes.repository.NoteRepository;
import com.fundoonotes.repository.UserRepository;
import com.fundoonotes.service.LabelService;
import com.fundoonotes.util.NoteMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LabelServiceImpl implements LabelService {

    private final LabelRepository labelRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Override
    @CacheEvict(value = "labels", key = "#userId")
    public LabelResponseDto createLabel(Long userId, LabelRequestDto requestDto) {
        String name = requestDto.getName().trim();
        if (labelRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new LabelAlreadyExistsException("Label already exists: " + name);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Label label = new Label();
        label.setName(name);
        label.setUser(user);
        Label savedLabel = labelRepository.save(label);
        log.info("Label {} created by user {}", savedLabel.getId(), userId);
        return toResponse(savedLabel);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "labels", key = "#userId")
    public List<LabelResponseDto> getLabels(Long userId) {
        log.debug("Loading labels of user {} from the database", userId);
        return labelRepository.findByUserIdOrderByNameAsc(userId).stream().map(this::toResponse).toList();
    }

    @Override
    // A renamed label also changes the cached notes that show it
    @Caching(evict = {@CacheEvict(value = "labels", key = "#userId"), @CacheEvict(value = "notes", key = "#userId")})
    public LabelResponseDto updateLabel(Long userId, Long labelId, LabelRequestDto requestDto) {
        Label label = findLabel(userId, labelId);
        String name = requestDto.getName().trim();
        if (!label.getName().equalsIgnoreCase(name) && labelRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new LabelAlreadyExistsException("Label already exists: " + name);
        }
        label.setName(name);
        log.info("Label {} renamed", labelId);
        return toResponse(labelRepository.save(label));
    }

    @Override
    @Caching(evict = {@CacheEvict(value = "labels", key = "#userId"), @CacheEvict(value = "notes", key = "#userId")})
    public void deleteLabel(Long userId, Long labelId) {
        Label label = findLabel(userId, labelId);
        // Take the label off every note first
        for (Note note : noteRepository.findByLabelsId(labelId)) {
            note.getLabels().remove(label);
        }
        labelRepository.delete(label);
        log.info("Label {} deleted", labelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> getNotesByLabel(Long userId, Long labelId) {
        findLabel(userId, labelId);
        return noteRepository.findByUserIdAndLabelsIdAndTrashedFalseOrderByPinnedDescUpdatedAtDesc(userId, labelId)
                .stream().map(NoteMapper::toResponse).toList();
    }

    private Label findLabel(Long userId, Long labelId) {
        return labelRepository.findByIdAndUserId(labelId, userId)
                .orElseThrow(() -> new LabelNotFoundException("Label not found with id: " + labelId));
    }

    private LabelResponseDto toResponse(Label label) {
        return new LabelResponseDto(label.getId(), label.getName());
    }
}
