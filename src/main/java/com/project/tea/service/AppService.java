package com.project.tea.service;

import com.project.tea.dto.ResultDto;
import com.project.tea.dto.TeaDto;
import com.project.tea.entity.*;
import com.project.tea.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AppService (통합 비즈니스 로직)
 * - 회원가입
 * - 현재 로그인 사용자 조회
 * - 무드 분석(5개 선택) → 메시지 + 티 추천
 * - 상태 추천(단일) → 메시지 + 티 추천
 * - 추천 결과 마이페이지 저장/조회
 */
@Service
@RequiredArgsConstructor
public class AppService {

    // 보안/사용자
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // 도메인
    private final MoodRepository moodRepository;
    private final StateRepository stateRepository;
    private final TeaRepository teaRepository;
    private final ResultRepository resultRepository;

    // 기록
    private final UserDataRepository userDataRepository;

    // ---------------- 공동 유틸 ----------------

    /** SecurityContext 에서 로그인한 이메일 반환 */
    public String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            throw new RuntimeException("로그인이 필요합니다.");
        }
        return auth.getName();
    }

    /** 로그인 사용자 ID */
    public Long currentUserId() {
        String email = currentEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("로그인한 유저를 찾을 수 없습니다: " + email))
                .getId();
    }

    // ---------------- 회원가입 ----------------

    public void signup(String email, String password, String confirmPassword, String nickname) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("이메일을 입력하세요.");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("비밀번호를 입력하세요.");
        if (!password.equals(confirmPassword)) throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        if (userRepository.existsByEmail(email)) throw new IllegalArgumentException("이미 가입된 이메일입니다.");

        UserEntity user = UserEntity.builder()
                .email(email)
                .password(passwordEncoder.encode(password)) // 반드시 인코딩 저장
                .nickname(nickname)
                .build();
        userRepository.save(user);
    }

    // ---------------- 무드 분석 ----------------

    /**
     * 체크된 무드 항목 점수(Map) → 가장 점수 높은 Mood 추출 → 메시지 + 티 목록
     */
    public ResultDto analyzeMood(Map<Long, Integer> scores) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("선택된 무드가 없습니다.");
        }

        Long targetMoodId = scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseThrow();

        MoodEntity mood = moodRepository.findById(targetMoodId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 Mood ID: " + targetMoodId));

        List<TeaDto> teas = mood.getTeas().stream()
                .map(TeaDto::fromEntity)
                .collect(Collectors.toList());

        ResultEntity random = resultRepository.findRandomByMood(targetMoodId);
        if (random == null) throw new IllegalArgumentException("해당 Mood 메시지가 없습니다: " + targetMoodId);

        return ResultDto.fromDto(random.getResult(), teas, targetMoodId, "mood");
    }

    // ---------------- 상태 추천 ----------------

    public ResultDto recommendByState(Long stateId) {
        StateEntity state = stateRepository.findById(stateId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 State ID: " + stateId));

        List<TeaDto> teas = state.getTeas().stream()
                .map(TeaDto::fromEntity)
                .collect(Collectors.toList());

        ResultEntity message = resultRepository.findByState(stateId);
        if (message == null) throw new IllegalArgumentException("해당 State 메시지가 없습니다: " + stateId);

        return ResultDto.fromDto(message.getResult(), teas, stateId, "state");
    }

    // ---------------- 마이페이지 저장/조회 ----------------

    public void saveUserData(Long userId, Long teaId, Long moodId, Long stateId, String memo) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 유저입니다: " + userId));
        TeaEntity tea = teaRepository.findById(teaId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 티입니다: " + teaId));

        MoodEntity mood = null;
        if (moodId != null) {
            mood = moodRepository.findById(moodId)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 Mood입니다: " + moodId));
        }

        StateEntity state = null;
        if (stateId != null) {
            state = stateRepository.findById(stateId)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 State입니다: " + stateId));
        }

        UserDataEntity row = UserDataEntity.builder()
                .user(user)
                .tea(tea)
                .mood(mood)
                .state(state)
                .memo(memo)
                .date(LocalDate.now())
                .updateDate(LocalDateTime.now())
                .build();

        userDataRepository.save(row);
    }

    public List<UserDataEntity> getUserData(Long userId) {
        return userDataRepository.findByUser_Id(userId);
    }
}
