package com.fitnessplanner.service;

import com.fitnessplanner.dao.ExerciseDAO;
import com.fitnessplanner.dao.WorkoutDAO;
import com.fitnessplanner.model.Exercise;
import com.fitnessplanner.model.Workout;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.fitnessplanner.db.Database;

/**
 * ReportService - provides CSV export and summary statistics.
 * For PDF export you can add a dependency (Apache PDFBox or iText) and format pages.
 */
public class ReportService {

    private WorkoutDAO workoutDAO = new WorkoutDAO();

    public void exportWorkoutsCsv(int userId, String filePath) throws Exception {
        List<Workout> workouts = workoutDAO.findByUser(userId);
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("workout_id,user_id,date,time,type,notes,exercise_name,sets,reps,weight");
            for (Workout w : workouts){
                for (Exercise e : w.getExercises()){
                    pw.printf("%d,%d,%s,%s,%s,%s,%s,%d,%d,%.2f%n",
                            w.getId(), w.getUserId(), w.getDate(), w.getTime(), w.getType(), w.getNotes(),
                            e.getName(), e.getSets(), e.getReps(), e.getWeight());
                }
                if (w.getExercises().isEmpty()){
                    pw.printf("%d,%d,%s,%s,%s,%s,%s,%s,%s,%s%n", w.getId(), w.getUserId(), w.getDate(), w.getTime(),
                            w.getType(), w.getNotes(), "","","","");
                }
            }
        }
    }

    public Map<String, Object> computeStats(int userId){
        Map<String, Object> res = new HashMap<>();
        // total workouts
        int total = 0;
        try (PreparedStatement ps = Database.getInstance().getConnection()
                .prepareStatement("SELECT COUNT(*) AS c FROM workouts WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()){ if (rs.next()) total = rs.getInt("c"); }
        } catch (Exception e){ e.printStackTrace(); }
        res.put("total_workouts", total);

        // best by exercise (max weight) and total tonnage (sum weight * sets * reps)
        try (PreparedStatement ps = Database.getInstance().getConnection().prepareStatement(
                "SELECT name, MAX(weight) AS best_weight, SUM(weight*sets*reps) AS tonnage " +
                        "FROM exercises e JOIN workouts w ON e.workout_id = w.id WHERE w.user_id = ? GROUP BY name")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()){
                Map<String, Double> best = new HashMap<>();
                Map<String, Double> tonnage = new HashMap<>();
                while (rs.next()){
                    best.put(rs.getString("name"), rs.getDouble("best_weight"));
                    tonnage.put(rs.getString("name"), rs.getDouble("tonnage"));
                }
                res.put("best_by_exercise", best);
                res.put("tonnage_by_exercise", tonnage);
            }
        } catch (Exception e){ e.printStackTrace(); }

        return res;
    }
}
