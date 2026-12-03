package config;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Thiết lập bảng mã UTF-8 mặc định cho toàn bộ request và response.
 */
@WebListener
public final class EncodingListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        String encoding = StandardCharsets.UTF_8.name();
        context.setRequestCharacterEncoding(encoding);
        context.setResponseCharacterEncoding(encoding);
    }
}
