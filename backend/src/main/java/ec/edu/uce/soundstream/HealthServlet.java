package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/health
 * 200 si el servicio y la BD responden; 503 si PostgreSQL no responde.
 * Mientras no exista DB_URL (BD aun sin configurar) responde 200 con "NOT_CONFIGURED".
 */
@WebServlet("/api/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String url = System.getenv("DB_URL");
        String database;
        if (url == null || url.isBlank()) {
            database = "NOT_CONFIGURED";
        } else {
            database = checkDatabase(url, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))
                    ? "UP" : "DOWN";
        }

        boolean down = "DOWN".equals(database);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", down ? "DOWN" : "UP");
        body.put("service", "soundstream-api");
        body.put("database", database);
        if (down) {
            body.put("error", "Database connection unavailable");
        }
        JsonUtil.write(resp, down ? HttpServletResponse.SC_SERVICE_UNAVAILABLE : HttpServletResponse.SC_OK, body);
    }

    private boolean checkDatabase(String url, String user, String password) {
        try {
            Class.forName("org.postgresql.Driver");
            DriverManager.setLoginTimeout(2);
            try (Connection c = DriverManager.getConnection(url, user, password)) {
                return c.isValid(2);
            }
        } catch (SQLException | ClassNotFoundException e) {
            return false;
        }
    }
}
