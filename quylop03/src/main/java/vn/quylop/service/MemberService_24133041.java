package vn.quylop.service;

import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import vn.quylop.entity.Member_24133041;
import vn.quylop.repository.MemberRepository_24133041;

@Service
public class MemberService_24133041 {
    private final MemberRepository_24133041 accounts;
    private final BCryptPasswordEncoder encoder;

    public MemberService_24133041(MemberRepository_24133041 accounts, BCryptPasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Transactional
    public Member_24133041 register(String username, String fullName, String email, String password, String confirm) {
        String login = username.strip().toLowerCase(Locale.ROOT);
        String mail = email.strip().toLowerCase(Locale.ROOT);
        if (!login.matches("[a-z0-9_.-]{3,40}"))
            throw new IllegalArgumentException("Tên đăng nhập cần 3–40 ký tự không dấu.");
        if (fullName.isBlank() || fullName.length() > 80)
            throw new IllegalArgumentException("Vui lòng nhập họ tên, tối đa 80 ký tự.");
        if (mail.length() > 150 || !mail.matches("[^@\\s]+@[^@\\s]+[.][a-z]{2,}"))
            throw new IllegalArgumentException("Email không hợp lệ.");
        if (password.isBlank() || password.length() < 8 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự, tối đa 72 byte.");
        if (!password.equals(confirm)) throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        if (accounts.findByUsername(login).isPresent() || accounts.existsByEmail(mail))
            throw new IllegalArgumentException("Tên đăng nhập hoặc email đã được sử dụng.");
        var member = new Member_24133041();
        member.setUsername(login);
        member.setFullName(fullName.strip());
        member.setEmail(mail);
        member.setPasswordHash(encoder.encode(password));
        member.setAdmin(false);
        return accounts.save(member);
    }

    public Member_24133041 authenticate(String username, String password) {
        return accounts.findByUsername(username.strip().toLowerCase(Locale.ROOT))
            .filter(m -> password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72)
            .filter(m -> encoder.matches(password, m.getPasswordHash()))
            .orElseThrow(() -> new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng."));
    }

    public java.util.List<Member_24133041> users() { return accounts.findByAdminFalseOrderByFullName(); }
    public Member_24133041 get(long id) { return accounts.findById(id).orElseThrow(); }
}
