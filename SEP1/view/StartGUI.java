package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.ModelManager;

public class StartGUI extends Application
{
  @Override
  public void start(Stage stage)
  {
    ModelManager model = new ModelManager(
        "users.xml",
        "tasks.xml",
        "greentasks.xml",
        "trades.xml"
    );

    MainTab root = new MainTab(model);

    Scene scene = new Scene(root, 900, 600);

    stage.setTitle("Task & User Management");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args)
  {
    launch(args);
  }
}
