package com.project.tea.repository;

import com.project.tea.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository
 * - 로그인/회원가입에서 이메일로 사용자 조회 + 중복 체크 제공
 * - 같은 파일이 2개 있으면 부팅 때 충돌 → 반드시 이 파일 하나만 유지
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /** 로그인 때 이메일로 조회 */
    Optional<UserEntity> findByEmail(String email);

    /** 회원가입 중복 체크 */
    boolean existsByEmail(String email);
}
