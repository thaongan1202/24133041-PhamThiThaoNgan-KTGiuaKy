package vn.quylop.repository;

import java.util.List;
import vn.quylop.entity.Campaign_24133041;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface CampaignRepository_24133041 extends JpaRepository<Campaign_24133041, Long> {
    List<Campaign_24133041> findAllByOrderByStartsOnDescIdDesc();
    boolean existsByTitleIgnoreCase(String title);

    @Query("select distinct c from Campaign c left join fetch c.milestones order by c.startsOn desc, c.id desc")
    List<Campaign_24133041> withMilestones();

    @Query("""
        select p.campaign.id as campaignId, p.direction as direction,
               sum(p.amount) as total, count(distinct p.owner.id) as participants
        from Project p
        where p.campaign is not null and p.status = 'APPROVED'
        group by p.campaign.id, p.direction
        """)
    List<CampaignTotal_24133041> approvedTotals();
}
