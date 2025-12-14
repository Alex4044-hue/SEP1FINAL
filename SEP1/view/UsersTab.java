package view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;
import javafx.util.converter.IntegerStringConverter;
import model.*;

public class UsersTab
{
  private final ModelManager model;

  private TableView<User> usersTable;
  private TableView.TableViewSelectionModel<User> selectionModel;

  private TableColumn<User, String> nameColumn;
  private TableColumn<User, Integer> balanceColumn;
  private TableColumn<User, Boolean> activeColumn;
  private TableColumn<User, Integer> boostColumn;

  public UsersTab(ModelManager model)
  {
    this.model = model;
  }

  public Tab getTab()
  {
    Tab tab = new Tab("Users");
    tab.setClosable(false);

    // TABLE
    usersTable = new TableView<>();
    usersTable.setPrefHeight(300);
    usersTable.setEditable(true);

    selectionModel = usersTable.getSelectionModel();

    nameColumn = new TableColumn<>("Name");
    nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    nameColumn.setPrefWidth(150);
    nameColumn.setReorderable(false);

    balanceColumn = new TableColumn<>("Balance");
    balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));
    balanceColumn.setPrefWidth(100);
    balanceColumn.setReorderable(false);

    activeColumn = new TableColumn<>("Active");
    activeColumn.setCellValueFactory(new PropertyValueFactory<>("activity"));
    activeColumn.setPrefWidth(80);
    activeColumn.setReorderable(false);

    boostColumn = new TableColumn<>("Boost %");
    boostColumn.setCellValueFactory(new PropertyValueFactory<>("boost"));
    boostColumn.setPrefWidth(80);
    boostColumn.setReorderable(false);

    usersTable.getColumns().addAll(
        nameColumn, balanceColumn, activeColumn, boostColumn);

    updateUsersTable();

    //CELL FACTORIES

    // Name
    nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
    nameColumn.setOnEditCommit(e ->
    {
      User user = e.getRowValue();
      user.setName(e.getNewValue());
      model.updateUser(user);
    });

    // Balance
    balanceColumn.setCellFactory(
        TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
    balanceColumn.setOnEditCommit(e ->
    {
      User user = e.getRowValue();
      user.setBalance(e.getNewValue());
      model.updateUser(user);
    });

    // Active
    activeColumn.setCellFactory(CheckBoxTableCell.forTableColumn(activeColumn));
    activeColumn.setOnEditCommit(e ->
    {
      User user = e.getRowValue();
      user.setActivity(e.getNewValue());
      model.updateUser(user);
      usersTable.refresh(); // reflect boost reset if inactive
    });

    // Boost (rules enforced in model)
    boostColumn.setCellFactory(
        TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
    boostColumn.setOnEditCommit(e ->
    {
      User user = e.getRowValue();

      try
      {
        user.setBoost(e.getNewValue());
        model.updateUser(user);
      }
      catch (IllegalArgumentException ex)
      {
        showAlert("Invalid Boost", ex.getMessage());
        usersTable.refresh();
      }
    });

    // INPUT AREA

    TextField nameField = new TextField();
    nameField.setPromptText("Name");

    TextField balanceField = new TextField();
    balanceField.setPromptText("Balance");

    CheckBox activeBox = new CheckBox("Active");

    TextField boostField = new TextField();
    boostField.setPromptText("Boost %");

    Button addBtn = new Button("Add User");
    Button removeBtn = new Button("Remove Selected");

    HBox inputRow = new HBox(10,
        nameField, balanceField, activeBox, boostField, addBtn, removeBtn);
    inputRow.setPadding(new Insets(5));
    inputRow.setAlignment(Pos.CENTER);

    //BUTTON ACTIONS

    addBtn.setOnAction(e ->
    {
      try
      {
        User user = new User(
            nameField.getText(),
            Integer.parseInt(balanceField.getText()),
            activeBox.isSelected(),
            boostField.getText().isEmpty() ? 0 : Integer.parseInt(boostField.getText())
        );

        model.addUser(user);
        updateUsersTable();

        nameField.clear();
        balanceField.clear();
        boostField.clear();
        activeBox.setSelected(false);
      }
      catch (Exception ex)
      {
        showAlert("Input Error",
            "Check values:\n• Balance must be an integer\n• Boost 10–30 if active");
      }
    });

    removeBtn.setOnAction(e ->
    {
      User selected = selectionModel.getSelectedItem();
      if (selected != null)
      {
        model.removeUser(selected.getName());
        updateUsersTable();
      }
    });

    // ROOT

    VBox root = new VBox(10, usersTable, inputRow);
    root.setPadding(new Insets(10));
    root.setAlignment(Pos.CENTER);

    tab.setContent(root);
    return tab;
  }

  private void updateUsersTable()
  {
    usersTable.setItems(
        FXCollections.observableArrayList(model.getAllUsers().getAll()));
  }

  private void showAlert(String title, String message)
  {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}
