package ec.edu.uce.soundstream;

import java.util.List;

/**
 * Catalogo de PRUEBA en memoria para que el frontend pueda desarrollar.
 * TODO: reemplazar por consultas a PostgreSQL cuando Jorge entregue el esquema.
 */
final class SongCatalog {

    static class Song {
        final int id;
        final String title;
        final String artist;
        final int durationSeconds;

        Song(int id, String title, String artist, int durationSeconds) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.durationSeconds = durationSeconds;
        }
    }

    static final List<Song> SONGS = List.of(
            new Song(1, "Demo Track 1", "Demo Artist", 180),
            new Song(2, "Demo Track 2", "Demo Artist", 200),
            new Song(3, "Sample Song", "Sample Band", 215),
            new Song(4, "Test Melody", "Sample Band", 190),
            new Song(5, "Placeholder", "Demo Artist", 240));

    private SongCatalog() {
    }
}
