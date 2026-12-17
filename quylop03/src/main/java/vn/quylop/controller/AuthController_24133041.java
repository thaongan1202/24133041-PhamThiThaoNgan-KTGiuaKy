package vn.quylop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import vn.quylop.service.*;

@Controller
public class AuthController_24133041 {
    private final MemberService_24133041 members;
    public AuthController_24133041(MemberService_24133041 members) { this.members = members; }

    @GetMapping("/")
    String index(HttpSession session) {
        if (session.getAttribute("memberId") == null) return "landing";
        return Boolean.TRUE.equals(session.getAttribute("isAdmin")) ? "redirect:/admin/projects" : "redirect:/dashboard";
    }

    @GetMapping({"/login", "/register"})
    String form() { return "auth"; }

    @PostMapping("/register")
    String register(@RequestParam String username, @RequestParam String fullName, @RequestParam String email,
                    @RequestParam String password, @RequestParam String confirm, Model model, RedirectAttributes flash) {
        try {
            members.register(username, fullName, email, password, confirm);
            flash.addFlashAttribute("notice", "Đăng ký thành công. Bạn có thể đăng nhập ngay.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth";
        }
    }

    @PostMapping("/login")
    String login(@RequestParam String username, @RequestParam String password,
                 jakarta.servlet.http.HttpServletRequest request, RedirectAttributes flash) {
        var session = request.getSession();
        session.removeAttribute("memberId");
        session.removeAttribute("isAdmin");
        session.removeAttribute("displayName");
        try {
            var member = members.authenticate(username, password);
            request.changeSessionId();
            session.setAttribute("memberId", member.getId());
            session.setAttribute("isAdmin", member.isAdmin());
            session.setAttribute("displayName", member.getFullName());
            return member.isAdmin() ? "redirect:/admin/projects" : "redirect:/dashboard";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/profile")
    String profile(@SessionAttribute long memberId, @SessionAttribute boolean isAdmin) {
        return isAdmin ? "redirect:/admin/profile" : "profile";
    }

    @PostMapping("/logout")
    String logout(HttpSession session, RedirectAttributes flash) {
        session.invalidate();
        flash.addFlashAttribute("notice", "Bạn đã đăng xuất.");
        return "redirect:/login";
    }
}
