package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** POST /api/auth/logout: invalida la sesion. 204 si habia sesion, 401 si no. */
@WebServlet("/api/auth/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Auth.require(req, resp) == null) {
            return;
        }
        req.getSession(false).invalidate();
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
