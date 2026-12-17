package vn.quylop.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.quylop.entity.Category_24133041;

public interface CategoryRepository_24133041 extends JpaRepository<Category_24133041, Long> {
    boolean existsByCodeAndIdNot(String code, long id);
    List<Category_24133041> findByStatusOrderByName(String status);
    List<Category_24133041> findByProposerIdOrderByIdDesc(long member);

    @Query("""
        select c from Category c
        where (locate(lower(:keyword), lower(c.code)) > 0
           or locate(lower(:keyword), lower(c.name)) > 0)
          and (:status = '' or c.status = :status)
        order by c.id desc
        """)
    Page<Category_24133041> search(String keyword, String status, Pageable pageable);
}
