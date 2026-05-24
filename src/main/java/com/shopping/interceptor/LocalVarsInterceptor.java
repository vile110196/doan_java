package com.shopping.interceptor;

import com.shopping.constants.UserRole;
import com.shopping.model.User;
import com.shopping.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

@Component
public class LocalVarsInterceptor implements HandlerInterceptor {

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        
        // Skip static resources
        if (uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/upload/") || uri.startsWith("/admin/assets/") || uri.startsWith("/admin/bower_components/")) {
            return true;
        }

        HttpSession session = request.getSession(true);
        boolean isAdminRoute = uri.startsWith("/admin");
        
        User currentUser = null;
        
        if (isAdminRoute) {
            Long adminUserId = (Long) session.getAttribute("adminUserId");
            if (adminUserId != null) {
                Optional<User> u = userRepository.findById(adminUserId);
                if (u.isPresent()) {
                    currentUser = u.get();
                }
            }
        } else {
            Long customerUserId = (Long) session.getAttribute("customerUserId");
            if (customerUserId != null) {
                Optional<User> u = userRepository.findById(customerUserId);
                if (u.isPresent()) {
                    currentUser = u.get();
                }
            }
        }

        request.setAttribute("currentUser", currentUser);

        // Security check
        if (isAdminRoute) {
            // Allow admin login page without auth
            if (uri.equals("/admin/dang-nhap.html") || uri.equals("/admin/login")) {
                return true;
            }
            
            if (currentUser == null) {
                String returnUrl = URLEncoder.encode(uri, StandardCharsets.UTF_8);
                response.sendRedirect("/dang-nhap.html?returnUrl=" + returnUrl);
                return false;
            }

            // Check roles
            boolean hasAdmin = currentUser.getRoles().contains(UserRole.ADMIN.getValue());
            boolean hasStocker = currentUser.getRoles().contains(UserRole.STOCKER.getValue());
            
            if (!hasAdmin && !hasStocker) {
                response.sendRedirect("/dang-nhap.html");
                return false;
            }

            // Stocker constraint: no access to user, order or base admin dashboard
            if (hasStocker && !hasAdmin) {
                String lowerUri = uri.toLowerCase();
                if (lowerUri.startsWith("/admin/user") || lowerUri.startsWith("/admin/order") || lowerUri.equals("/admin") || lowerUri.equals("/admin/")) {
                    response.sendRedirect("/admin/product/danh-sach.html");
                    return false;
                }
            }
        } else {
            // Customer protected routes
            if (uri.startsWith("/profile.html") || uri.startsWith("/dat-hang.html")) {
                if (currentUser == null) {
                    String returnUrl = URLEncoder.encode(uri, StandardCharsets.UTF_8);
                    response.sendRedirect("/dang-nhap.html?returnUrl=" + returnUrl);
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        String uri = request.getRequestURI();
        if (uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/upload/") || uri.startsWith("/admin/assets/") || uri.startsWith("/admin/bower_components/")) {
            return;
        }

        if (modelAndView != null) {
            User currentUser = (User) request.getAttribute("currentUser");
            modelAndView.addObject("currentUser", currentUser);
            modelAndView.addObject("user", currentUser); // supports both names used in templates

            HttpSession session = request.getSession();
            
            // Pop flash attributes from session to views
            String responseMsg = (String) session.getAttribute("response_message");
            if (responseMsg != null) {
                modelAndView.addObject("response_message", responseMsg);
                session.removeAttribute("response_message");
            }
            
            String errorMsg = (String) session.getAttribute("error_msg");
            if (errorMsg != null) {
                modelAndView.addObject("error_msg", errorMsg);
                session.removeAttribute("error_msg");
            }
            
            String error = (String) session.getAttribute("error");
            if (error != null) {
                modelAndView.addObject("error", error);
                session.removeAttribute("error");
            }

            // Add Moment-like formatting helper
            modelAndView.addObject("moment", new MomentHelper());
        }
    }

    public static class MomentHelper {
        public String format(Object date, String pattern) {
            if (date == null) return "";
            try {
                // Map javascript date patterns to JavaSimpleDateFormat patterns
                String javaPattern = pattern
                        .replace("YYYY", "yyyy")
                        .replace("YY", "yy")
                        .replace("DD", "dd")
                        .replace("hh", "HH") // use 24h
                        .replace("A", "a");
                SimpleDateFormat sdf = new SimpleDateFormat(javaPattern);
                return sdf.format((Date) date);
            } catch (Exception e) {
                return date.toString();
            }
        }
    }
}
