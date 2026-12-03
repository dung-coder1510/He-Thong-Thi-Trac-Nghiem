package config;

import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import model.BO.LuotThiBO;

/**
 * Tác vụ nền tự động chốt và chấm điểm các lượt thi đã quá hạn nộp bài.
 */
@WebListener
public final class ExamHousekeepingListener implements ServletContextListener {

    private ScheduledExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        LuotThiBO luotThiBO = new LuotThiBO();
        executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "exam-housekeeping");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(() -> {
            try {
                luotThiBO.tuDongChotHetGio();
            } catch (SQLException | RuntimeException e) {
                context.log("Không thể tự động chốt các lượt thi quá hạn.", e);
            }
        }, 10, 30, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
