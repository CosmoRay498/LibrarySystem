package listeners;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@WebListener
public class AppContextListener implements ServletContextListener {

    private ExecutorService executorService;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        // Load persistent student/admin accounts before accepting requests.
        database.DatabaseHelper.initializeAccountStorage();

        // Create a thread pool for background tasks
        executorService = Executors.newFixedThreadPool(5);
        event.getServletContext().setAttribute("executorService", executorService);
        System.out.println("✅ Background thread pool initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}