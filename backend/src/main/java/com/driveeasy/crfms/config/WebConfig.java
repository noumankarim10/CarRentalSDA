package com.driveeasy.crfms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.*;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.resource.PathResourceResolver;
import java.io.IOException;

/** Serves the production React build from classpath:/static and falls back to index.html for client-side routes. */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/")
            .resourceChain(true).addResolver(new PathResourceResolver() {
                @Override
                protected Resource getResource(String path, Resource location) throws IOException {
                    Resource r = location.createRelative(path);
                    if (r.exists() && r.isReadable()) return r;
                    return path.startsWith("api/") ? null : new ClassPathResource("/static/index.html");
                }
            });
    }
}
