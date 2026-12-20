package com.hutech.matching.controller;

import com.hutech.matching.model.AppUser;
import com.hutech.matching.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/discover")
public class DiscoverController {

    @Autowired
    private IUserService userService;

    @GetMapping("/photos")
    public String photos(@RequestParam(value = "id", required = false) Long id, Model model) {
        return showScreen("photos", "discover/photos", id, model);
    }

    @GetMapping("/modal")
    public String modal(@RequestParam(value = "id", required = false) Long id, Model model) {
        return showScreen("modal", "discover/modal", id, model);
    }

    @GetMapping("/modal-v2")
    public String modalV2(@RequestParam(value = "id", required = false) Long id, Model model) {
        return showScreen("modal-v2", "discover/modal-v2", id, model);
    }

    @GetMapping("/no-footer")
    public String noFooter(@RequestParam(value = "id", required = false) Long id, Model model) {
        return showScreen("no-footer", "discover/no-footer", id, model);
    }

    private String showScreen(String screen, String template, Long id, Model model) {
        List<AppUser> people = userService.getDiscoverProfiles();
        AppUser person = selectPerson(people, id);
        model.addAttribute("people", people);
        model.addAttribute("person", person);
        model.addAttribute("screen", screen);
        return template;
    }

    private AppUser selectPerson(List<AppUser> people, Long id) {
        if (id != null) {
            AppUser selected = userService.getUserById(id);   // 404 nếu id không tồn tại
            for (AppUser user : people) {
                if (user.getId().equals(selected.getId())) {
                    return user;   // dùng bản đã khởi tạo photos trong getDiscoverProfiles()
                }
            }
            return selected;
        }
        for (AppUser user : people) {
            if (user.getPhotos() != null && !user.getPhotos().isEmpty()) {
                return user;
            }
        }
        return people.isEmpty() ? null : people.get(0);
    }
}
