package com.hulkhiretech.payments.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class AppConfig {

    @Bean
    public RestClient restBuilder() {
        return RestClient.builder().build();
    }

   @Bean
   @LoadBalanced
   public RestClient.Builder loadBalancedRestClientBuilder() {
       return RestClient.builder();
   }

//    @Bean
//    public RestClient restClient(@Autowired RestClient.Builder builder) {
//        return builder.build();
//    }

}
