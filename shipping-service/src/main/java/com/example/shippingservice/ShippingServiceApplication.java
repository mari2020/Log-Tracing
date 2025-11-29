package com.example.shippingservice;

import io.micrometer.tracing.Tracer;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ShippingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShippingServiceApplication.class, args);
	}

	@Bean
	public Filter traceIdInResponseFilter(Tracer tracer) {
		return (request, response, chain) -> {
			var currentSpan = tracer.currentSpan();
			if (currentSpan != null) {
				var traceId = currentSpan.context().traceId();
				((HttpServletResponse) response).setHeader("X-Trace-Id", traceId);
			}
			chain.doFilter(request, response);
		};
	}

}
