package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** POST /api/logout: invalida la sesion. 204 si habia sesion, 401 si no. */
@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(LoginServlet.SESSION_USER) == null) {
            JsonUtil.error(resp, HttpServletResponse.SC_UNAUTHORIZED, "Session required");
            return;
        }
        session.invalidate();
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
