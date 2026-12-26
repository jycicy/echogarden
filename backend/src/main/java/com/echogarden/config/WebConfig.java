package com.echogarden.config;

import com.echogarden.security.AdminAuthInterceptor;
import com.echogarden.security.UserAuthInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final UserAuthInterceptor userAuthInterceptor;
    private final String imagePath;
    private final String avatarPath;

    public WebConfig(
            AdminAuthInterceptor adminAuthInterceptor,
            UserAuthInterceptor userAuthInterceptor,
            @Value("${storage.image-path:./static/images/}") String imagePath,
            @Value("${storage.avatar-path:./static/avatars/}") String avatarPath) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.userAuthInterceptor = userAuthInterceptor;
        this.imagePath = imagePath;
        this.avatarPath = avatarPath;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**", "/api/sync/**")
                .excludePathPatterns("/api/admin/login");

        registry.addInterceptor(userAuthInterceptor)
                .addPathPatterns("/api/auth/me", "/api/auth/profile", "/api/auth/password", "/api/auth/avatar")
                .addPathPatterns("/api/guestbook/**", "/api/moments/**", "/api/articles/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path imageDir = Paths.get(imagePath).toAbsolutePath().normalize();
        String imageLocation = imageDir.toUri().toString();
        if (!imageLocation.endsWith("/")) {
            imageLocation += "/";
        }
        registry.addResourceHandler("/api/images/**")
                .addResourceLocations(imageLocation)
                .setCacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic());

        Path avatarDir = Paths.get(avatarPath).toAbsolutePath().normalize();
        String avatarLocation = avatarDir.toUri().toString();
        if (!avatarLocation.endsWith("/")) {
            avatarLocation += "/";
        }
        registry.addResourceHandler("/api/avatars/**")
                .addResourceLocations(avatarLocation)
                .setCacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic());
    }
}
