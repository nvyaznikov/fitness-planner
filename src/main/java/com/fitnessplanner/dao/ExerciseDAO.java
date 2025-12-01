package com.fitnessplanner.dao;

import com.fitnessplanner.db.Database;
import com.fitnessplanner.model.Exercise;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExerciseDAO {

    public int create(Exercise e){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("INSERT INTO exercises(workout_id,name,sets,reps,weight) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getWorkoutId());
            ps.setString(2, e.getName());
            ps.setInt(3, e.getSets());
            ps.setInt(4, e.getReps());
            ps.setDouble(5, e.getWeight());
            int affected = ps.executeUpdate();
            if (affected == 0) return -1;
            try (ResultSet keys = ps.getGeneratedKeys()){
                if (keys.next()) e.setId(keys.getInt(1));
            }
            return e.getId();
        } catch (SQLException ex){ ex.printStackTrace(); return -1; }
    }


    public boolean update(Exercise e){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("UPDATE exercises SET name=?,sets=?,reps=?,weight=? WHERE id=?")) {
            ps.setString(1, e.getName());
            ps.setInt(2, e.getSets());
            ps.setInt(3, e.getReps());
            ps.setDouble(4, e.getWeight());
            ps.setInt(5, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex){ ex.printStackTrace(); return false; }
    }

    public boolean delete(int id){
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("DELETE FROM exercises WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex){ ex.printStackTrace(); return false; }
    }

    public List<Exercise> findByWorkout(int workoutId){
        List<Exercise> list = new ArrayList<>();
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("SELECT id, workout_id, name, sets, reps, weight FROM exercises WHERE workout_id = ?")) {
            ps.setInt(1, workoutId);
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    Exercise e = new Exercise();
                    e.setId(rs.getInt("id"));
                    e.setWorkoutId(rs.getInt("workout_id"));
                    e.setName(rs.getString("name"));
                    e.setSets(rs.getInt("sets"));
                    e.setReps(rs.getInt("reps"));
                    e.setWeight(rs.getDouble("weight"));
                    list.add(e);
                }
            }
        } catch (SQLException ex){ ex.printStackTrace(); }
        return list;
    }
}
