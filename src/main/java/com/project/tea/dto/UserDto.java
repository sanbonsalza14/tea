package com.project.tea.dto;

import com.project.tea.entity.UserEntity;
import lombok.Data;

/**
 * User DTO
 * password는 서비스(UserService)에서 반드시 BCrypt 인코딩 후 저장할 것.
 */
@Data
public class UserDto {
    private Long id;
    private String email;
    private String password; // 평문 → 서비스에서 인코딩
    private String nickname;

    public static UserDto fromEntity(UserEntity e) {
        if (e == null) return null;
        UserDto dto = new UserDto();
        dto.setId(e.getId());
        dto.setEmail(e.getEmail());
        dto.setNickname(e.getNickname());
        // password는 보안상 역매핑하지 않음
        return dto;
    }

    /** 주의: password는 인코딩되지 않음 → 서비스에서 처리 */
    public UserEntity toEntity() {
        return UserEntity.builder()
                .id(this.id) // 수정 시 사용 가능(신규는 null)
                .email(this.email)
                .password(this.password)
                .nickname(this.nickname)
                .build();
    }
}
