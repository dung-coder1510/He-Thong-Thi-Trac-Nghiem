
package controller;

import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import model.bo.ExamBO;

@WebListener
public final class ExamHousekeeping implements ServletContextListener {
    private ScheduledExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        ExamBO exams = new ExamBO();
        executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "studentquiz-attempts");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(() -> {
            try {
                exams.expireDue();
            } catch (SQLException | RuntimeException error) {
                context.log("Could not close expired exams.", error);
            }
        }, 5, 10, TimeUnit.SECONDS);
        executor.scheduleWithFixedDelay(() -> {
            try {
                exams.purgeExpiredGuests();
            } catch (SQLException | RuntimeException error) {
                context.log("Could not consolidate expired guest results.", error);
            }
        }, 15, 60, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executor != null) executor.shutdownNow();
    }
}
