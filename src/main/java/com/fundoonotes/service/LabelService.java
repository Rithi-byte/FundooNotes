package com.fundoonotes.service;

import com.fundoonotes.dto.request.LabelRequestDto;
import com.fundoonotes.dto.response.LabelResponseDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import java.util.List;

public interface LabelService {

    LabelResponseDto createLabel(Long userId, LabelRequestDto requestDto);

    List<LabelResponseDto> getLabels(Long userId);

    LabelResponseDto updateLabel(Long userId, Long labelId, LabelRequestDto requestDto);

    void deleteLabel(Long userId, Long labelId);

    List<NoteResponseDto> getNotesByLabel(Long userId, Long labelId);
}
