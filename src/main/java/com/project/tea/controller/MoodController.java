// MoodController.java
package com.project.tea.controller;

import com.project.tea.dto.ResultDto;
import com.project.tea.service.MoodService;
import com.project.tea.service.UserDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/mood")
public class MoodController {

    private final MoodService moodService;
    private final UserDataService userDataService;

    @GetMapping("/checklist")
    public String showMoodChecklist() { return "tea/moodCheck"; } // ★

    @PostMapping("/submit")
    public String submitMoodChecklist(@RequestParam Map<Long,Integer> checkedIds,
                                      @RequestParam Long userId,
                                      RedirectAttributes ra) {
        try {
            if (checkedIds == null || checkedIds.size() != 5)
                throw new IllegalArgumentException("체크리스트는 반드시 5개 선택해야 합니다.");

            ResultDto resultDto = moodService.analyzeMood(checkedIds);

            userDataService.saveUserData(
                    userId,
                    resultDto.getTeas().get(0).getId(),
                    resultDto.getResultId(),
                    null,
                    null
            );

            ra.addFlashAttribute("result", resultDto);
            return "redirect:/mood/result";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/mood/checklist";
        }
    }

    @GetMapping("/result")
    public String showMoodResult() { return "tea/result"; } // ★
}
