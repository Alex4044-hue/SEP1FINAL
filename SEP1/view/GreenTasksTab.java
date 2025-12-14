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

public class GreenTasksTab
{
  private final ModelManager model;

  private TableView<GreenTask> greenTasksTable;
  private TableColumn<GreenTask, String> descriptionColumn;
  private TableColumn<GreenTask, Integer> rewardColumn;

  public GreenTasksTab(ModelManager model)
  {
    this.model = model;
  }

  public Tab getTab()
  {
    Tab tab = new Tab("Green Tasks");
    tab.setClosable(false);

    greenTasksTable = new TableView<>();
    greenTasksTable.setPrefHeight(300);
    greenTasksTable.setEditable(true);

    descriptionColumn = new TableColumn<>("Description");
    descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    descriptionColumn.setPrefWidth(250);
    descriptionColumn.setReorderable(false);

    rewardColumn = new TableColumn<>("Reward");
    rewardColumn.setCellValueFactory(new PropertyValueFactory<>("reward"));
    rewardColumn.setPrefWidth(100);
    rewardColumn.setReorderable(false);

    greenTasksTable.getColumns().addAll(descriptionColumn, rewardColumn);
    updateTable();

    // Editable cells
    descriptionColumn.setCellFactory(TextFieldTableCell.forTableColumn());
    descriptionColumn.setOnEditCommit(e ->
    {
      GreenTask task = e.getRowValue();
      task.setDescription(e.getNewValue());
      model.updateGreenTask(task);
    });

    rewardColumn.setCellFactory(
        TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
    rewardColumn.setOnEditCommit(e ->
    {
      GreenTask task = e.getRowValue();
      task.setReward(e.getNewValue());
      model.updateGreenTask(task);
    });

    TextField descField = new TextField();
    descField.setPromptText("Description");

    TextField rewardField = new TextField();
    rewardField.setPromptText("Reward");

    Button addBtn = new Button("Add");
    Button removeBtn = new Button("Remove");

    HBox row = new HBox(10, descField, rewardField, addBtn, removeBtn);
    row.setAlignment(Pos.CENTER);
    row.setPadding(new Insets(5));

    addBtn.setOnAction(e ->
    {
      try
      {
        model.addGreenTask(new GreenTask(
            descField.getText(),
            Integer.parseInt(rewardField.getText())));
        updateTable();
        descField.clear();
        rewardField.clear();
      }
      catch (Exception ignored) {}
    });

    removeBtn.setOnAction(e ->
    {
      GreenTask selected = greenTasksTable.getSelectionModel().getSelectedItem();
      if (selected != null)
      {
        model.removeGreenTask(selected.getDescription());
        updateTable();
      }
    });

    VBox root = new VBox(10, greenTasksTable, row);
    root.setPadding(new Insets(10));
    root.setAlignment(Pos.CENTER);

    tab.setContent(root);
    return tab;
  }

  private void updateTable()
  {
    greenTasksTable.setItems(
        FXCollections.observableArrayList(model.getAllGreenTasks().getAll()));
  }
}
