package com.aditya.adrproj.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

import com.aditya.adrproj.endpoint.ChatEndpoint;

@Configuration
public class WebSocketConfig {

	@Bean
	public ServerEndpointExporter serverEndpointExporter() {
		return new ServerEndpointExporter();
	}
	
	@Bean
	public ChatEndpoint chatEndpoint() {
		return new ChatEndpoint();
	}
}
