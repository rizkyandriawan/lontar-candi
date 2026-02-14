package dev.kakrizky.lontar.config;

import candi.runtime.CandiHandlerMapping;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TenantInterceptor tenantInterceptor;
    private final CandiHandlerMapping candiHandlerMapping;

    public WebConfig(TenantInterceptor tenantInterceptor,
                     CandiHandlerMapping candiHandlerMapping) {
        this.tenantInterceptor = tenantInterceptor;
        this.candiHandlerMapping = candiHandlerMapping;
        // Register with Candi's handler mapping so it applies to Candi pages
        candiHandlerMapping.addCandiInterceptor(tenantInterceptor);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantInterceptor).addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded files from local disk
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
