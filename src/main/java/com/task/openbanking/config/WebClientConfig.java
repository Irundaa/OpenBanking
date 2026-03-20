package com.task.openbanking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration class for initializing WebClient instance.
 */
@Configuration
public class WebClientConfig {

  /**
   * Creates a pre-configured WebClient bean with the base URL of the external mock bank.
   *
   * @return a configured {@link WebClient} instance
   */
  @Bean
  public WebClient webClient() {
    return WebClient.builder()
        .baseUrl("http://localhost:8081/mock-bank/api/v1")
        .build();
  }
}
