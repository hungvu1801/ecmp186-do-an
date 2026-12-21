package com.hutech.matching.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class BoostPackController {

    @GetMapping("/boost-packs")
    public String boostPacks(Model model) {
        // Dữ liệu mẫu cho đúng frame Dark Mode.
        // Nối service thật tại đây, ví dụ:
        // model.addAttribute("pack", boostPackService.getFeaturedPack());
        // model.addAttribute("explorePhotos", exploreService.backdropFileNames());
        // model.addAttribute("goldTitle", membershipService.goldOffer().getTitle());
        // model.addAttribute("goldDetail", membershipService.goldOffer().getDetail());
        model.addAttribute("pack", FeaturedBoost.sample());
        model.addAttribute("explorePhotos", List.of(
                "profile-1.png",
                "profile-2.png",
                "profile-3.png",
                "profile-4.png",
                "profile-5.png"));
        model.addAttribute("goldTitle", "Join Atrium Gold");
        model.addAttribute("goldDetail", "1 free Boost every month");
        return "boost-packs-modal";
    }

    public static class FeaturedBoost {
        private final int quantity;
        private final String label;
        private final String price;
        private final String unit;
        private final String savings;

        public FeaturedBoost(int quantity, String label, String price, String unit, String savings) {
            this.quantity = quantity;
            this.label = label;
            this.price = price;
            this.unit = unit;
            this.savings = savings;
        }

        public static FeaturedBoost sample() {
            return new FeaturedBoost(5, "Boosts", "₫116,000", "/boost", "SAVE 30%");
        }

        public int getQuantity() {
            return quantity;
        }

        public String getLabel() {
            return label;
        }

        public String getPrice() {
            return price;
        }

        public String getUnit() {
            return unit;
        }

        public String getSavings() {
            return savings;
        }
    }
}
