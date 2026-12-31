package at.fhtw.mrp.model;

// Ein Benutzer der Plattform
public class User {

    private int id;
    private String username;
    private String password; // beim Registrieren das eingegebene Passwort, aus der Datenbank der BCrypt-Hash
    private String email; // optional, kann im Profil geändert werden

    // leerer Konstruktor, den braucht Jackson zum Einlesen vom JSON
    public User() {
    }

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
