package ec.edu.uce.soundstream;

import com.google.gson.JsonSyntaxException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * POST /api/login  con cuerpo JSON {"username": "...", "password": "..."}
 * STUB: solo acepta demo/demo.
 * TODO: reemplazar por consulta a PostgreSQL (DAO) y comparacion de hash de contrasena.
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    static final String SESSION_USER = "user";

    static class LoginRequest {
        String username;
        String password;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        LoginRequest in;
        try {
            in = JsonUtil.GSON.fromJson(req.getReader(), LoginRequest.class);
        } catch (JsonSyntaxException e) {
            in = null;
        }
        if (in == null || in.username == null || in.username.isBlank()
                || in.password == null || in.password.isEmpty()) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid request");
            return;
        }

        // TODO: validar contra la BD
        boolean valid = "demo".equals(in.username) && "demo".equals(in.password);
        if (!valid) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("authenticated", false);
            body.put("error", "Invalid credentials");
            JsonUtil.write(resp, HttpServletResponse.SC_UNAUTHORIZED, body);
            return;
        }

        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_USER, in.username);

        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", 1);
        user.put("username", in.username);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authenticated", true);
        body.put("user", user);
        JsonUtil.write(resp, HttpServletResponse.SC_OK, body);
    }
}
