package com.smartcampus.placement.config;

import com.smartcampus.placement.entity.Student;
import com.smartcampus.placement.repository.StudentRepository;
import com.smartcampus.placement.dto.LoginRequest;
import com.smartcampus.placement.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ReviewAccounts {
    private volatile boolean ready;
    @Bean FilterRegistrationBean<OncePerRequestFilter> startupFilter() {
        FilterRegistrationBean<OncePerRequestFilter> bean=new FilterRegistrationBean<>();
        bean.setOrder(Integer.MIN_VALUE+10);
        bean.setFilter(new OncePerRequestFilter() {
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                    throws IOException, ServletException {
                if (!ready) {
                    res.setHeader("Retry-After","5");
                    res.setStatus(503);
                    return;
                }
                chain.doFilter(req,res);
            }
        });
        return bean;
    }
    static String secret(String key) {
        String value=System.getenv(key);
        if(value==null || value.length()<16 || value.length()>64 || !value.matches("[!-~]+")) throw new IllegalStateException("Set "+key+" to 16-64 non-space ASCII characters");
        return value;
    }
    @Bean CommandLineRunner seedAccounts(StudentRepository users, PasswordEncoder encoder, AuthService auth) {
        return args -> {
            for(String role:new String[]{"ADMIN","RECRUITER","STUDENT"}) {
                String email=role.toLowerCase(java.util.Locale.ROOT)+"@campus.test";
                String name=switch(role){case "STUDENT" -> "Demo Student"; case "ADMIN" -> "Placement Officer"; default -> "Campus Recruiter";};
                String password=secret(role+"_PASSWORD");
                Student account=users.findByEmail(email).orElse(null);
                if(account==null) {
                    users.save(new Student(name,email,encoder.encode(password),"9000000000","CSE",8.38,0,2027,"",role));
                    System.out.println("Created demo account for "+role);
                } else if (!role.equals(account.getRole()) || !email.equals(account.getEmail())) {
                    throw new IllegalStateException("Unexpected demo identity for "+role);
                } else if (!encoder.matches(password,account.getPassword())) {
                    // Only the three reserved demo accounts use Render-managed passwords.
                    account.setPassword(encoder.encode(password));
                    users.save(account);
                    System.out.println("Updated demo credentials for "+role);
                }
                var result=auth.login(new LoginRequest(email,password,role));
                if(!role.equals(result.getRole())) throw new IllegalStateException("Unexpected demo role");
                System.out.println("Verified demo login for "+role);
            }
            ready=true;
        };
    }
}

