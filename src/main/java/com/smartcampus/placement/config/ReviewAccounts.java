package com.smartcampus.placement.config;

import com.smartcampus.placement.entity.Student;
import com.smartcampus.placement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ReviewAccounts {
    static String secret(String key) {
        String value=System.getenv(key);
        if(value==null || value.length()<16 || value.length()>64 || !value.matches("[!-~]+")) throw new IllegalStateException("Set "+key+" to 16-64 non-space ASCII characters");
        return value;
    }
    @Bean CommandLineRunner seedAccounts(StudentRepository users, PasswordEncoder encoder) {
        return args -> {
            if(users.count()!=0) return;
            for(String role:new String[]{"ADMIN","RECRUITER","STUDENT"}) {
                String email=role.toLowerCase(java.util.Locale.ROOT)+"@campus.test";
                String name=switch(role){case "STUDENT" -> "Demo Student"; case "ADMIN" -> "Placement Officer"; default -> "Campus Recruiter";};
                users.save(new Student(name,email,encoder.encode(secret(role+"_PASSWORD")),"9000000000","CSE",8.38,0,2027,"",role));
            }
        };
    }
}
