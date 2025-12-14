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

public class TradesTab {
  private final ModelManager model;

  private TableView<TradeOffer> tradesTable;
  private TableColumn<TradeOffer, String> descriptionColumn;
  private TableColumn<TradeOffer, Integer> priceColumn;
  private TableColumn<TradeOffer, String> sellerColumn;

  public TradesTab(ModelManager model) {
    this.model = model;
  }

  public Tab getTab() {
    Tab tab = new Tab("Trades");
    tab.setClosable(false);

    tradesTable = new TableView<>();
    tradesTable.setPrefHeight(300);
    tradesTable.setEditable(true);

    descriptionColumn = new TableColumn<>("Description");
    descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    descriptionColumn.setPrefWidth(200);
    descriptionColumn.setReorderable(false);

    priceColumn = new TableColumn<>("Price");
    priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
    priceColumn.setPrefWidth(80);
    priceColumn.setReorderable(false);

    sellerColumn = new TableColumn<>("Seller");
    sellerColumn.setCellValueFactory(c ->
        new javafx.beans.property.SimpleStringProperty(c.getValue().getUser().getName()));
    sellerColumn.setPrefWidth(150);
    sellerColumn.setReorderable(false);

    tradesTable.getColumns().addAll(descriptionColumn, priceColumn, sellerColumn);

    descriptionColumn.setCellFactory(TextFieldTableCell.forTableColumn());
    descriptionColumn.setOnEditCommit(e -> {
      TradeOffer trade = e.getRowValue();
      trade.setDescription(e.getNewValue());
      model.updateTradeOffer(trade);
      updateTable();
    });

    priceColumn.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
    priceColumn.setOnEditCommit(e -> {
      TradeOffer trade = e.getRowValue();
      if (e.getNewValue() <= 0) {
        showAlert("Invalid Price", "Price must be positive.");
        tradesTable.refresh();
        return;
      }
      trade.setPrice(e.getNewValue());
      model.updateTradeOffer(trade);
      updateTable();
    });

    TextField descField = new TextField();
    descField.setPromptText("Description");
    TextField priceField = new TextField();
    priceField.setPromptText("Price");

    ComboBox<User> sellerBox = new ComboBox<>(FXCollections.observableArrayList(model.getAllUsers().getAll()));
    sellerBox.setPromptText("Seller");

    Button addBtn = new Button("Add Trade");
    addBtn.setOnAction(e -> {
      try {
        String desc = descField.getText().trim();
        int price = Integer.parseInt(priceField.getText().trim());
        User seller = sellerBox.getValue();
        if (desc.isEmpty() || price <= 0 || seller == null) {
          showAlert("Invalid Input", "Please fill all fields correctly.");
          return;
        }
        TradeOffer newTrade = new TradeOffer(desc, price, seller);
        model.addTradeOffer(newTrade);
        descField.clear();
        priceField.clear();
        sellerBox.getSelectionModel().clearSelection();
        updateTable();
      } catch (NumberFormatException ex) {
        showAlert("Invalid Input", "Price must be a number.");
      }
    });

    HBox addRow = new HBox(10, descField, priceField, sellerBox, addBtn);
    addRow.setPadding(new Insets(5));
    addRow.setAlignment(Pos.CENTER);

    ComboBox<User> buyerBox = new ComboBox<>(FXCollections.observableArrayList(model.getAllUsers().getAll()));
    buyerBox.setPromptText("Buyer");

    Button completeBtn = new Button("Complete Trade");
    Button removeBtn = new Button("Remove");

    completeBtn.setOnAction(e -> {
      TradeOffer trade = tradesTable.getSelectionModel().getSelectedItem();
      User buyer = buyerBox.getValue();

      if (trade != null && buyer != null) {
        if (buyer.equals(trade.getUser())) {
          showAlert("Invalid Trade", "Buyer cannot be the seller.");
          return;
        }
        if (buyer.getBalance() >= trade.getPrice()) {
          buyer.addBalance(-trade.getPrice());
          trade.getUser().addBalance(trade.getPrice());
          model.updateUser(buyer);
          model.updateUser(trade.getUser());
          model.removeTradeOffer(trade.getDescription());
          updateTable();
        } else {
          showAlert("Insufficient Balance", "Buyer does not have enough balance.");
        }
      }
    });

    removeBtn.setOnAction(e -> {
      TradeOffer trade = tradesTable.getSelectionModel().getSelectedItem();
      if (trade != null) {
        model.removeTradeOffer(trade.getDescription());
        updateTable();
      }
    });

    HBox row = new HBox(10, buyerBox, completeBtn, removeBtn);
    row.setPadding(new Insets(5));
    row.setAlignment(Pos.CENTER);

    VBox root = new VBox(10, tradesTable, addRow, row);
    root.setPadding(new Insets(10));
    root.setAlignment(Pos.CENTER);

    updateTable();

    tab.setContent(root);
    return tab;
  }

  private void updateTable() {
    tradesTable.setItems(FXCollections.observableArrayList(model.getAllTradeOffers().getAll()));
  }

  private void showAlert(String title, String message) {
    Alert a = new Alert(Alert.AlertType.INFORMATION);
    a.setTitle(title);
    a.setHeaderText(null);
    a.setContentText(message);
    a.showAndWait();
  }
}
