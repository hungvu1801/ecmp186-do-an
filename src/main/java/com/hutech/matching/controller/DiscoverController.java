package com.hutech.matching.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Màn Discover (Dark Mode).
 * Hồ sơ trên thẻ đang là dữ liệu mẫu đúng frame Figma.
 * Nối service thật: thay {@link #sampleProfile()} bằng lời gọi service
 * (ví dụ IUserService) trả về hồ sơ gợi ý kế tiếp — tên, tuổi, bio,
 * nhãn, khoảng cách và đường dẫn ảnh.
 */
@Controller
public class DiscoverController {

    @GetMapping("/discover")
    public String discover(Model model) {
        model.addAttribute("shell", "discover");
        model.addAttribute("viewerAvatar", "/img/discover/avatar.png");
        model.addAttribute("profile", sampleProfile());
        return "discover";
    }

    private static Profile sampleProfile() {
        return new Profile(
                "Seraphina",
                24,
                true,
                "Seeking a soul who appreciates the quiet beauty of a morning ritual and the depth of a midnight conversation.",
                "2 Miles Away",
                "/img/discover/profile.png",
                List.of(
                        new Tag("Astrologist", "tone-teal"),
                        new Tag("Artist", "tone-violet")
                )
        );
    }

    public record Profile(
            String name,
            int age,
            boolean verified,
            String bio,
            String distance,
            String photo,
            List<Tag> tags
    ) {}

    public record Tag(String label, String tone) {}
}
