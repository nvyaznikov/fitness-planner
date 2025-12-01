package com.fitnessplanner.dao;

import com.fitnessplanner.db.Database;
import com.fitnessplanner.model.Workout;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkoutDAO {

    public int create(Workout w){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("INSERT INTO workouts(user_id,date,time,type,notes) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, w.getUserId());
            ps.setString(2, w.getDate());
            ps.setString(3, w.getTime());
            ps.setString(4, w.getType());
            ps.setString(5, w.getNotes());
            int affected = ps.executeUpdate();
            if (affected == 0) return -1;
            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()) w.setId(keys.getInt(1));
            }
            return w.getId();
        } catch (SQLException e){ e.printStackTrace(); return -1; }
    }

    public boolean update(Workout w){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("UPDATE workouts SET date=?,time=?,type=?,notes=? WHERE id=?")) {
            ps.setString(1, w.getDate());
            ps.setString(2, w.getTime());
            ps.setString(3, w.getType());
            ps.setString(4, w.getNotes());
            ps.setInt(5, w.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e){ e.printStackTrace(); return false; }
    }

    public boolean delete(int id){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("DELETE FROM workouts WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e){ e.printStackTrace(); return false; }
    }

    public List<Workout> findByUser(int userId){
        List<Workout> list = new ArrayList<>();
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("SELECT id,user_id,date,time,type,notes FROM workouts WHERE user_id = ? ORDER BY date DESC, time DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    Workout w = new Workout();
                    w.setId(rs.getInt("id"));
                    w.setUserId(rs.getInt("user_id"));
                    w.setDate(rs.getString("date"));
                    w.setTime(rs.getString("time"));
                    w.setType(rs.getString("type"));
                    w.setNotes(rs.getString("notes"));
                    // Do NOT load exercises here to avoid extra DB calls; controller will load when needed
                    list.add(w);
                }
            }
        } catch (SQLException e){ e.printStackTrace(); }
        return list;
    }
}
