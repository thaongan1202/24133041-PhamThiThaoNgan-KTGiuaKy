package vn.quylop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.sitemesh.config.ConfigurableSiteMeshFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class QuyLopApplication_24133041 {
    public static void main(String[] args) {
        SpringApplication.run(QuyLopApplication_24133041.class, args);
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    FilterRegistrationBean<ConfigurableSiteMeshFilter> siteMesh() {
        var filter = new FilterRegistrationBean<>(new ConfigurableSiteMeshFilter());
        filter.setName("siteMesh");
        filter.addUrlPatterns("/*");
        filter.setOrder(10);
        return filter;
    }
}
