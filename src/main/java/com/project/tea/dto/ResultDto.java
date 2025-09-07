package com.project.tea.dto;

import com.project.tea.entity.TeaEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 추천 결과 DTO (메시지 + 추천 티 목록 + 결과 ID + 타입)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultDto {
    private String message;
    private List<TeaDto> teas;
    private Long resultId;   // moodId 또는 stateId
    private String type;     // "mood" | "state"

    /** Entity -> DTO 변환 (type 생략) */
    public static ResultDto from(String message, List<TeaEntity> teas, Long resultId) {
        List<TeaDto> teaDto = teas == null ? List.of()
                : teas.stream().map(TeaDto::fromEntity).collect(Collectors.toList());
        return new ResultDto(message, teaDto, resultId, null);
    }

    /** 이미 TeaDto 리스트를 가진 경우 (type 생략) */
    public static ResultDto fromDto(String message, List<TeaDto> teas, Long resultId) {
        return new ResultDto(message, teas, resultId, null);
    }

    /** TeaDto 리스트 + type 까지 세팅 */
    public static ResultDto fromDto(String message, List<TeaDto> teas, Long resultId, String type) {
        return new ResultDto(message, teas, resultId, type);
    }
}
