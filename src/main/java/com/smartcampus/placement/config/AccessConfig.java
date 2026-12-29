package com.smartcampus.placement.config;

import com.smartcampus.placement.repository.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.*;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.method.HandlerMethod;
import java.util.Map;

@Configuration
public class AccessConfig implements WebMvcConfigurer, HandlerInterceptor {
    private final OfferRepository offers;
    private final NotificationRepository notifications;

    public AccessConfig(OfferRepository offers, NotificationRepository notifications) {
        this.offers=offers;
        this.notifications=notifications;
    }
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }
    @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) return true;
        String path=String.valueOf(req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        if (path.equals("/error") || path.equals("/auth/login") || path.equals("/auth/register")) return true;
        HttpSession session=req.getSession(false);
        if(session==null || session.getAttribute("token")==null ||
           !session.getAttribute("token").equals(req.getHeader("X-Campus-Token"))) return deny(res,401);
        String role=(String)session.getAttribute("role");
        Long uid=(Long)session.getAttribute("uid");
        String action=req.getMethod()+" "+path;
        Map<?,?> vars=(Map<?,?>)req.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String id=String.valueOf(vars.get("id"));
        boolean allowed=path.equals("/auth/logout") || action.equals("GET /jobs");
        if("ADMIN".equals(role)) allowed |= !action.equals("POST /applications") && !action.equals("PUT /offers/{id}/status");
        if("RECRUITER".equals(role)) allowed |= switch(action) {
            case "GET /companies","GET /applications","GET /students","GET /interviews","GET /offers",
                 "PUT /applications/{id}/status","POST /interviews","PUT /interviews/{id}/status","POST /offers" -> true;
            default -> false;
        };
        if("STUDENT".equals(role)) allowed |= switch(action) {
            case "GET /students/{id}","PUT /students/{id}" -> uid.toString().equals(id);
            case "GET /applications/student/{studentId}","GET /interviews/student/{studentId}",
                 "GET /notifications/student/{studentId}","GET /offers/student/{studentId}" -> uid.toString().equals(vars.get("studentId"));
            case "POST /applications" -> true;
            case "GET /applications/check-eligibility" -> uid.toString().equals(req.getParameter("studentId"));
            case "PUT /offers/{id}/status" -> offers.findById(Long.valueOf(id))
                    .map(o->o.getApplication().getStudent().getId().equals(uid)).orElse(false);
            case "PUT /notifications/{id}/read" -> notifications.findById(Long.valueOf(id))
                    .map(n->n.getStudent().getId().equals(uid)).orElse(false);
            default -> false;
        };
        return allowed || deny(res,403);
    }
    private boolean deny(HttpServletResponse response,int status) throws java.io.IOException {
        response.setContentType("application/json");
        response.setStatus(status);
        response.getWriter().write(status==401?"{\"message\":\"Sign in again\"}":"{\"message\":\"Access denied\"}");
        return false;
    }
}
