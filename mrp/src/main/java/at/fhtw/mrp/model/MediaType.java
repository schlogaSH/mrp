package at.fhtw.mrp.model;

import com.fasterxml.jackson.annotation.JsonValue;

// Die drei erlaubten Arten von Medien
public enum MediaType {
    MOVIE("movie"),
    SERIES("series"),
    GAME("game");

    // so steht der Typ im JSON und in der Datenbank (klein geschrieben)
    private final String value;

    MediaType(String value) {
        this.value = value;
    }

    // Mit KI-Hilfe gemacht: @JsonValue sagt Jackson, dass es im JSON "movie" statt "MOVIE"
    // verwenden soll. Das gilt beim Lesen und beim Schreiben, so passt es zur Postman Collection.
    @JsonValue
    public String getValue() {
        return value;
    }

    // sucht den passenden Typ zu einem Text aus der Datenbank, null wenn es keinen gibt
    public static MediaType fromString(String text) {
        for (MediaType type : MediaType.values()) {
            if (type.value.equals(text)) {
                return type;
            }
        }
        return null;
    }
}
