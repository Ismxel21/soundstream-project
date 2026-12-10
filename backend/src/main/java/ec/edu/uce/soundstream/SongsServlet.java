package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** GET /api/songs?page=1&size=20 : catalogo paginado (page desde 1, size entre 1 y 50). */
@WebServlet("/api/songs")
public class SongsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Auth.require(req, resp) == null) {
            return;
        }
        int page;
        int size;
        try {
            page = req.getParameter("page") == null ? 1 : Integer.parseInt(req.getParameter("page"));
            size = req.getParameter("size") == null ? 20 : Integer.parseInt(req.getParameter("size"));
        } catch (NumberFormatException e) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid pagination");
            return;
        }
        if (page < 1 || size < 1 || size > 50) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid pagination");
            return;
        }

        List<SongCatalog.Song> all = SongCatalog.SONGS;
        int from = Math.min((page - 1) * size, all.size());
        int to = Math.min(from + size, all.size());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", page);
        body.put("size", size);
        body.put("total", all.size());
        body.put("items", all.subList(from, to));
        JsonUtil.write(resp, HttpServletResponse.SC_OK, body);
    }
}
