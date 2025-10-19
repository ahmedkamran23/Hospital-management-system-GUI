public abstract class User {
    private String userId;
    private String username;
    private String password;
    private String name;

    public User(String userId, String username, String password, String name) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        HospitalSystem.getInstance().updateUserPassword(this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Method to validate login
    public boolean validateLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}