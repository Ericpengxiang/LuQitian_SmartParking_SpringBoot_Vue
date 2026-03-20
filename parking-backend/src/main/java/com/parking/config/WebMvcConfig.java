package com.parking.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Autowired
    private SpacesAdminInterceptor spacesAdminInterceptor;

    @Autowired
    private ReservationsAdminInterceptor reservationsAdminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register"
                );

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/api/users",
                        "/api/users/**",
                        "/api/statistics",
                        "/api/statistics/**",
                        "/api/orders",
                        "/api/orders/**"
                )
                .excludePathPatterns(
                        "/api/orders/my"
                );

        registry.addInterceptor(reservationsAdminInterceptor)
                .addPathPatterns("/api/reservations", "/api/reservations/**");

        registry.addInterceptor(spacesAdminInterceptor)
                .addPathPatterns("/api/spaces", "/api/spaces/*");
    }
}
