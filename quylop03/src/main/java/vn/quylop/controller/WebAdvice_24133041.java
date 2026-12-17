package vn.quylop.controller;

import java.util.NoSuchElementException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.dao.*;
import vn.quylop.service.MemberService_24133041;

@ControllerAdvice
public class WebAdvice_24133041 {
    private final MemberService_24133041 members;
    public WebAdvice_24133041(MemberService_24133041 members) { this.members = members; }

    @ModelAttribute
    void account(HttpSession session, Model model) {
        if (session.getAttribute("memberId") instanceof Long id) model.addAttribute("account", members.get(id));
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String missing(Model model) {
        model.addAttribute("error", "Không tìm thấy dữ liệu hoặc bạn không có quyền xem.");
        return "problem";
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    String conflict(Model model) {
        model.addAttribute("error", "Bản ghi đã thay đổi, bị trùng hoặc đang được sử dụng. Hãy tải lại danh sách.");
        return "problem";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    String tooLarge(Model model) {
        model.addAttribute("error", "Dung lượng ảnh vượt quá 5 MB.");
        return "problem";
    }
}
