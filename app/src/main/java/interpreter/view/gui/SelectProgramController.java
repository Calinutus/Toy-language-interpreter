package interpreter.view.gui;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class SelectProgramController {
    @FXML private ListView<IStmt> programs;
    @FXML private Button runButton;

    @FXML
    private void initialize() {
        programs.getItems().setAll(Examples.all());
        runButton.disableProperty().bind(
                programs.getSelectionModel().selectedItemProperty().isNull());
        programs.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && !programs.getSelectionModel().isEmpty()) {
                handleRun();
            }
        });
    }

    @FXML
    private void handleRun() {
        IStmt program = programs.getSelectionModel().getSelectedItem();
        int number = programs.getSelectionModel().getSelectedIndex() + 1;
        if (program == null) {
            return;
        }

        try {
            program.typecheck(new MyDictionary<>());
            Repository repo = new Repository(PrgState.of(program), "log" + number + ".txt");
            openProgramWindow(new Controller(repo, true), "Example " + number);
        } catch (MyException e) {
            new Alert(Alert.AlertType.ERROR,
                    "The program is not well typed:\n" + e.getMessage()).showAndWait();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Cannot open the program window: " + e.getMessage()).showAndWait();
        }
    }

    private void openProgramWindow(Controller controller, String title) throws IOException {
        URL fxmlUrl = getClass().getResource("program-view.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = getClass().getResource("/program-view.fxml");
        }
        if (fxmlUrl == null) {
            throw new IOException("Could not find program-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        ProgramViewController view = loader.getController();
        view.setController(controller);

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setOnHidden(e -> controller.shutdown());
        stage.show();
    }
}
