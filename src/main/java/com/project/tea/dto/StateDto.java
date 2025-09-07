package com.project.tea.dto;

import com.project.tea.entity.StateEntity;
import lombok.Data;

/**
 * State 기본 DTO
 */
@Data
public class StateDto {
    private Long id;
    private String state;

    public static StateDto fromEntity(StateEntity entity) {
        if (entity == null) return null;
        StateDto dto = new StateDto();
        dto.setId(entity.getId());
        dto.setState(entity.getState());
        return dto;
    }

    public StateEntity toEntity() {
        StateEntity e = new StateEntity();
        if (this.id != null) e.setId(this.id);
        e.setState(this.state);
        return e;
    }
}
