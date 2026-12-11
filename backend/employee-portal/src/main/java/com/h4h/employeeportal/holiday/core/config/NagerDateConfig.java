package com.h4h.employeeportal.holiday.core.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class NagerDateConfig {

    private final NagerDateProperties nagerDateProperties;

    @Bean
    public RestClient nagerDateRestClient(RestClient.Builder builder) {
        var client=java.net.http.HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).followRedirects(java.net.http.HttpClient.Redirect.NORMAL).build();
        var factory=new org.springframework.http.client.JdkClientHttpRequestFactory(client);factory.setReadTimeout(java.time.Duration.ofSeconds(15));
        return builder.requestFactory(factory)
                .baseUrl(nagerDateProperties.getBaseUrl())
                .build();
    }
}