package at.fhtw.mrp.model;

// Das Profil, das ein User über GET /api/users/profile sieht.
// Die Statistiken werden jedes Mal aus den Ratings und Favoriten berechnet.
public class UserProfile {

    private int id;
    private String username;
    private String email;
    private int totalRatings;
    private double averageScore; // Durchschnitt der Sterne, die der User vergeben hat
    private String favoriteGenre; // das Genre, das am häufigsten bei seinen bewerteten Medien vorkommt
    private int favoriteCount;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getTotalRatings() { return totalRatings; }
    public void setTotalRatings(int totalRatings) { this.totalRatings = totalRatings; }

    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double averageScore) { this.averageScore = averageScore; }

    public String getFavoriteGenre() { return favoriteGenre; }
    public void setFavoriteGenre(String favoriteGenre) { this.favoriteGenre = favoriteGenre; }

    public int getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(int favoriteCount) { this.favoriteCount = favoriteCount; }
}
