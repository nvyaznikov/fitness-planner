package com.fitnessplanner.dao;

import com.fitnessplanner.db.Database;
import com.fitnessplanner.model.User;

import java.sql.*;

public class UserDAO {

    public User findByUsername(String username){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("SELECT id, username, password, role FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("role"));
                }
            }
        } catch (SQLException e){ e.printStackTrace(); }
        return null;
    }

    public boolean create(User user){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("INSERT INTO users(username,password,role) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());
            int affected = ps.executeUpdate();
            if (affected == 0) return false;
            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()) user.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e){ e.printStackTrace(); return false; }
    }
}
