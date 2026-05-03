package com.etherium.roaster_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOrigin("http://localhost:5173");  // Allows all origins, adjust as necessary
        corsConfiguration.addAllowedOrigin("http://localhost:8081");
        corsConfiguration.addAllowedOrigin("http://roastermgr.s3-website.ap-south-1.amazonaws.com");
        corsConfiguration.addAllowedOrigin("http://roasterfrontend.s3-website.ap-south-1.amazonaws.com");
        corsConfiguration.addAllowedOrigin("http://rostermechanic.com.au.s3-website.ap-south-1.amazonaws.com");
        corsConfiguration.addAllowedOrigin("https://rostermechanic.com.au");
        corsConfiguration.addAllowedOrigin("http:// 192.168.29.80:8081");
        corsConfiguration.addAllowedOrigin("https://d2zaqammmo66kk.cloudfront.net");
        corsConfiguration.addAllowedMethod("GET"); // Explicitly allow GET method
        corsConfiguration.addAllowedMethod("POST"); // Explicitly allow POST method
        corsConfiguration.addAllowedMethod("PUT"); // Explicitly allow PUT method
        corsConfiguration.addAllowedMethod("DELETE"); // Explicitly allow DELETE method
        corsConfiguration.addAllowedMethod("OPTIONS"); // Allow OPTIONS method
        corsConfiguration.addAllowedHeader("*"); // Allow all headers
        corsConfiguration.setAllowCredentials(true); // Allow credentials (cookies, authorization headers, etc.)

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);  // Apply this CORS configuration for all URLs

        return new CorsFilter(source);
    }
}
