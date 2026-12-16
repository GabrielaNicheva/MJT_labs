
package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record BoardGame(
    int id,
    String name,
    int yearPublished,
    int minPlayers,
    int maxPlayers,
    int playTime,
    int minAge,
    int usersRated,
    double ratingAverage,
    int bggRank,
    double complexityAverage,
    int ownedUsers,
    Set<String> mechanics,
    Set<String> domains
) {
    private static final int ENTITIES_COUNT = 14;
    private static final double MAX_RATING = 10.0;
    private static final double MAX_COMPLEXITY = 5.0;

    public static BoardGame of(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Line cannot be null or blank");
        }

        String[] entities = line.split(";", -1);

        if (entities.length != ENTITIES_COUNT) {
            throw new IllegalArgumentException("Invalid number of fields");
        }

        return createBoardGame(entities);
    }

    private static BoardGame createBoardGame(String[] entities) {
        int index = 0;

        int id = parsePositiveNumber(entities[index++], "ID");
        String name = validateString(entities[index++], "Name");
        int yearPublished = parseNumber(entities[index++], "Year Published");
        int minPlayers = parseNonNegativeNumber(entities[index++], "Min Players");
        int maxPlayers = parseNonNegativeNumber(entities[index++], "Max Players");
        int playTime = parseNonNegativeNumber(entities[index++], "Play Time");
        int minAge = parseNonNegativeNumber(entities[index++], "Min Age");
        int usersRated = parseNonNegativeNumber(entities[index++], "Users Rated");
        double ratingAverage = parseBoundedDouble(entities[index++], "Rating Average", MAX_RATING);
        int bggRank = parsePositiveNumber(entities[index++], "BGG Rank");
        double complexityAverage = parseBoundedDouble(entities[index++], "Complexity Average", MAX_COMPLEXITY);
        int ownedUsers = parseNonNegativeNumber(entities[index++], "Owned Users");
        Set<String> mechanics = parseSet(entities[index++]);
        Set<String> domains = parseSet(entities[index]);

        return new BoardGame(id, name, yearPublished, minPlayers, maxPlayers, playTime, minAge,
            usersRated, ratingAverage, bggRank, complexityAverage, ownedUsers, mechanics, domains);
    }

    private static String validateString(String data, String description) {
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException(description + " cannot be blank");
        }

        return data.strip();
    }

    private static int parseNumber(String input, String description) {
        return Integer.parseInt(validateString(input, description));
    }

    private static int parsePositiveNumber(String input, String description) {
        int number = parseNumber(input, description);

        if (number <= 0) {
            throw new IllegalArgumentException(description + " must be positive");
        }

        return number;
    }

    private static int parseNonNegativeNumber(String input, String description) {
        int number = parseNumber(input, description);

        if (number < 0) {
            throw new IllegalArgumentException(description + " must be non-negative");
        }

        return number;
    }

    private static double parseBoundedDouble(String input, String description, double maxValue) {
        String normalized = validateString(input, description).replace(',', '.');
        double number = Double.parseDouble(normalized);

        if (number < 0 || number > maxValue) {
            throw new IllegalArgumentException(description + " must be in range [0, " + maxValue + "]");
        }

        return number;
    }

    private static Set<String> parseSet(String input) {
        if (input == null || input.isBlank()) {
            return Set.of();
        }

        return Stream.of(input.split(",", -1))
            .map(String::strip)
            .filter(element -> !element.isBlank())
            .collect(Collectors.toUnmodifiableSet());
    }
}
