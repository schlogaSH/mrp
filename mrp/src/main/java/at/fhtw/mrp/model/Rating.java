package at.fhtw.mrp.model;

import java.time.LocalDateTime;

// Eine Bewertung von einem User zu einem Media Eintrag
public class Rating {

    private int id;
    private int mediaId;
    private int userId;
    private int stars; // 1 bis 5
    private String comment;
    private boolean confirmed; // Kommentar ist erst sichtbar wenn bestätigt
    private LocalDateTime createdAt;
    private int likes; // Anzahl Likes, wird beim Laden aus der Datenbank gezählt

    public Rating() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMediaId() { return mediaId; }
    public void setMediaId(int mediaId) { this.mediaId = mediaId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
}
