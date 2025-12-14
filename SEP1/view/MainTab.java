package view;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import model.ModelManager;

public class MainTab extends BorderPane
{
  public MainTab(ModelManager model)
  {
    TabPane tabPane = new TabPane();
    Tab usersTab = new UsersTab(model).getTab();
    Tab tasksTab = new TasksTab(model).getTab();
    Tab tradesTab = new TradesTab(model).getTab();
    Tab greenTasksTab = new GreenTasksTab(model).getTab();
    tabPane.getTabs().addAll(usersTab, tasksTab, tradesTab, greenTasksTab);
    this.setCenter(tabPane);
  }
}