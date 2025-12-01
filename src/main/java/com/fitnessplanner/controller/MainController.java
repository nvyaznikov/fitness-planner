package com.fitnessplanner.controller;

import com.fitnessplanner.dao.ExerciseDAO;
import com.fitnessplanner.dao.WorkoutDAO;
import com.fitnessplanner.model.Exercise;
import com.fitnessplanner.model.User;
import com.fitnessplanner.model.Workout;
import com.fitnessplanner.service.ReportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.AnchorPane;


public class MainController {

    @FXML private ListView<Workout> workoutList;
    @FXML private TextArea detailsArea;
    @FXML private Label userLabel;

    private User currentUser;
    private WorkoutDAO workoutDAO = new WorkoutDAO();
    private ExerciseDAO exerciseDAO = new ExerciseDAO();
    private ReportService reportService = new ReportService();

    private ObservableList<Workout> workouts = FXCollections.observableArrayList();

    public void initialize(){
        // Setup custom cell factory for card-like appearance
        workoutList.setCellFactory(new Callback<ListView<Workout>, ListCell<Workout>>() {
            @Override
            public ListCell<Workout> call(ListView<Workout> param) {
                return new ListCell<>() {
                    @Override
                    protected void updateItem(Workout item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            String title = (item.getType() == null || item.getType().isBlank()) ? "Тренировка" : item.getType();
                            String date = item.getDate() == null ? "-" : item.getDate();
                            String time = item.getTime() == null ? "-" : item.getTime();
                            int exCount = item.getExercises() == null ? 0 : item.getExercises().size();
                            VBox box = new VBox(4);
                            Label l1 = new Label(title + " — " + date + " " + time);
                            l1.setStyle("-fx-font-weight:bold; -fx-font-size:13px;");
                            Label l2 = new Label("Упражнений: " + exCount + "  |  Примечание: " + (item.getNotes()==null?"":item.getNotes()));
                            box.getChildren().addAll(l1, l2);
                            box.setStyle("-fx-padding:8; -fx-border-color: #d0d7e5; -fx-border-radius:6; -fx-background-radius:6; -fx-background-color: #f7f9fc;");
                            setGraphic(box);
                        }
                    }
                };
            }
        });

