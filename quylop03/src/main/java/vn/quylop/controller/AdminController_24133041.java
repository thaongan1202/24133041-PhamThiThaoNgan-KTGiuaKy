package vn.quylop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import vn.quylop.service.*;
import vn.quylop.entity.Member_24133041;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
@RequestMapping("/admin")
public class AdminController_24133041 {
    private final ProjectService_24133041 projects;
    private final CategoryService_24133041 categories;
    private final MemberService_24133041 members;

    public AdminController_24133041(ProjectService_24133041 projects, CategoryService_24133041 categories, MemberService_24133041 members) {
        this.projects = projects;
        this.categories = categories;
        this.members = members;
    }

    @ModelAttribute("manager")
    Member_24133041 manager(@SessionAttribute long memberId) {
        var actor = members.get(memberId);
        if (!actor.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return actor;
    }

    @GetMapping("/profile")
    String profile() { return "profile"; }

    @GetMapping("/{kind:projects|categories}")
    String list(@PathVariable String kind, @RequestParam(defaultValue="") String q,
                @RequestParam(defaultValue="") String status, @RequestParam(defaultValue="1") int page, Model model) {
        boolean tasks = kind.equals("projects");
        model.addAttribute("tasks", tasks);
        model.addAttribute("kind", kind);
        model.addAttribute("results", tasks ? projects.search(q, status, page) : categories.search(q, status, page));
        return "admin";
    }

    @GetMapping({"/categories/{id}", "/categories/{id}/edit", "/categories/new"})
    String category(@PathVariable(required=false) Long id, Model model) {
        if (id != null) model.addAttribute("item", categories.get(id));
        return "category-form";
    }

    @PostMapping({"/categories/new","/categories/{id}/edit"})
    String saveCategory(@SessionAttribute long memberId, @PathVariable(required=false) Long id,
                        @RequestParam String code, @RequestParam String name,
                        @RequestParam(defaultValue="") String description, RedirectAttributes flash, Model model) {
        try {
            categories.save(id, code, name, description, members.get(memberId));
            flash.addFlashAttribute("notice", "Đã lưu danh mục.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return category(id, model);
        }
    }

    @PostMapping("/{kind:projects|categories}/{id}/review")
    String review(@PathVariable String kind, @PathVariable long id, @RequestParam String decision,
                  @RequestParam(defaultValue="") String reason, @SessionAttribute long memberId, RedirectAttributes flash) {
        try {
            if (kind.equals("projects")) projects.review(id, decision, reason, members.get(memberId));
            else categories.review(id, decision, reason);
            flash.addFlashAttribute("notice", decision.equals("APPROVED") ? "Đã duyệt." : "Đã từ chối và lưu lý do.");
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/admin/" + kind + "/" + id;
    }

    @PostMapping("/{kind:projects|categories}/{id}/delete")
    String delete(@PathVariable String kind, @PathVariable long id, @SessionAttribute long memberId, RedirectAttributes flash) {
        try {
            if (kind.equals("projects")) projects.delete(id, members.get(memberId));
            else categories.delete(id);
            flash.addFlashAttribute("notice", "Đã xóa thành công.");
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/admin/" + kind;
    }
}
