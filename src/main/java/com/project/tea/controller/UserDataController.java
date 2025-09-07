// UserDataController.java
package com.project.tea.controller;

import com.project.tea.entity.UserDataEntity;
import com.project.tea.service.UserDataService;
import com.project.tea.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/userdata")
public class UserDataController {

    private final UserDataService userDataService;
    private final UserService userService;

    @PostMapping("/save")
    public String saveUserData(@RequestParam Long teaId,
                               @RequestParam(required = false) Long moodId,
                               @RequestParam(required = false) Long stateId,
                               @RequestParam(required = false) String memo,
                               RedirectAttributes ra) {
        Long userId = userService.getCurrentUserId();
        userDataService.saveUserData(userId, teaId, moodId, stateId, memo);
        ra.addFlashAttribute("message", "마이페이지에 저장되었습니다.");
        return "redirect:/userdata/mypage";
    }

    @GetMapping("/mypage")
    public String showUserData(Model model) {
        Long userId = userService.getCurrentUserId();
        List<UserDataEntity> list = userDataService.getUserDataByUserId(userId);
        model.addAttribute("userDataList", list);
        return "tea/mypage"; // ★
    }
}
