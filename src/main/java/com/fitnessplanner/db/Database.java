package com.fitnessplanner.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Paths;

public class Database {
    private static Database instance;
    private Connection conn;
    private final String DB_FILE = "fitness.db";

    private Database(){}

    public static synchronized Database getInstance(){
        if(instance == null) instance = new Database();
        return instance;
    }

    public void init() throws SQLException {
        String url = "jdbc:sqlite:" + Paths.get(DB_FILE).toAbsolutePath().toString();
        conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            // users table
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL DEFAULT 'USER'" +
                    ")");
            // workouts table
            st.execute("CREATE TABLE IF NOT EXISTS workouts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "date TEXT NOT NULL," +
                    "time TEXT," +
                    "type TEXT," +
                    "notes TEXT," +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ")");
            // exercises table
            st.execute("CREATE TABLE IF NOT EXISTS exercises (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "workout_id INTEGER NOT NULL," +
                    "name TEXT NOT NULL," +
                    "sets INTEGER," +
                    "reps INTEGER," +
                    "weight REAL," +
                    "FOREIGN KEY(workout_id) REFERENCES workouts(id) ON DELETE CASCADE" +
                    ")");
        }
        // create default admin
        try (Statement st = conn.createStatement()) {
            st.execute("INSERT OR IGNORE INTO users(username,password,role) VALUES('admin','admin', 'ADMIN')");
            st.execute("INSERT OR IGNORE INTO users(username,password,role) VALUES('coach','coach', 'COACH')");
        }
    }

    public Connection getConnection(){ return conn; }

    public void close(){
        try { if(conn != null) conn.close(); } catch(SQLException ignored){}
    }
}
