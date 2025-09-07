// StateController.java
package com.project.tea.controller;

import com.project.tea.dto.ResultDto;
import com.project.tea.service.StateService;
import com.project.tea.service.UserDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/state")
public class StateController {

    private final StateService stateService;
    private final UserDataService userDataService;

    @GetMapping("/checklist")
    public String showStateChecklist() { return "tea/stateCheck"; } // ★

    @PostMapping("/submit")
    public String submitStateChecklist(@RequestParam Long stateId,
                                       @RequestParam Long userId,
                                       RedirectAttributes ra) {
        try {
            ResultDto resultDto = stateService.recommendByState(stateId);
            userDataService.saveUserData(
                    userId,
                    resultDto.getTeas().get(0).getId(),
                    null,
                    resultDto.getResultId(),
                    null
            );
            ra.addFlashAttribute("result", resultDto);
            return "redirect:/state/result";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/state/checklist";
        }
    }

    @GetMapping("/result")
    public String showStateResult() { return "tea/result"; } // ★
}
