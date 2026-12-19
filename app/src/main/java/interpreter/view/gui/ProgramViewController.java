package interpreter.view.gui;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.value.IValue;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Map;

public class ProgramViewController {

    public record HeapEntry(Integer address, String value) {}
    public record SymEntry(String variableName, String value) {}

    @FXML
    private TextField prgStateCountField;

    @FXML
    private TableView<HeapEntry> heapTableView;

    @FXML
    private TableColumn<HeapEntry, Integer> heapAddressColumn;

    @FXML
    private TableColumn<HeapEntry, String> heapValueColumn;

    @FXML
    private ListView<String> outListView;

    @FXML
    private ListView<String> fileTableListView;

    @FXML
    private ListView<Integer> prgStateListView;

    @FXML
    private TableView<SymEntry> symTableView;

    @FXML
    private TableColumn<SymEntry, String> symVarColumn;

    @FXML
    private TableColumn<SymEntry, String> symValueColumn;

    @FXML
    private ListView<String> exeStackListView;

    @FXML
    private Button runOneStepButton;

    private Controller controller;

    @FXML
    public void initialize() {
        heapAddressColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().address()));
        heapValueColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().value()));

        symVarColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().variableName()));
        symValueColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().value()));

        prgStateListView.getSelectionModel().selectedItemProperty().addListener((obs, oldId, newId) -> {
            if (newId != null) {
                refreshSelectedProgramState(newId);
            }
        });
    }

    public void setController(Controller controller) {
        this.controller = controller;
        refreshAll();
    }

    @FXML
    private void handleRunOneStep() {
        if (controller == null) {
            return;
        }

        try {
            if (controller.isFinished()) {
                runOneStepButton.setDisable(true);
                refreshAll();
                return;
            }

            controller.runOneRound();
            refreshAll();

            if (controller.isFinished()) {
                runOneStepButton.setDisable(true);
            }
        } catch (Exception ex) {
            showError("Execution Error", ex.getMessage());
        }
    }

    public void shutdown() {
        if (controller != null) {
            controller.shutdown();
        }
    }

    private void refreshAll() {
        if (controller == null) {
            return;
        }

        List<PrgState> prgList = controller.getPrgList();
        prgStateCountField.setText(String.valueOf(prgList.size()));

        Integer previouslySelectedId = prgStateListView.getSelectionModel().getSelectedItem();
        List<Integer> ids = prgList.stream().map(PrgState::getId).toList();
        prgStateListView.setItems(FXCollections.observableArrayList(ids));

        if (!prgList.isEmpty()) {
            PrgState anchor = prgList.getFirst();
            refreshSharedTables(anchor);

            Integer targetId = (previouslySelectedId != null && ids.contains(previouslySelectedId))
                    ? previouslySelectedId
                    : ids.getFirst();
            prgStateListView.getSelectionModel().select(targetId);
            refreshSelectedProgramState(targetId);
        } else {
            heapTableView.setItems(FXCollections.observableArrayList());
            outListView.setItems(FXCollections.observableArrayList());
            fileTableListView.setItems(FXCollections.observableArrayList());
            symTableView.setItems(FXCollections.observableArrayList());
            exeStackListView.setItems(FXCollections.observableArrayList());
        }

        runOneStepButton.setDisable(controller.isFinished() || prgList.isEmpty());
    }

    private void refreshSharedTables(PrgState state) {
        Map<Integer, IValue> heapMap = state.getHeap().getContent();
        List<HeapEntry> heapEntries = heapMap.entrySet().stream()
                .map(e -> new HeapEntry(e.getKey(), String.valueOf(e.getValue())))
                .toList();
        heapTableView.setItems(FXCollections.observableArrayList(heapEntries));

        List<String> outItems = state.getOut().toList().stream()
                .map(String::valueOf)
                .toList();
        outListView.setItems(FXCollections.observableArrayList(outItems));

        List<String> fileItems = state.getFileTable().toMap().keySet().stream()
                .map(String::valueOf)
                .toList();
        fileTableListView.setItems(FXCollections.observableArrayList(fileItems));
    }

    private void refreshSelectedProgramState(int id) {
        if (controller == null) {
            return;
        }

        PrgState selected = controller.getPrgList().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);

        if (selected == null) {
            symTableView.setItems(FXCollections.observableArrayList());
            exeStackListView.setItems(FXCollections.observableArrayList());
            return;
        }

        List<SymEntry> symEntries = selected.getSymTable().toMap().entrySet().stream()
                .map(e -> new SymEntry(e.getKey(), String.valueOf(e.getValue())))
                .toList();
        symTableView.setItems(FXCollections.observableArrayList(symEntries));

        List<String> stackItems = selected.getExeStack().toList().stream()
                .map(String::valueOf)
                .toList();
        exeStackListView.setItems(FXCollections.observableArrayList(stackItems));
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "Unexpected error" : message);
        alert.showAndWait();
    }
}
