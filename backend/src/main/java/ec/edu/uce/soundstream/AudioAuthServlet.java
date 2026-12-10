package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * GET /api/audio/{id}   (id entero)
 * Tomcat solo AUTORIZA: con sesion valida responde 200 sin cuerpo y la cabecera
 * X-Accel-Redirect; Nginx entrega el archivo (HTTP Range / 206) desde su volumen.
 */
@WebServlet("/api/audio/*")
public class AudioAuthServlet extends HttpServlet {

    // TODO: confirmar con Integrante 3 la ruta interna (location "internal;" en Nginx)
    private static final String INTERNAL_PREFIX = "/protected-media/";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(LoginServlet.SESSION_USER) == null) {
            JsonUtil.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "Session required");
            return;
        }

        String path = req.getPathInfo();
        long id;
        try {
            id = Long.parseLong(path == null ? "" : path.substring(1));
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid audio id");
            return;
        }
        if (id < 1) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid audio id");
            return;
        }

        // TODO: consultar PostgreSQL: 404 si la pista no existe, 403 si no hay permiso
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setHeader("X-Accel-Redirect", INTERNAL_PREFIX + id + ".mp3");
    }
}
