package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

public class BoardGameLoader {
    public static List<BoardGame> load(Reader reader) throws IOException {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }

        BufferedReader bufferedReader = new BufferedReader(reader);

        try {
            return bufferedReader.lines()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(BoardGameLoader::parseSafely)
                .flatMap(Optional::stream)
                .toList();
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private static Optional<BoardGame> parseSafely(String line) {
        try {
            return Optional.of(BoardGame.of(line));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
