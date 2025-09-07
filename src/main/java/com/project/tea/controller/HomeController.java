// HomeController.java
package com.project.tea.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/") public String root() { return "redirect:/main"; }
    @GetMapping("/main") public String main() { return "tea/main"; } // ★
}
