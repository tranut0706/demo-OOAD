package com.ooad.appointmentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ========================================
 * HỆ THỐNG QUẢN LÝ LỊCH HẸN (OOAD Project)
 * ========================================
 * 
 * Lớp chính của ứng dụng Spring Boot
 * 
 * Chức năng:
 * 1. Khởi động ứng dụng
 * 2. Cấu hình CORS (cho phép frontend React kết nối)
 * 3. Setup database connections
 * 
 * @author OOAD Team
 * @version 1.0.0
 */
@SpringBootApplication
public class AppointmentManagementApplication {

    /**
     * Hàm chính (main) - Điểm bắt đầu của ứng dụng
     * Cách chạy: mvn spring-boot:run
     * Backend sẽ chạy ở: http://localhost:8080
     */
    public static void main(String[] args) {
        SpringApplication.run(AppointmentManagementApplication.class, args);
    }

    /**
     * Cấu hình CORS (Cross-Origin Resource Sharing)
     * 
     * Cho phép React frontend (http://localhost:3000) 
     * gọi API từ Spring Boot backend (http://localhost:8080)
     * 
     * Nếu không có CORS, sẽ có lỗi: "Cross-Origin Request Blocked"
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // Cho phép tất cả API endpoints (/api/**)
                registry.addMapping("/api/**")
                    // Cho phép React frontend (port 3000) gọi API
                    .allowedOrigins("http://localhost:3000")
                    // Cho phép các HTTP methods
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    // Cho phép tất cả headers (Content-Type, Authorization, etc.)
                    .allowedHeaders("*")
                    // Cho phép gửi cookies
                    .allowCredentials(true)
                    // Cache CORS configuration trong 1 giờ
                    .maxAge(3600);
            }
        };
    }
}
