package interpreter.view.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class InterpreterApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = InterpreterApp.class.getResource("select-program.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("Missing /interpreter/view/gui/select-program.fxml on classpath");
        }

        var loader = new FXMLLoader(fxmlUrl);
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Toy interpreter - select a program");
        stage.show();
    }
}
