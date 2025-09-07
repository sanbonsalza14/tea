package com.project.tea.dto;

import com.project.tea.entity.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 마이페이지 저장용 UserData DTO
 * - 연관은 id 참조만 세워 영속성 컨텍스트에서 실제 엔티티로 대체
 */
@Data
public class UserDataDto {
    private Long id;

    private Long userId;
    private Long teaId;
    private Long moodId;
    private Long stateId;

    private LocalDate date;
    private String memo;
    private LocalDateTime updateDate;

    public static UserDataDto fromEntity(UserDataEntity e) {
        if (e == null) return null;
        UserDataDto dto = new UserDataDto();
        dto.setId(e.getId());
        dto.setDate(e.getDate());
        dto.setMemo(e.getMemo());
        dto.setUpdateDate(e.getUpdateDate());
        if (e.getUser()  != null) dto.setUserId(e.getUser().getId());
        if (e.getTea()   != null) dto.setTeaId(e.getTea().getId());
        if (e.getMood()  != null) dto.setMoodId(e.getMood().getId());
        if (e.getState() != null) dto.setStateId(e.getState().getId());
        return dto;
    }

    /** 연관은 PK만 세워 참조한다. (실제 로딩/검증은 서비스 계층) */
    public UserDataEntity toEntity() {
        UserDataEntity e = new UserDataEntity();
        if (this.id != null) e.setId(this.id);
        e.setDate(this.date);
        e.setMemo(this.memo);
        e.setUpdateDate(this.updateDate);

        if (this.userId != null) {
            UserEntity u = new UserEntity();
            u.setId(this.userId);
            e.setUser(u);
        }
        if (this.teaId != null) {
            TeaEntity t = new TeaEntity();
            t.setId(this.teaId);
            e.setTea(t);
        }
        if (this.moodId != null) {
            MoodEntity m = new MoodEntity();
            m.setId(this.moodId);
            e.setMood(m);
        }
        if (this.stateId != null) {
            StateEntity s = new StateEntity();
            s.setId(this.stateId);
            e.setState(s);
        }
        return e;
    }
}
