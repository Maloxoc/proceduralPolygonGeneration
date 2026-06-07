package com.hawhamburg.wcw569.proceduralpolygongeneration.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * configures the Web access of the Server
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * allows all CORS origins
     * @param registry ?
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")  // allows all origins
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(false); // must be false when using '*'
    }
}
