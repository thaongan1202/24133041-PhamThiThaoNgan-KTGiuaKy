package vn.quylop.service;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.quylop.entity.*;
import vn.quylop.dto.*;
import vn.quylop.repository.ProjectRepository_24133041;

@Service
@Transactional
public class ProjectService_24133041 {
    private final ProjectRepository_24133041 projects;
    private final CategoryService_24133041 categories;
    private final EvidenceService_24133041 evidence;

    private final CampaignService_24133041 campaigns;

    public ProjectService_24133041(ProjectRepository_24133041 projects, CategoryService_24133041 categories,
                          EvidenceService_24133041 evidence, CampaignService_24133041 campaigns) {
        this.campaigns = campaigns;
        this.projects = projects;
        this.categories = categories;
        this.evidence = evidence;
    }

    public Summary_24133041 dashboard(long member, String start, String end) {
        return dashboard(member, start, end, null);
    }

    public Summary_24133041 dashboard(long member, String start, String end, Long campaignId) {
        LocalDate from = start.isBlank() ? null : date(start);
        LocalDate to = end.isBlank() ? null : date(end);
        if (from != null && to != null && from.isAfter(to))
            throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        return new Summary_24133041(projects.dashboard(member, from, to, campaignId));
    }

    private LocalDate date(String value) {
        try { return LocalDate.parse(Objects.toString(value,"")); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Ngày không hợp lệ."); }
    }

    public Page<Project_24133041> search(String q, String status, int number) {
        var page = projects.search(q.strip(), status, PageRequest.of(Math.max(1, Math.min(number, 1000000))-1, 10));
        if (page.isEmpty() && page.getTotalPages() > 0)
            return projects.search(q.strip(), status, PageRequest.of(page.getTotalPages()-1, 10));
        return page;
    }

    public Project_24133041 detail(long id, Member_24133041 actor) {
        return projects.findById(id)
            .filter(p -> actor.isAdmin() || p.getOwner().getId().equals(actor.getId()))
            .orElseThrow(() -> new NoSuchElementException("Không tìm thấy nhiệm vụ."));
    }

    public Project_24133041 save(Long id, ProjectForm_24133041 form, Member_24133041 actor, Member_24133041 owner) {
        var item = id == null ? new Project_24133041() : detail(id, actor);
        if (id != null && !actor.isAdmin() && "APPROVED".equals(item.getStatus()))
            throw new IllegalArgumentException("Nhiệm vụ đã duyệt không thể chỉnh sửa.");
        String code = Objects.toString(form.code(), "").strip().toUpperCase(Locale.ROOT);
        String name = Objects.toString(form.name(), "").strip();
        String description = Objects.toString(form.description(), "").strip();
        if (!code.matches("[A-Z0-9_-]{2,25}") || name.isEmpty() || name.length()>150 || description.length()>800)
            throw new IllegalArgumentException("Kiểm tra mã, tiêu đề và mô tả nhiệm vụ.");
        if (projects.existsByCodeAndIdNot(code, id == null ? 0 : id))
            throw new IllegalArgumentException("Mã nhiệm vụ đã tồn tại. Vui lòng chọn mã khác.");
        if (!"THU".equals(form.direction()) && !"CHI".equals(form.direction()))
            throw new IllegalArgumentException("Hãy chọn loại thu hoặc chi.");
        if (form.amount() == null || form.amount() <= 0 || form.amount() > 999999999999L)
            throw new IllegalArgumentException("Số tiền phải dương và có tối đa 12 chữ số.");
        if (form.categoryId() == null) throw new IllegalArgumentException("Vui lòng chọn danh mục.");
        var category = categories.get(form.categoryId());
        if (!"APPROVED".equals(category.getStatus())) throw new IllegalArgumentException("Danh mục chưa được duyệt.");
        var day = date(form.eventDate());
        item.setCampaign(campaigns.resolve(form.campaignId(), day));
        item.setCategory(category);
        item.setCode(code);
        item.setName(name);
        item.setAmount(form.amount());
        item.setDirection(form.direction());
        item.setEventDate(day);
        item.setDescription(description);
        if (id == null) item.setOwner(actor.isAdmin() ? owner : actor);
        if (id == null || (form.proof() != null && !form.proof().isEmpty())) {
            if (id != null) evidence.removeAfterCommit(item.getProof());
            item.setProof(evidence.save(form.proof()));
        }
        // Bất kỳ thay đổi nào cũng cần được xét lại trước khi tính vào số dư.
        item.setStatus("PENDING");
        item.setReason(null);
        item.setReviewer(null);
        item.setReviewedAt(null);
        return projects.save(item);
    }

    public void review(long id, String decision, String reason, Member_24133041 actor) {
        if (!actor.isAdmin()) throw new IllegalArgumentException("Chỉ quản trị viên được duyệt.");
        var item = detail(id, actor);
        if (!"PENDING".equals(item.getStatus())) throw new IllegalArgumentException("Nhiệm vụ đã được xử lý.");
        item.setReason(CategoryService_24133041.reasonFor(decision, reason));
        item.setStatus(decision);
        item.setReviewer(actor);
        item.setReviewedAt(LocalDateTime.now());
    }

    public void delete(long id, Member_24133041 actor) {
        if (!actor.isAdmin()) throw new IllegalArgumentException("Chỉ quản trị viên được xóa.");
        var item = detail(id, actor);
        projects.delete(item);
        evidence.removeAfterCommit(item.getProof());
    }
}
