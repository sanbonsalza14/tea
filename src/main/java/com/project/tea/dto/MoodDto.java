package com.project.tea.dto;

import com.project.tea.entity.MoodEntity;
import lombok.Data;

/**
 * Mood 기본 DTO
 */
@Data
public class MoodDto {
    private Long id;
    private String mood;

    public static MoodDto fromEntity(MoodEntity entity) {
        if (entity == null) return null;
        MoodDto dto = new MoodDto();
        dto.setId(entity.getId());
        dto.setMood(entity.getMood());
        return dto;
    }

    /**
     * 주의: 신규 INSERT 용이라면 id는 null 이어야 함.
     * 참조/수정 용일 때만 id를 세팅한다.
     */
    public MoodEntity toEntity() {
        MoodEntity e = new MoodEntity();
        if (this.id != null) e.setId(this.id);
        e.setMood(this.mood);
        return e;
    }
}
