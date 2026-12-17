package vn.quylop.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.quylop.service.*;

@Controller
public class CampaignController_24133041 {
    private final CampaignService_24133041 campaigns;
    private final MemberService_24133041 members;
    public CampaignController_24133041(CampaignService_24133041 campaigns, MemberService_24133041 members) {
        this.campaigns = campaigns;
        this.members = members;
    }

    @GetMapping({"/campaigns", "/admin/campaigns"})
    String index(Model model) {
        model.addAttribute("progress", campaigns.board());
        return "campaigns";
    }

    @PostMapping("/admin/campaigns")
    String open(@SessionAttribute long memberId, @RequestParam String title,
                @RequestParam String start, @RequestParam String end,
                @RequestParam String first, @RequestParam String initialPurpose,
                @RequestParam String goal, @RequestParam String finalPurpose,
                RedirectAttributes flash, Model model) {
        try {
            campaigns.open(members.get(memberId), title, LocalDate.parse(start), LocalDate.parse(end),
                Long.parseLong(first), initialPurpose, Long.parseLong(goal), finalPurpose);
            flash.addFlashAttribute("notice","Đã mở đợt quỹ mới.");
            return "redirect:/admin/campaigns";
        } catch (NumberFormatException | DateTimeParseException ex) {
            model.addAttribute("error","Kiểm tra ngày và nhập số tiền nguyên theo đồng.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        return index(model);
    }
}
