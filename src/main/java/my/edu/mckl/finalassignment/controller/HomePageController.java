package my.edu.mckl.finalassignment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {
    @GetMapping({"/", "/homepage"})
    public String home() {
        return "homepage";
    }
}