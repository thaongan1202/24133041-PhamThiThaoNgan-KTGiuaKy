package vn.quylop.service;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import vn.quylop.entity.*;
import vn.quylop.repository.*;

@Service
@Transactional
public class CategoryService_24133041 {
    private final CategoryRepository_24133041 categories;
    private final ProjectRepository_24133041 projects;

    public CategoryService_24133041(CategoryRepository_24133041 categories, ProjectRepository_24133041 projects) {
        this.categories = categories;
        this.projects = projects;
    }

    public List<Category_24133041> approved() { return categories.findByStatusOrderByName("APPROVED"); }
    public List<Category_24133041> proposals(long id) { return categories.findByProposerIdOrderByIdDesc(id); }
    public Category_24133041 get(long id) {
        return categories.findById(id).orElseThrow(() -> new NoSuchElementException("Danh mục không tồn tại."));
    }

    public Page<Category_24133041> search(String q, String status, int number) {
        var page = categories.search(q.strip(), status, PageRequest.of(Math.max(1, Math.min(number, 1000000)) - 1, 10));
        if (page.isEmpty() && page.getTotalPages() > 0)
            return categories.search(q.strip(), status, PageRequest.of(page.getTotalPages()-1, 10));
        return page;
    }

    public void save(Long id, String code, String name, String description, Member_24133041 actor) {
        if (id != null && !actor.isAdmin()) throw new IllegalArgumentException("Bạn không có quyền sửa danh mục.");
        var item = id == null ? new Category_24133041() : get(id);
        code = code.strip().toUpperCase(Locale.ROOT);
        if (!code.matches("[A-Z0-9_-]{2,25}") || name.isBlank() || name.length() > 100 || description.length() > 400)
            throw new IllegalArgumentException("Kiểm tra mã, tên và độ dài mô tả danh mục.");
        if (categories.existsByCodeAndIdNot(code, id == null ? 0 : id))
            throw new IllegalArgumentException("Mã danh mục đã tồn tại.");
        if (id == null) {
            item.setProposer(actor);
            item.setStatus(actor.isAdmin() ? "APPROVED" : "PENDING");
        }
        item.setCode(code);
        item.setName(name.strip());
        item.setDescription(description.strip());
        categories.save(item);
    }

    public void review(long id, String decision, String reason) {
        var item = get(id);
        if (!"PENDING".equals(item.getStatus())) throw new IllegalArgumentException("Danh mục đã được xử lý.");
        item.setReason(reasonFor(decision, reason));
        item.setStatus(decision);
    }

    static String reasonFor(String decision, String reason) {
        if ("APPROVED".equals(decision)) return null;
        if (!"REJECTED".equals(decision) || reason == null || reason.isBlank() || reason.length() > 400)
            throw new IllegalArgumentException("Từ chối cần lý do từ 1 đến 400 ký tự.");
        return reason.strip();
    }

    public void delete(long id) {
        if (projects.existsByCategoryId(id))
            throw new IllegalArgumentException("Danh mục đang có nhiệm vụ. Hãy chuyển các nhiệm vụ trước khi xóa.");
        categories.delete(get(id));
    }
}
