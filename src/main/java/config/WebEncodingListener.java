package config;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public final class WebEncodingListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        String encoding = StandardCharsets.UTF_8.name();
        context.setRequestCharacterEncoding(encoding);
        context.setResponseCharacterEncoding(encoding);
    }
}
