package com.smartcampus.placement.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class ReviewGate extends OncePerRequestFilter {
    private final byte[] expected=("Basic "+Base64.getEncoder().encodeToString(
        ("review:"+ReviewAccounts.secret("REVIEW_PASSWORD")).getBytes(StandardCharsets.UTF_8)))
        .getBytes(StandardCharsets.UTF_8);
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain next)
            throws ServletException,IOException {
        if("/healthz".equals(req.getRequestURI()) && "GET".equals(req.getMethod())){
            res.setContentType("text/plain");res.getWriter().write("ok");return;
        }
        res.setHeader("Cache-Control","no-store");
        res.setHeader("X-Content-Type-Options","nosniff");
        res.setHeader("X-Frame-Options","DENY");
        res.setHeader("Referrer-Policy","no-referrer");
        String header=req.getHeader("Authorization");
        if(header==null || !MessageDigest.isEqual(expected,header.getBytes(StandardCharsets.UTF_8))){
            res.setHeader("WWW-Authenticate","Basic realm=\"Smart Campus review\"");
            res.setStatus(401);return;
        }
        next.doFilter(req,res);
    }
}
