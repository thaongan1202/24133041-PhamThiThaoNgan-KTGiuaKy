package vn.quylop.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.quylop.entity.Member_24133041;

public interface MemberRepository_24133041 extends JpaRepository<Member_24133041, Long> {
    Optional<Member_24133041> findByUsername(String username);
    boolean existsByEmail(String email);
    java.util.List<Member_24133041> findByAdminFalseOrderByFullName();
}
