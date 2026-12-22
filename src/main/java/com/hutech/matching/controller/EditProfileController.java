package com.hutech.matching.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class EditProfileController {

    @GetMapping("/edit-profile")
    public String editProfile(Model model) {
        // TODO: nối Service thật tại đây, ví dụ:
        // model.addAttribute("profile", editProfileService.getProfileForCurrentUser());
        // model.addAttribute("days", editProfileService.birthdayDays());
        // model.addAttribute("months", editProfileService.birthdayMonths());
        // model.addAttribute("years", editProfileService.birthdayYears());
        // Dữ liệu bên dưới chỉ là mẫu để khớp màn Edit Profile (With Premium Plan).
        model.addAttribute("profile", sampleProfile());
        model.addAttribute("days", days());
        model.addAttribute("months", months());
        model.addAttribute("years", years());
        model.addAttribute("emptyPhotoSlots", List.of(1, 2, 3, 4, 5));
        return "edit-profile";
    }

    private static ProfileView sampleProfile() {
        return new ProfileView(
                "Alex",
                "alex.premium@atrium.com",
                15,
                "June",
                1998,
                "Woman",
                "Men",
                "A partner",
                "/img/edit-profile/photo.png",
                "/img/edit-profile/avatar.png",
                "6 slots",
                List.of("Man", "Woman", "Other"),
                List.of("Men", "Women", "Everyone"),
                List.of(
                        new GoalView("A partner", "💘"),
                        new GoalView("Long-term", "💍"),
                        new GoalView("Open to anything", "🌀"),
                        new GoalView("FWB", "🔥"),
                        new GoalView("New friends", "👋"),
                        new GoalView("Not sure yet", "🤔")
                ),
                List.of(
                        new InterestView("Clubbing", "/img/edit-profile/interest-clubbing.svg", true),
                        new InterestView("Crossfit", "/img/edit-profile/interest-crossfit.svg", true),
                        new InterestView("Traveling", "/img/edit-profile/interest-travel.svg", true),
                        new InterestView("Street food", "/img/edit-profile/interest-food.svg", false)
                ),
                List.of(
                        new PlanView("plus", "Atrium Plus", "Unlimited likes", "₫99,000", "/img/edit-profile/plan-plus.svg"),
                        new PlanView("gold", "Atrium Gold", "See who liked you", "₫199,000", "/img/edit-profile/plan-gold.svg"),
                        new PlanView("platinum", "Atrium Platinum", "Priority placement", "₫299,000", "/img/edit-profile/plan-platinum.svg")
                )
        );
    }

    private static List<Integer> days() {
        return java.util.stream.IntStream.rangeClosed(1, 31).boxed().toList();
    }

    private static List<String> months() {
        return List.of(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        );
    }

    private static List<Integer> years() {
        return java.util.stream.IntStream.rangeClosed(1970, 2006).boxed()
                .sorted(java.util.Comparator.reverseOrder())
                .toList();
    }

    public record ProfileView(
            String name,
            String email,
            int birthDay,
            String birthMonth,
            int birthYear,
            String gender,
            String interestedIn,
            String lookingFor,
            String photoUrl,
            String avatarUrl,
            String photoSlotLabel,
            List<String> genders,
            List<String> interestedOptions,
            List<GoalView> goals,
            List<InterestView> interests,
            List<PlanView> plans
    ) {
    }

    public record GoalView(String label, String emoji) {
    }

    public record InterestView(String label, String icon, boolean removable) {
    }

    public record PlanView(String variant, String name, String description, String price, String icon) {
    }
}
