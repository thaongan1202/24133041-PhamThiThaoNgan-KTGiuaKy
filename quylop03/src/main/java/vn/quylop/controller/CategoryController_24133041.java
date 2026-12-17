package vn.quylop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import vn.quylop.service.*;

@Controller
public class CategoryController_24133041 {
    private final CategoryService_24133041 categories;
    private final MemberService_24133041 members;

    public CategoryController_24133041(CategoryService_24133041 categories, MemberService_24133041 members) {
        this.categories = categories;
        this.members = members;
    }

    @GetMapping("/products")
    String products(HttpSession session, Model model) {
        model.addAttribute("categories", categories.approved());
        if (session.getAttribute("memberId") instanceof Long id)
            model.addAttribute("proposals", categories.proposals(id));
        return "products";
    }

    @PostMapping("/categories/propose")
    String propose(@SessionAttribute long memberId, @RequestParam String code, @RequestParam String name,
                   @RequestParam(defaultValue="") String description, RedirectAttributes flash) {
        try {
            categories.save(null, code, name, description, members.get(memberId));
            flash.addFlashAttribute("notice", "Đã gửi đề xuất danh mục.");
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/products";
    }
}
