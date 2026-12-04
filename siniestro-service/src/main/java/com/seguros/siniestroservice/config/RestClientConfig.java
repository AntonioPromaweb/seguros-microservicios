package com.seguros.siniestroservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    /** Builder con balanceo de carga: resuelve el nombre del servicio consultando a Eureka. */
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    /** Cliente HTTP hacia poliza-service (nombre con el que se registra en Eureka). */
    @Bean
    public RestClient polizaRestClient(@LoadBalanced RestClient.Builder builder) {
        return builder.clone().baseUrl("http://poliza-service").build();
    }
}
