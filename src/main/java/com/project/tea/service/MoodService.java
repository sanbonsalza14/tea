package com.project.tea.service;

import com.project.tea.dto.ResultDto;
import com.project.tea.dto.TeaDto;
import com.project.tea.entity.MoodCheckEntity;
import com.project.tea.entity.MoodEntity;
import com.project.tea.repository.MoodCheckRepository;
import com.project.tea.repository.TeaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodCheckRepository moodCheckRepository;
    private final ResultService resultService;
    private final TeaRepository teaRepository;

    /**
     * 체크된 MoodCheck ID들(=선택값)로 Mood를 가중 집계 → 최고 점수 Mood 추천
     * @param scores key: MoodCheck.id, value: 가중치(기본 1)
     */
    public ResultDto analyzeMood(Map<Long, Integer> scores) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("선택값이 없습니다.");
        }

        List<MoodCheckEntity> checks = moodCheckRepository.findAllById(scores.keySet());

        Map<MoodEntity, Integer> moodScore = new HashMap<>();
        for (MoodCheckEntity c : checks) {
            int w = scores.getOrDefault(c.getId(), 0);
            moodScore.merge(c.getMood(), w, Integer::sum);
        }

        MoodEntity topMood = moodScore.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseThrow(() -> new IllegalArgumentException("유효한 Mood가 없습니다."));

        var teas = teaRepository.findByMood(topMood).stream()
                .map(TeaDto::fromEntity).toList();

        String message = resultService.getRandomMoodMessage(topMood.getId());
        // 👇 공식 4-인자 메서드에 맞춰 호출
        return resultService.toResultDto(message, teas, topMood.getId(), "mood");
    }
}