        // Show details when selected
        workoutList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            showDetails(newV);
        });
    }

    public void setCurrentUser(User user){
        this.currentUser = user;
        userLabel.setText("Пользователь: " + user.getUsername());
        loadWorkouts();
    }

    private void loadWorkouts(){
        if (currentUser == null) return;
        List<Workout> list = workoutDAO.findByUser(currentUser.getId());
        // Ensure exercises are loaded
        for (Workout w : list) {
            w.setExercises(exerciseDAO.findByWorkout(w.getId())); // ← всегда грузим из БД
        }
        workouts.setAll(list);
        workoutList.setItems(workouts);
    }

    private void showDetails(Workout w){
        if (w == null) {
            detailsArea.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Дата: ").append(w.getDate()).append(" ").append(w.getTime()==null?"":" "+w.getTime()).append("\n");
        sb.append("Тип: ").append(w.getType()==null?"-":w.getType()).append("\n");
        sb.append("Примечание: ").append(w.getNotes()==null?"":w.getNotes()).append("\n\n");
        sb.append("Упражнения:\n");
        if (w.getExercises() == null || w.getExercises().isEmpty()){
            sb.append("  - нет упражнений\n");
        } else {
            for (Exercise e : w.getExercises()){
                sb.append(String.format("  - %s: %d x %d @ %.1f kg\n", e.getName(), e.getSets(), e.getReps(), e.getWeight()));
            }
        }
        detailsArea.setText(sb.toString());
    }

    @FXML
    public void onNewWorkout(){
        // Dialog for date/time/type/notes
        Dialog<Workout> dialog = new Dialog<>();
        dialog.setTitle("Новая тренировка");
        ButtonType addBtn = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<String> timeBox = new ComboBox<>();
        // hours 06..23 and minutes 00,15,30,45
        List<String> times = new ArrayList<>();
        for (int h=6; h<=23; h++){
            for (int m=0; m<60; m+=15){
                times.add(String.format("%02d:%02d", h, m));
            }
        }
        timeBox.getItems().addAll(times);
        timeBox.setEditable(false);
        timeBox.getSelectionModel().select(36); // ~ 15:00 default

        TextField typeField = new TextField();
        TextArea notesField = new TextArea();
        notesField.setPrefRowCount(3);

        GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(8);
        grid.add(new Label("Дата:"), 0, 0); grid.add(datePicker, 1, 0);
        grid.add(new Label("Время:"), 0, 1); grid.add(timeBox, 1, 1);
        grid.add(new Label("Тип:"), 0, 2); grid.add(typeField, 1, 2);
        grid.add(new Label("Примечание:"), 0, 3); grid.add(notesField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addBtn) {
                Workout w = new Workout();
                w.setUserId(currentUser.getId());
                w.setDate(datePicker.getValue().toString());
                w.setTime(timeBox.getValue());
                w.setType(typeField.getText());
                w.setNotes(notesField.getText());
                return w;
            }
            return null;
        });

        Optional<Workout> res = dialog.showAndWait();
        res.ifPresent(w -> {
            int id = workoutDAO.create(w);
            if (id > 0) {
                // reload to ensure id/exercises and visible list
                loadWorkouts();
                workoutList.getSelectionModel().selectFirst();
            } else {
                Alert a = new Alert(Alert.AlertType.ERROR, "Ошибка при добавлении тренировки");
                a.showAndWait();
            }
        });
    }

    @FXML
    public void onEditWorkout(){
        Workout sel = workoutList.getSelectionModel().getSelectedItem();
        if (sel == null) { new Alert(Alert.AlertType.INFORMATION, "Выберите тренировку").showAndWait(); return; }

        Dialog<Workout> dialog = new Dialog<>();
        dialog.setTitle("Редактировать тренировку");
        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker();
        if (sel.getDate()!=null) datePicker.setValue(LocalDate.parse(sel.getDate()));
        ComboBox<String> timeBox = new ComboBox<>();
        List<String> times = new ArrayList<>();
        for (int h=6; h<=23; h++){
            for (int m=0; m<60; m+=15){
                times.add(String.format("%02d:%02d", h, m));
            }
        }
        timeBox.getItems().addAll(times);
        if (sel.getTime()!=null) timeBox.getSelectionModel().select(sel.getTime());

        TextField typeField = new TextField(sel.getType());
        TextArea notesField = new TextArea(sel.getNotes());
        notesField.setPrefRowCount(3);

        GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(8);
        grid.add(new Label("Дата:"), 0, 0); grid.add(datePicker, 1, 0);
        grid.add(new Label("Время:"), 0, 1); grid.add(timeBox, 1, 1);
        grid.add(new Label("Тип:"), 0, 2); grid.add(typeField, 1, 2);
        grid.add(new Label("Примечание:"), 0, 3); grid.add(notesField, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveBtn) {
                sel.setDate(datePicker.getValue().toString());
                sel.setTime(timeBox.getValue());
                sel.setType(typeField.getText());
                sel.setNotes(notesField.getText());
                return sel;
            }
            return null;
        });

        Optional<Workout> res = dialog.showAndWait();
        res.ifPresent(w -> {
            boolean ok = workoutDAO.update(w);
            if (ok) loadWorkouts();
            else new Alert(Alert.AlertType.ERROR, "Ошибка при сохранении").showAndWait();
        });
    }

    @FXML
    public void onDeleteWorkout(){
        Workout sel = workoutList.getSelectionModel().getSelectedItem();
        if (sel == null) { new Alert(Alert.AlertType.INFORMATION, "Выберите тренировку").showAndWait(); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION, "Удалить тренировку?", ButtonType.YES, ButtonType.NO);
        c.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                boolean ok = workoutDAO.delete(sel.getId());
                if (ok) loadWorkouts();
                else new Alert(Alert.AlertType.ERROR, "Ошибка удаления").showAndWait();
            }
        });
    }

    @FXML
    public void onAddExercise(){
        Workout sel = workoutList.getSelectionModel().getSelectedItem();
        if (sel == null) { new Alert(Alert.AlertType.INFORMATION, "Выберите тренировку для добавления упражнения").showAndWait(); return; }

        Dialog<Exercise> dialog = new Dialog<>();
        dialog.setTitle("Добавить упражнение");
        ButtonType addBtn = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);

        TextField name = new TextField();
        TextField sets = new TextField();
        TextField reps = new TextField();
        TextField weight = new TextField();

        GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(8);
        grid.add(new Label("Название:"), 0, 0); grid.add(name, 1, 0);
        grid.add(new Label("Подходы:"), 0, 1); grid.add(sets, 1, 1);
        grid.add(new Label("Повторы:"), 0, 2); grid.add(reps, 1, 2);
        grid.add(new Label("Вес (kg):"), 0, 3); grid.add(weight, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(db -> {
            if (db == addBtn) {
                Exercise e = new Exercise();
                e.setWorkoutId(sel.getId());
                e.setName(name.getText());
                try { e.setSets(Integer.parseInt(sets.getText())); } catch(Exception ex){ e.setSets(0); }
                try { e.setReps(Integer.parseInt(reps.getText())); } catch(Exception ex){ e.setReps(0); }
                try { e.setWeight(Double.parseDouble(weight.getText())); } catch(Exception ex){ e.setWeight(0); }
                return e;
            }
            return null;
        });

        Optional<Exercise> res = dialog.showAndWait();
        res.ifPresent(e -> {
            boolean ok = exerciseDAO.create(e) > 0;
            if (ok) {
                // refresh selected workout exercises
                sel.setExercises(exerciseDAO.findByWorkout(sel.getId()));
                showDetails(sel);
                loadWorkouts();
            } else new Alert(Alert.AlertType.ERROR, "Ошибка при добавлении упражнения").showAndWait();
        });
    }

    @FXML
    public void onStatistics(){
        if (currentUser == null) return;
        Map<String, Object> stats = reportService.computeStats(currentUser.getId());
        int total = (int) stats.getOrDefault("total_workouts", 0);
        StringBuilder sb = new StringBuilder();
        sb.append("Всего тренировок: ").append(total).append("\n\n");
        sb.append("Лучшие веса по упражнениям:\n");
        Map<String, Double> best = (Map<String, Double>) stats.get("best_by_exercise");
        if (best != null) best.forEach((k,v)-> sb.append(k).append(": ").append(v).append(" кг\n"));

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Статистика");
        a.setHeaderText(null);
        a.setContentText(sb.toString());
        a.showAndWait();
    }
}
