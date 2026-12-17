package vn.quylop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import vn.quylop.service.*;
import vn.quylop.dto.ProjectForm_24133041;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import java.time.LocalDate;

@Controller
public class ProjectController_24133041 {
    private final ProjectService_24133041 projects;
    private final CategoryService_24133041 categories;
    private final EvidenceService_24133041 evidence;
    private final MemberService_24133041 members;

    private final CampaignService_24133041 campaigns;

    public ProjectController_24133041(ProjectService_24133041 projects, CategoryService_24133041 categories,
                             EvidenceService_24133041 evidence, MemberService_24133041 members, CampaignService_24133041 campaigns) {
        this.campaigns = campaigns;
        this.projects = projects;
        this.categories = categories;
        this.evidence = evidence;
        this.members = members;
    }

    @GetMapping("/dashboard")
    String dashboard(@SessionAttribute long memberId, @RequestParam(defaultValue="") String start,
                     @RequestParam(defaultValue="") String end, @RequestParam(required=false) Long campaignId,
                     Model model) {
        model.addAttribute("campaigns", campaigns.choices());
        try {
            model.addAttribute("summary", projects.dashboard(memberId, start, end, campaignId));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        return "dashboard";
    }

    @GetMapping({"/projects/{id}", "/admin/projects/{id}"})
    String detail(@SessionAttribute long memberId, @PathVariable long id, Model model) {
        model.addAttribute("task", projects.detail(id, members.get(memberId)));
        return "detail";
    }

    @GetMapping(value="/proof/{id}", produces="image/png")
    @ResponseBody
    ResponseEntity<FileSystemResource> proof(@SessionAttribute long memberId, @PathVariable long id) {
        var task = projects.detail(id, members.get(memberId));
        var file = new FileSystemResource(evidence.path(task.getProof()));
        if (!file.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).cacheControl(CacheControl.noStore()).body(file);
    }

    @GetMapping({"/projects/new","/projects/{id}/edit","/admin/projects/new","/admin/projects/{id}/edit"})
    String form(@SessionAttribute long memberId, @PathVariable(required=false) Long id, Model model) {
        var actor = members.get(memberId);
        if (id != null) model.addAttribute("task", projects.detail(id, actor));
        if (actor.isAdmin()) model.addAttribute("members", members.users());
        model.addAttribute("campaigns", campaigns.choices());
        model.addAttribute("categories", categories.approved());
        model.addAttribute("today", LocalDate.now().toString());
        return "project-form";
    }

    @PostMapping({"/projects/new","/projects/{id}/edit","/admin/projects/new","/admin/projects/{id}/edit"})
    String save(@SessionAttribute long memberId, @PathVariable(required=false) Long id,
                @ModelAttribute ProjectForm_24133041 form, @RequestParam(required=false) Long ownerId,
                RedirectAttributes flash, Model model) {
        var actor = members.get(memberId);
        try {
            var owner = actor.isAdmin() && ownerId != null ? members.get(ownerId) : actor;
            var task = projects.save(id, form, actor, owner);
            flash.addFlashAttribute("notice", "Đã lưu nhiệm vụ và chuyển sang chờ duyệt.");
            return "redirect:" + (actor.isAdmin() ? "/admin" : "") + "/projects/" + task.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage() + " Hãy kiểm tra và chọn lại ảnh nếu cần.");
            return form(memberId, id, model);
        }
    }
}
