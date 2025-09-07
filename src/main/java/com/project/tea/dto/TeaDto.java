package com.project.tea.dto;

import com.project.tea.entity.TeaEntity;
import lombok.Data;

/**
 * Tea 기본 DTO
 */
@Data
public class TeaDto {
    private Long id;
    private String name;
    private String content;
    private String eat;
    private String caution;

    public static TeaDto fromEntity(TeaEntity tea) {
        if (tea == null) return null;
        TeaDto dto = new TeaDto();
        dto.setId(tea.getId());
        dto.setName(tea.getName());
        dto.setContent(tea.getContent());
        dto.setEat(tea.getEat());
        dto.setCaution(tea.getCaution());
        return dto;
    }

    /** 신규 INSERT 시 id는 null 권장 */
    public TeaEntity toEntity() {
        TeaEntity e = new TeaEntity();
        if (this.id != null) e.setId(this.id);
        e.setName(this.name);
        e.setContent(this.content);
        e.setEat(this.eat);
        e.setCaution(this.caution);
        return e;
    }
}
