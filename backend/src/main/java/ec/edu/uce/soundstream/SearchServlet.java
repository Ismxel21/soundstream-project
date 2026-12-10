package ec.edu.uce.soundstream;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** GET /api/search?q=texto : busca en titulo o artista (maximo 50 resultados). */
@WebServlet("/api/search")
public class SearchServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Auth.require(req, resp) == null) {
            return;
        }
        String q = req.getParameter("q");
        if (q == null || q.isBlank()) {
            JsonUtil.error(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing query");
            return;
        }
        String needle = q.trim().toLowerCase(Locale.ROOT);

        // TODO: busqueda real en PostgreSQL
        List<SongCatalog.Song> items = SongCatalog.SONGS.stream()
                .filter(s -> s.title.toLowerCase(Locale.ROOT).contains(needle)
                        || s.artist.toLowerCase(Locale.ROOT).contains(needle))
                .limit(50)
                .collect(Collectors.toList());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("query", q.trim());
        body.put("total", items.size());
        body.put("items", items);
        JsonUtil.write(resp, HttpServletResponse.SC_OK, body);
    }
}
