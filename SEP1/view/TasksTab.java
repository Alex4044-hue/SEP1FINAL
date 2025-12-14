package view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;
import javafx.util.converter.IntegerStringConverter;
import model.*;

public class TasksTab
{
  private final ModelManager model;

  private TableView<Task> tasksTable;
  private TableColumn<Task, String> descriptionColumn;
  private TableColumn<Task, Integer> rewardColumn;

  public TasksTab(ModelManager model)
  {
    this.model = model;
  }

  public Tab getTab()
  {
    Tab tab = new Tab("Tasks");
    tab.setClosable(false);

    tasksTable = new TableView<>();
    tasksTable.setPrefHeight(300);
    tasksTable.setEditable(true);

    descriptionColumn = new TableColumn<>("Description");
    descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    descriptionColumn.setPrefWidth(250);
    descriptionColumn.setReorderable(false);

    rewardColumn = new TableColumn<>("Reward");
    rewardColumn.setCellValueFactory(new PropertyValueFactory<>("reward"));
    rewardColumn.setPrefWidth(100);
    rewardColumn.setReorderable(false);

    tasksTable.getColumns().addAll(descriptionColumn, rewardColumn);
    updateTable();

    descriptionColumn.setCellFactory(TextFieldTableCell.forTableColumn());
    descriptionColumn.setOnEditCommit(e ->
    {
      Task task = e.getRowValue();
      task.setDescription(e.getNewValue());
      model.updateTask(task);
    });

    rewardColumn.setCellFactory(
        TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
    rewardColumn.setOnEditCommit(e ->
    {
      Task task = e.getRowValue();
      task.setReward(e.getNewValue());
      model.updateTask(task);
    });

    TextField descField = new TextField();
    descField.setPromptText("Description");

    TextField rewardField = new TextField();
    rewardField.setPromptText("Reward");

    ComboBox<User> userBox = new ComboBox<>(
        FXCollections.observableArrayList(model.getAllUsers().getAll()));
    userBox.setPromptText("User");

    Button addBtn = new Button("Add");
    Button completeBtn = new Button("Complete");
    Button removeBtn = new Button("Remove");

    HBox row = new HBox(10, descField, rewardField, userBox,
        addBtn, completeBtn, removeBtn);
    row.setPadding(new Insets(5));
    row.setAlignment(Pos.CENTER);

    addBtn.setOnAction(e ->
    {
      try
      {
        model.addTask(new Task(
            descField.getText(),
            Integer.parseInt(rewardField.getText())));
        updateTable();
        descField.clear();
        rewardField.clear();
      }
      catch (Exception ignored) {}
    });

    completeBtn.setOnAction(e ->
    {
      Task task = tasksTable.getSelectionModel().getSelectedItem();
      User user = userBox.getValue();

      if (task != null && user != null)
      {
        user.addBalance(task.getReward());
        model.updateUser(user);
        model.removeTask(task.getDescription());
        updateTable();
      }
    });

    removeBtn.setOnAction(e ->
    {
      Task task = tasksTable.getSelectionModel().getSelectedItem();
      if (task != null)
      {
        model.removeTask(task.getDescription());
        updateTable();
      }
    });

    VBox root = new VBox(10, tasksTable, row);
    root.setPadding(new Insets(10));
    root.setAlignment(Pos.CENTER);

    tab.setContent(root);
    return tab;
  }

  private void updateTable()
  {
    tasksTable.setItems(
        FXCollections.observableArrayList(model.getAllTasks().getAll()));
  }
}
