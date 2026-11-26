package com.artisantz.config;

public final class DatabaseConfig {
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig defaultPostgres() {
        String host = System.getProperty("db.host", "localhost");
        String port = System.getProperty("db.port", "5432");
        String db = System.getProperty("db.name", "artisantz_pos_staging");
        String user = System.getProperty("db.user", "postgres");
        String pass = System.getProperty("db.pass", "123456");
        return new DatabaseConfig(
                "jdbc:postgresql://" + host + ":" + port + "/" + db,
                user,
                pass
        );
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
