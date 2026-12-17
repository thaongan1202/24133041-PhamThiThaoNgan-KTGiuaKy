package vn.quylop.config;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.quylop.entity.*;
import vn.quylop.repository.*;
import vn.quylop.service.*;

@Component
@ConditionalOnProperty(name="fund.seed", havingValue="true")
public class DemoData_24133041 implements CommandLineRunner {
    private final MemberService_24133041 members;
    private final MemberRepository_24133041 accounts;
    private final CategoryService_24133041 categories;
    private final ProjectRepository_24133041 projects;
    private final EvidenceService_24133041 evidence;

    private final CampaignService_24133041 campaigns;
    public DemoData_24133041(MemberService_24133041 members, MemberRepository_24133041 accounts,
                      CategoryService_24133041 categories, ProjectRepository_24133041 projects, EvidenceService_24133041 evidence, CampaignService_24133041 campaigns) {
        this.campaigns = campaigns;
        this.members = members;
        this.accounts = accounts;
        this.categories = categories;
        this.projects = projects;
        this.evidence = evidence;
    }

    @Override
    @Transactional(rollbackFor=Exception.class)
    public void run(String... args) throws IOException {
        if (accounts.count() != 0) return;
        String pass = "QuyLop03!";
        var admin = members.register("admin", "Ban cán sự lớp", "admin@example.test", pass, pass);
        admin.setAdmin(true);
        var ngan = members.register("ngan", "Phạm Thị Thảo Ngân", "ngan@example.test", pass, pass);
        var other = members.register("minhanh", "Minh Anh", "anh@example.test", pass, pass);
        var rounds = java.util.List.of(
            campaigns.open(admin,"Tủ sách chuyền tay", LocalDate.of(2026,1,1), LocalDate.of(2026,4,30),
                250000,"Mua 5 cuốn giáo trình cũ",600000,"Bổ sung kệ và 7 cuốn tham khảo"),
            campaigns.open(admin,"Góc học đêm", LocalDate.of(2026,5,1), LocalDate.of(2026,8,31),
                150000,"Mua hai đèn bàn",450000,"Trang bị thêm bàn gấp"),
            campaigns.open(admin,"Sân chơi cuối kỳ", LocalDate.of(2026,9,1), LocalDate.of(2026,12,31),
                250000,"Mua cầu và lưới tập",500000,"Thuê sân giao lưu liên lớp"));
        String[] labels = {"Học tập","Sinh hoạt lớp","Hoạt động xanh","Thể thao","Văn nghệ","Quỹ định kỳ",
            "Tình nguyện","Truyền thông","Khen thưởng","Tham quan"};
        for (int i=0; i<labels.length; i++)
            categories.save(null, "DM-" + (10+i), labels[i], "Các khoản thu chi cho " + labels[i].toLowerCase(Locale.ROOT) + ".", admin);
        categories.save(null, "DM-20", "Sách trao tay", "Tủ sách dùng chung của lớp.", ngan);
        categories.save(null, "DM-21", "Ngày hội khoa", "Gian hàng khoa công nghệ thông tin.", other);
        var list = categories.approved();
        String[] names = {"In tập đề cương", "Phí sinh hoạt lớp", "Mua cây cho lớp", "Thuê sân cầu lông", "Thuê trang phục",
            "Đóng quỹ tháng", "Đóng góp áo ấm", "In poster giới thiệu", "Mua phần thưởng", "Đặt xe tham quan"};
        for (int i=0; i<24; i++) {
            int index = i%10;
            int month = i/2+1;
            var p = new Project_24133041();
            p.setCampaign(rounds.get(i/8));
            p.setOwner(i%4==1 ? other : ngan);
            p.setCode(String.format(Locale.ROOT,"QL-26-%03d",i+1));
            p.setName(names[index]+" "+(index==5 ? "" : "tháng ")+month);
            p.setCategory(list.stream().filter(c -> c.getName().equals(labels[index])).findFirst().orElseThrow());
            p.setDirection(index==1 || index==5 || index==6 ? "THU" : "CHI");
            p.setAmount(p.getDirection().equals("THU") ? 200000 : 20000L + 5000L * (i%6));
            p.setEventDate(LocalDate.of(2026,month,i%2==0?5:15));
            p.setDescription("Khoản " + p.getDirection().toLowerCase(Locale.ROOT) + " của lớp cho hoạt động "
                + labels[index].toLowerCase(Locale.ROOT) + " tháng " + month + "/2026. Phiếu đính kèm dùng để minh họa.");
            p.setProof(evidence.write(sample(p)));
            p.setStatus(i>=20 ? "PENDING" : (i%7==0 ? "REJECTED" : "APPROVED"));
            if (!p.getStatus().equals("PENDING")) {
                p.setReviewer(admin);
                p.setReviewedAt(p.getEventDate().atTime(17,0));
            }
            if (p.getStatus().equals("REJECTED")) p.setReason("Vui lòng bổ sung bảng kê chi tiết.");
            projects.save(p);
        }
    }

    // Phiếu minh họa dùng trong bộ dữ liệu học tập.
    private BufferedImage sample(Project_24133041 p) {
        var image = new BufferedImage(960,600,BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(230,241,237)); g.fillRect(0,0,960,600);
            g.setColor(Color.WHITE); g.fillRoundRect(50,45,860,510,28,28);
            g.setColor(new Color(12,105,92)); g.setFont(new Font("SansSerif",Font.BOLD,27));
            g.drawString("QUỸ LỚP     /     PHIẾU MINH HỌA",100,120);
            g.drawString(p.getCode(),670,120);
            g.setColor(new Color(24,45,66)); g.setFont(new Font("SansSerif",Font.BOLD,38));
            g.drawString(p.getName(),100,210);
            g.setFont(new Font("SansSerif",Font.PLAIN,27));
            g.drawString(p.getOwner().getFullName()+"    •    "+p.getEventDate(),100,270);
            g.drawLine(100,320,845,320);
            g.setFont(new Font("SansSerif",Font.BOLD,40));
            g.drawString(p.getDirection()+"    "+String.format(Locale.forLanguageTag("vi-VN"),"%,d đ",p.getAmount()),100,410);
            g.setFont(new Font("SansSerif",Font.PLAIN,23));
            g.drawString("Dữ liệu mẫu phục vụ thực hành môn Lập Trình Web",100,497);
        } finally { g.dispose(); }
        return image;
    }
}
