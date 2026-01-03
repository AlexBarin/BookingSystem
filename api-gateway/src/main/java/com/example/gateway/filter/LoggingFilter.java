package com.example.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter extends AbstractGatewayFilterFactory<Object> {

  private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

  @Override
  public GatewayFilter apply(Object config) {

    return (exchange, chain) -> {
      String path = exchange.getRequest().getURI().getPath();
      String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");

      log.info("Gateway: {} [traceId={}]", path, traceId);

      return chain.filter(exchange)
          .then(Mono.fromRunnable(() -> {
            log.info("Gateway completed: {} [traceId={}]", path, traceId);
          }));
    };
  }
}