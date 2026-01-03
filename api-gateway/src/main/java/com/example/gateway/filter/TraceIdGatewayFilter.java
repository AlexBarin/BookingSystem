package com.example.gateway.filter;

import com.example.common.tracing.TraceIdUtil;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TraceIdGatewayFilter extends AbstractGatewayFilterFactory<Object> {

  public static final String TRACE_ID_HEADER = "X-Trace-Id";

  @Override
  public GatewayFilter apply(Object config) {
    return (exchange, chain) -> {

      String headerTraceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);

      final String traceId = (StringUtils.hasText(headerTraceId))
          ? headerTraceId
          : TraceIdUtil.generateTraceId();

      ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
          .header(TRACE_ID_HEADER, traceId)
          .build();

      return chain.filter(exchange.mutate().request(mutatedRequest).build())
          .doFinally(signalType ->
              exchange.getResponse().getHeaders().set(TRACE_ID_HEADER, traceId)
          );
    };
  }
}
