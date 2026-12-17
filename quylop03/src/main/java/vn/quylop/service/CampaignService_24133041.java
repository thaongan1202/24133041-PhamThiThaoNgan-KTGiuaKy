package vn.quylop.service;

import java.util.*;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.quylop.entity.*;
import vn.quylop.repository.*;
import vn.quylop.dto.Progress_24133041;

@Service
@Transactional(readOnly=true)
public class CampaignService_24133041 {
    private final CampaignRepository_24133041 campaigns;
    public CampaignService_24133041(CampaignRepository_24133041 campaigns) { this.campaigns = campaigns; }

    public List<Campaign_24133041> choices() {
        return campaigns.findAllByOrderByStartsOnDescIdDesc();
    }

    public Campaign_24133041 resolve(Long id, LocalDate date) {
        if (id == null) return null;
        var selected = campaigns.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Đợt quỹ không tồn tại."));
        if (!selected.includes(date))
            throw new IllegalArgumentException("Ngày thực hiện nằm ngoài thời gian của đợt quỹ.");
        return selected;
    }

    @Transactional
    public Campaign_24133041 open(Member_24133041 actor, String title, LocalDate start, LocalDate end,
                                  long first, String initialPurpose, long goal, String finalPurpose) {
        if (!actor.isAdmin()) throw new IllegalArgumentException("Chỉ quản trị viên được tạo đợt quỹ.");
        if (title.isBlank() || title.length() > 90 || campaigns.existsByTitleIgnoreCase(title.strip()))
            throw new IllegalArgumentException("Tên đợt quỹ cần khác các đợt đã có và dài tối đa 90 ký tự.");
        if (start.isAfter(end)) throw new IllegalArgumentException("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
        if (first <= 0 || goal <= first || goal > 999999999999L)
            throw new IllegalArgumentException("Mốc cuối phải lớn hơn mốc đầu. Cả hai phải dương và tối đa 12 chữ số.");
        if (initialPurpose.isBlank() || finalPurpose.isBlank() || initialPurpose.length()>100 || finalPurpose.length()>100)
            throw new IllegalArgumentException("Mô tả mỗi mốc cần từ 1 đến 100 ký tự.");
        var c = new Campaign_24133041(title.strip(), start, end, actor);
        c.addMilestone(first, initialPurpose.strip());
        c.addMilestone(goal, finalPurpose.strip());
        return campaigns.save(c);
    }

    public List<Progress_24133041> board() {
        // Một truy vấn tổng hợp chung, không chuyển thông tin cá nhân hoặc ảnh sang trang đợt quỹ.
        Map<Long, CampaignTotal_24133041> receipts = new HashMap<>(), expenses = new HashMap<>();
        for (var item : campaigns.approvedTotals()) {
            var bucket = "THU".equals(item.getDirection()) ? receipts : expenses;
            bucket.put(item.getCampaignId(), item);
        }
        return campaigns.withMilestones().stream().map(c -> {
            var thu = receipts.get(c.getId());
            var chi = expenses.get(c.getId());
            return new Progress_24133041(c, thu == null ? 0 : thu.getTotal(),
                chi == null ? 0 : chi.getTotal(), thu == null ? 0 : thu.getParticipants());
        }).toList();
    }
}
