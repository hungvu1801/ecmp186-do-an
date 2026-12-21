package com.hutech.matching.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class PremiumController {

    @GetMapping("/premium-benefits")
    public String premiumBenefits(Model model) {
        // Dữ liệu mẫu cho đúng frame Dark Mode - Current Plan (Atrium Gold).
        // Nối Service thật tại đây, ví dụ:
        // String currentPlanCode = subscriptionService.getCurrentPlanCode(currentUserId);
        // model.addAttribute("tiers", premiumService.getAllTiers(currentPlanCode));
        // model.addAttribute("modalTitle", premiumService.getModalTitle());
        // model.addAttribute("modalSubtitle", premiumService.getModalSubtitle());
        model.addAttribute("tiers", List.of(
                new PremiumTier(
                        "plus",
                        "Tier 1",
                        "Atrium Plus",
                        "is-plus",
                        null,
                        false,
                        null,
                        "Select Plan",
                        List.of(
                                new TierBenefit("icon-heart.svg", "Unlimited likes", false),
                                new TierBenefit("icon-passport.svg", "Passport (change location)", false),
                                new TierBenefit("icon-controls.svg", "Profile controls", false)
                        )
                ),
                new PremiumTier(
                        "gold",
                        "Tier 2",
                        "Atrium Gold",
                        "is-gold",
                        "Most Popular",
                        true,
                        "Includes Plus",
                        "Current Plan",
                        List.of(
                                new TierBenefit("icon-eye.svg", "See who liked you", true),
                                new TierBenefit("icon-star.svg", "Daily Top Picks", false),
                                new TierBenefit("icon-bolt.svg", "5 Super Likes per week", false),
                                new TierBenefit("icon-boost.svg", "1 Boost per month", false)
                        )
                ),
                new PremiumTier(
                        "platinum",
                        "Tier 3",
                        "Atrium Platinum",
                        "is-platinum",
                        null,
                        false,
                        "Includes Gold & Plus",
                        "Select Plan",
                        List.of(
                                new TierBenefit("icon-priority.svg", "Priority placement", true),
                                new TierBenefit("icon-message.svg", "Message before matching", false),
                                new TierBenefit("icon-likes-sent.svg", "See likes you\u2019ve sent", false)
                        )
                )
        ));
        return "premium/premium-benefits-modal";
    }

    @GetMapping("/premium-current-plan")
    public String premiumCurrentPlan(Model model) {
        // Dữ liệu mẫu khớp đúng frame Figma Dark Mode (node 2:6097).
        // TODO: Nối Service thật tại đây để lấy danh sách gói và trạng thái gói hiện tại, ví dụ:
        // String currentPlanCode = subscriptionService.getCurrentPlanCode(currentUserId);
        // List<PremiumTier> tiers = premiumService.getPlanOptions(currentPlanCode);
        // model.addAttribute("tiers", tiers);
        model.addAttribute("tiers", List.of(
                new PremiumTier(
                        "plus",
                        "Tier 1",
                        "Atrium Plus",
                        "is-plus",
                        null,
                        false,
                        null,
                        "Select Plan",
                        List.of(
                                new TierBenefit("icon-heart.svg", "Unlimited likes", false),
                                new TierBenefit("icon-passport.svg", "Passport (change location)", false),
                                new TierBenefit("icon-controls.svg", "Profile controls", false)
                        )
                ),
                new PremiumTier(
                        "gold",
                        "Tier 2",
                        "Atrium Gold",
                        "is-gold",
                        "Most Popular",
                        false,
                        "Includes Plus",
                        "Select Plan",
                        List.of(
                                new TierBenefit("icon-eye.svg", "See who liked you", true),
                                new TierBenefit("icon-star.svg", "Daily Top Picks", false),
                                new TierBenefit("icon-bolt.svg", "5 Super Likes per week", false),
                                new TierBenefit("icon-boost.svg", "1 Boost per month", false)
                        )
                ),
                new PremiumTier(
                        "platinum",
                        "Tier 3",
                        "Atrium Platinum",
                        "is-platinum",
                        null,
                        false,
                        "Includes Gold & Plus",
                        "Select Plan",
                        List.of(
                                new TierBenefit("icon-priority.svg", "Priority placement", true),
                                new TierBenefit("icon-message.svg", "Message before matching", false),
                                new TierBenefit("icon-likes-sent.svg", "See likes you\u2019ve sent", false)
                        )
                )
        ));
        return "premium/premium-current-plan";
    }

    public static class PremiumTier {
        private final String code;
        private final String tierLabel;
        private final String name;
        private final String themeClass;
        private final String popularBadge;
        private final boolean current;
        private final String includedNote;
        private final String buttonLabel;
        private final List<TierBenefit> benefits;

        public PremiumTier(String code,
                           String tierLabel,
                           String name,
                           String themeClass,
                           String popularBadge,
                           boolean current,
                           String includedNote,
                           String buttonLabel,
                           List<TierBenefit> benefits) {
            this.code = code;
            this.tierLabel = tierLabel;
            this.name = name;
            this.themeClass = themeClass;
            this.popularBadge = popularBadge;
            this.current = current;
            this.includedNote = includedNote;
            this.buttonLabel = buttonLabel;
            this.benefits = benefits;
        }

        public String getCode() {
            return code;
        }

        public String getTierLabel() {
            return tierLabel;
        }

        public String getName() {
            return name;
        }

        public String getThemeClass() {
            return themeClass;
        }

        public String getPopularBadge() {
            return popularBadge;
        }

        public boolean isCurrent() {
            return current;
        }

        public String getIncludedNote() {
            return includedNote;
        }

        public String getButtonLabel() {
            return buttonLabel;
        }

        public List<TierBenefit> getBenefits() {
            return benefits;
        }
    }

    public static class TierBenefit {
        private final String icon;
        private final String text;
        private final boolean highlighted;

        public TierBenefit(String icon, String text, boolean highlighted) {
            this.icon = icon;
            this.text = text;
            this.highlighted = highlighted;
        }

        public String getIcon() {
            return icon;
        }

        public String getText() {
            return text;
        }

        public boolean isHighlighted() {
            return highlighted;
        }
    }
}
