package com.svi.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.springframework.web.context.WebApplicationContext;

public class PayaraStompEndpointListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        Object applicationContext = event.getServletContext().getAttribute(
                WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
        if (!(applicationContext instanceof WebApplicationContext webApplicationContext)) {
            throw new IllegalStateException("Spring web application context is unavailable.");
        }

        webApplicationContext.getBean(PayaraStompEndpointRegistrar.class)
                .registerEndpoint(event.getServletContext());
    }
}
