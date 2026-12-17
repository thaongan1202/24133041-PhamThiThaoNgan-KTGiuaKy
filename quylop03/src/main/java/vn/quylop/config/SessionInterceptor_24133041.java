package vn.quylop.config;

import jakarta.servlet.http.*;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

@Component
public class SessionInterceptor_24133041 implements HandlerInterceptor, WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).excludePathPatterns("/assets/**", "/error", "/favicon.ico");
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        var session = req.getSession();
        String path = req.getRequestURI().substring(req.getContextPath().length());
        res.setHeader("Cache-Control", "no-store");
        if (session.getAttribute("csrf") == null) session.setAttribute("csrf", UUID.randomUUID().toString());
        boolean guest = session.getAttribute("memberId") == null;
        if (guest && !java.util.Set.of("/", "/login", "/register", "/products").contains(path)) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        if (path.startsWith("/admin") && !Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            res.sendError(403);
            return false;
        }
        if ("POST".equals(req.getMethod()) && !session.getAttribute("csrf").equals(req.getParameter("csrf"))) {
            res.sendError(403);
            return false;
        }
        req.setAttribute("route", path);
        return true;
    }
}
