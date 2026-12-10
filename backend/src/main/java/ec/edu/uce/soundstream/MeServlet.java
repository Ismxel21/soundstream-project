package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** GET /api/auth/me: indica si hay sesion activa (el frontend lo llama al cargar la pagina). */
@WebServlet("/api/auth/me")
public class MeServlet extends HttpServlet {

    static Map<String, Object> userBody(String username) {
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", 1); // TODO: id real desde la BD
        user.put("username", username);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authenticated", true);
        body.put("user", user);
        return body;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = Auth.currentUser(req);
        if (username == null) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("authenticated", false);
            body.put("error", "Session required");
            JsonUtil.write(resp, HttpServletResponse.SC_UNAUTHORIZED, body);
            return;
        }
        JsonUtil.write(resp, HttpServletResponse.SC_OK, userBody(username));
    }
}
