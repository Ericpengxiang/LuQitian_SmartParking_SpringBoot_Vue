package com.parking.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class ReservationsAdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if (path.endsWith("/cancel-admin")) {
            String role = (String) request.getAttribute("role");
            if (role == null || !"admin".equals(role)) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"无权限操作\"}");
                return false;
            }
        } else if ("/api/reservations".equals(path) && "GET".equals(request.getMethod())) {
            String role = (String) request.getAttribute("role");
            if (role == null || !"admin".equals(role)) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"无权限查看全部预约\"}");
                return false;
            }
        }
        return true;
    }
}
