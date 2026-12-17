package vn.quylop.repository;

import java.util.List;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.quylop.entity.Project_24133041;

public interface ProjectRepository_24133041 extends JpaRepository<Project_24133041, Long> {
    boolean existsByCodeAndIdNot(String code, long id);
    boolean existsByCategoryId(long categoryId);

    @Query("""
        select p from Project p where p.owner.id = :member
          and (:campaignId is null or p.campaign.id = :campaignId)
          and (:start is null or p.eventDate >= :start)
          and (:end is null or p.eventDate <= :end)
        order by p.eventDate desc, p.id desc
        """)
    List<Project_24133041> dashboard(long member, LocalDate start, LocalDate end, Long campaignId);

    @Query("""
        select p from Project p
        where (locate(lower(:keyword), lower(p.code)) > 0
           or locate(lower(:keyword), lower(p.name)) > 0)
          and (:status = '' or p.status = :status)
        order by p.id desc
        """)
    Page<Project_24133041> search(String keyword, String status, Pageable pageable);
}
