package com.web.config;


import com.cloudinary.Cloudinary;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@SpringBootApplication
public class CloudConfig {

    @Bean
    public Cloudinary cloudinaryConfigs() {
        Cloudinary cloudinary = null;
        Map config = new HashMap();
        config.put("cloud_name", "do7wdtppv");
        config.put("api_key", "417448548937281");
        config.put("api_secret", "s1n2obJU7aTnxF7T_STgA_y_1DE");
        cloudinary = new Cloudinary(config);
        return cloudinary;
    }

}
