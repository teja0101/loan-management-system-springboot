package com.lms.loan_management_system.loan_management_system_config.loan_management_system_config_security;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

//@Component
@ConfigurationProperties(prefix = "spring.application.security.jwt")
@Getter
@Setter
public class JwtProperties {

    private String secretKey;
    private long expiration;
    private long refreshExpiration;
}
