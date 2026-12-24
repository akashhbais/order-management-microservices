package com.platform.apigateway;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;

@SpringBootApplication 
@EnableWebFluxSecurity
public class ApiGatewayApplication {

    public static void main(String[] args){
        SpringApplication.run(ApiGatewayApplication.class);
    }
}
