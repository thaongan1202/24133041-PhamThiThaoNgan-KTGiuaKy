package vn.quylop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import vn.quylop.service.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:tests", "fund.upload-dir=target/test-proofs"})
@Transactional
class FundTest_24133041 {
    @Autowired MemberService_24133041 members;
    @Autowired ProjectService_24133041 tasks;
    @Autowired CategoryService_24133041 categories;
    @Autowired EvidenceService_24133041 evidence;

    @Test void userRoles() {
        assertTrue(members.authenticate("admin","QuyLop03!").isAdmin());
        assertFalse(members.authenticate("ngan","QuyLop03!").isAdmin());
        assertThrows(IllegalArgumentException.class, () -> members.authenticate("ngan","wrong"));
    }

    @Test void registration() {
        var user = members.register("testaccount", "Thảo Ngân", "testaccount@example.test","Test1234","Test1234");
        assertFalse(user.isAdmin());
        assertNotEquals("Test1234",user.getPasswordHash());
        assertThrows(IllegalArgumentException.class, () -> members.register("testaccount","A","a@example.test","Test1234","Test1234"));
    }

    @Test void period() {
        var user = members.authenticate("ngan","QuyLop03!");
        var month = tasks.dashboard(user.getId(),"2026-01-05","2026-01-05");
        assertEquals(1,month.getTasks().size());
        assertEquals(0,month.getBalance());
        assertEquals(1,month.getRejected());
        assertThrows(IllegalArgumentException.class, () -> tasks.dashboard(user.getId(),"2026-05-01","2026-04-30"));
        assertEquals(0,tasks.dashboard(user.getId(),"2030-01-01","").getTasks().size());
    }

    @Test void pagingAndSearch() {
        assertEquals(10,tasks.search("","",1).getNumberOfElements());
        assertEquals(10,tasks.search("","",2).getNumberOfElements());
        assertEquals(4,tasks.search("","",3).getNumberOfElements());
        assertEquals(1,tasks.search("ql-26-001","",1).getTotalElements());
        assertEquals(3,tasks.search("đề cương","",1).getTotalElements());
        assertEquals(10,categories.search("","",1).getNumberOfElements());
        assertEquals(2,categories.search("","",2).getNumberOfElements());
    }

    @Test void reviewAndOwnership() {
        var admin = members.authenticate("admin","QuyLop03!");
        var other = members.authenticate("minhanh","QuyLop03!");
        var item = tasks.search("QL-26-024","",1).getContent().get(0);
        assertThrows(java.util.NoSuchElementException.class, () -> tasks.detail(item.getId(), other));
        assertThrows(IllegalArgumentException.class, () -> tasks.review(item.getId(),"REJECTED","  ",admin));
        tasks.review(item.getId(),"REJECTED","Thiếu chi tiết",admin);
        assertEquals("Thiếu chi tiết",item.getReason());
        assertThrows(IllegalArgumentException.class, () -> tasks.review(item.getId(),"APPROVED","",admin));
    }

    @Test void categoryChecks() {
        var used = tasks.search("","",1).getContent().get(0).getCategory();
        assertThrows(IllegalArgumentException.class, () -> categories.delete(used.getId()));
        var c = categories.search("DM-20","",1).getContent().get(0);
        assertThrows(IllegalArgumentException.class, () -> categories.review(c.getId(),"REJECTED",""));
        categories.review(c.getId(),"APPROVED","");
        assertEquals("APPROVED", c.getStatus());
    }

    @Autowired CampaignService_24133041 campaigns;

    @Test void cumulativeTargetsAndApproval() {
        var board = campaigns.board();
        assertEquals(3,board.size());
        assertEquals(600000,board.get(2).getIncome());
        assertEquals(100,board.get(2).getPercent());
        assertNull(board.get(2).getNext());
        var p = board.get(0);
        assertEquals(200000,p.getIncome());
        assertEquals(50000,p.getMissing());
        var task = tasks.search("QL-26-024","",1).getContent().get(0);
        task.setDirection("THU");
        task.setAmount(50000);
        assertEquals(50000,campaigns.board().get(0).getMissing());
        tasks.review(task.getId(),"APPROVED","",members.authenticate("admin","QuyLop03!"));
        var after = campaigns.board().get(0);
        assertEquals(50, after.getPercent());
        assertEquals(250000, after.getMissing());
        assertEquals(1,after.getContributors());
        tasks.delete(task.getId(),members.authenticate("admin","QuyLop03!"));
        assertEquals(50000,campaigns.board().get(0).getMissing());
    }

    @Test void approvedExpenseAffectsBalanceOnly() {
        var before = campaigns.board().get(0);
        var task = tasks.search("QL-26-024","",1).getContent().get(0);
        tasks.review(task.getId(),"APPROVED","",members.authenticate("admin","QuyLop03!"));
        var after = campaigns.board().get(0);
        assertEquals(before.getBalance()-45000,after.getBalance());
        assertEquals(before.getPercent(),after.getPercent());
    }

    @Test void campaignPermissionsAndDates() {
        var first = java.time.LocalDate.of(2026,9,1);
        var last = java.time.LocalDate.of(2026,12,31);
        var admin = members.authenticate("admin","QuyLop03!");
        var user = members.authenticate("ngan","QuyLop03!");
        assertThrows(IllegalArgumentException.class,()->campaigns.open(user,"X",first,last,10,"a",20,"b"));
        assertThrows(IllegalArgumentException.class,()->campaigns.open(admin,"X",first,last,20,"a",20,"b"));
        assertThrows(IllegalArgumentException.class,()->campaigns.open(admin,"X",last,first,10,"a",20,"b"));
        var c = campaigns.board().get(0).getCampaign();
        assertEquals(c, campaigns.resolve(c.getId(),first));
        assertEquals(c, campaigns.resolve(c.getId(),last));
        assertThrows(IllegalArgumentException.class,()->campaigns.resolve(c.getId(),first.minusDays(1)));
        assertNull(campaigns.resolve(null,first));
        assertEquals(6,tasks.dashboard(user.getId(),"","",c.getId()).getTasks().size());
        assertEquals(0,tasks.dashboard(user.getId(),"","2026-08-31",c.getId()).getTasks().size());
    }

    @Test void invalidPicture() {
        var file = new MockMultipartFile("proof","photo.png","image/png","bad".getBytes());
        assertThrows(IllegalArgumentException.class, () -> evidence.save(file));
    }
}
