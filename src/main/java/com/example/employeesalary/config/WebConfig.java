package com.example.employeesalary.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

/**
 * Static resource config to serve files from the local 'uploads' folder.
 * Maps /uploads/** to the physical uploads directory.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Resolve absolute path to the 'uploads' directory relative to working dir
        String uploadsDir = Paths.get("uploads").toAbsolutePath().toString();
        if (!uploadsDir.endsWith(File.separator)) {
            uploadsDir = uploadsDir + File.separator;
        }
        // Spring expects the "file:" prefix for filesystem resource locations
        String location = "file:" + uploadsDir;
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}
