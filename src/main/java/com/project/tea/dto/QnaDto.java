package com.project.tea.dto;

import com.project.tea.entity.QnaEntity;
import com.project.tea.entity.UserEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * QnA DTO (유저는 FK만 노출)
 */
@Data
@NoArgsConstructor
public class QnaDto {
    private Long id;
    private String title;
    private String post;
    private String answer;

    // 연관: FK만 노출 + 편의 정보
    private Long userId;
    private String userNickname;
    private String userEmail;

    public static QnaDto fromEntity(QnaEntity e) {
        if (e == null) return null;
        QnaDto dto = new QnaDto();
        dto.setId(e.getId());
        dto.setTitle(e.getTitle());
        dto.setPost(e.getPost());
        dto.setAnswer(e.getAnswer());
        if (e.getUser() != null) {
            dto.setUserId(e.getUser().getId());
            dto.setUserNickname(e.getUser().getNickname());
            dto.setUserEmail(e.getUser().getEmail());
        }
        return dto;
    }

    /** User는 id 참조만 세운다. (실제 유효성은 서비스/리포지토리에서 검증) */
    public QnaEntity toEntity() {
        QnaEntity e = new QnaEntity();
        if (this.id != null) e.setId(this.id);
        e.setTitle(this.title);
        e.setPost(this.post);
        e.setAnswer(this.answer);

        if (this.userId != null) {
            e.setUser(UserEntity.builder().id(this.userId).build());
        }
        return e;
    }
}
