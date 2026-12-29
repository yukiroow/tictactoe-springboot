package com.svi.tictactoespring.config;

import com.svi.tictactoespring.constant.ErrorMessage;
import jakarta.servlet.ServletContext;
import jakarta.websocket.CloseReason;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.Endpoint;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerContainer;
import jakarta.websocket.server.ServerEndpointConfig;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.SubProtocolCapable;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.adapter.standard.StandardWebSocketHandlerAdapter;
import org.springframework.web.socket.adapter.standard.StandardWebSocketSession;

import java.util.HashMap;
import java.util.List;

@Component
public class PayaraStompEndpointRegistrar implements SmartInitializingSingleton {
    private static final String HANDSHAKE_HEADERS = PayaraStompEndpointRegistrar.class.getName() + ".headers";

    private final ServletContext servletContext;
    private final CorsConfig corsConfig;
    private final WebSocketHandler stompHandler;

    public PayaraStompEndpointRegistrar(ServletContext servletContext, CorsConfig corsConfig,
                                       @Qualifier("subProtocolWebSocketHandler") WebSocketHandler stompHandler) {
        this.servletContext = servletContext;
        this.corsConfig = corsConfig;
        this.stompHandler = stompHandler;
    }

    @Override
    public void afterSingletonsInstantiated() {
        Object container = servletContext.getAttribute(ServerContainer.class.getName());
        if (!(container instanceof ServerContainer serverContainer)
                || !container.getClass().getName().startsWith("org.glassfish.tyrus.")) {
            return;
        }

        ServerEndpointConfig endpointConfig = ServerEndpointConfig.Builder
                .create(StompEndpoint.class, "/ws/v1")
                .subprotocols(((SubProtocolCapable) stompHandler).getSubProtocols())
                .configurator(new ServerEndpointConfig.Configurator() {
                    @Override
                    public boolean checkOrigin(String originHeaderValue) {
                        return originHeaderValue == null || corsConfig.getAllowedOrigins().contains(originHeaderValue);
                    }

                    @Override
                    public <T> T getEndpointInstance(Class<T> endpointClass) {
                        return endpointClass.cast(new StompEndpoint(stompHandler));
                    }

                    @Override
                    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request,
                                                HandshakeResponse response) {
                        HttpHeaders headers = new HttpHeaders();
                        request.getHeaders().forEach((name, values) -> headers.put(name, List.copyOf(values)));
                        config.getUserProperties().put(HANDSHAKE_HEADERS, headers);
                    }
                })
                .build();

        try {
            serverContainer.addEndpoint(endpointConfig);
        } catch (DeploymentException exception) {
            throw new IllegalStateException(ErrorMessage.PAYARA_STOMP_REGISTRATION_FAILED.getMessage(), exception);
        }
    }

    public static class StompEndpoint extends Endpoint {
        private final WebSocketHandler stompHandler;
        private StandardWebSocketHandlerAdapter adapter;

        public StompEndpoint(WebSocketHandler stompHandler) {
            this.stompHandler = stompHandler;
        }

        @Override
        public void onOpen(Session session, EndpointConfig config) {
            Object handshakeHeaders = config.getUserProperties().get(HANDSHAKE_HEADERS);
            HttpHeaders headers = handshakeHeaders instanceof HttpHeaders requestHeaders
                    ? requestHeaders : new HttpHeaders();
            StandardWebSocketSession webSocketSession = new StandardWebSocketSession(
                    headers, new HashMap<>(), null, null, session.getUserPrincipal());
            adapter = new StandardWebSocketHandlerAdapter(stompHandler, webSocketSession);
            adapter.onOpen(session, config);
        }

        @Override
        public void onClose(Session session, CloseReason reason) {
            if (adapter != null) {
                adapter.onClose(session, reason);
            }
        }

        @Override
        public void onError(Session session, Throwable error) {
            if (adapter != null) {
                adapter.onError(session, error);
            }
        }
    }
}
