package com.smartcampus.placement.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class SiteHeadersFilter extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain next)
            throws ServletException,IOException {
        if("/healthz".equals(req.getRequestURI()) && "GET".equals(req.getMethod())){
            res.setContentType("text/plain");res.getWriter().write("ok");return;
        }
        res.setHeader("Cache-Control","no-store");
        res.setHeader("X-Content-Type-Options","nosniff");
        res.setHeader("X-Frame-Options","DENY");
        res.setHeader("Referrer-Policy","no-referrer");
        next.doFilter(req,res);
    }
}
