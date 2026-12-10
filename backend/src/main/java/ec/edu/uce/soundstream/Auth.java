package ec.edu.uce.soundstream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Ayuda comun para leer la sesion y exigir autenticacion. */
final class Auth {

    static final String SESSION_USER = "user";

    private Auth() {
    }

    /** Devuelve el usuario de la sesion o null si no hay sesion valida. */
    static String currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(SESSION_USER);
        return user == null ? null : user.toString();
    }

    /** Si no hay sesion responde 401 en JSON y devuelve null. */
    static String require(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String user = currentUser(req);
        if (user == null) {
            JsonUtil.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "Session required");
        }
        return user;
    }
}
