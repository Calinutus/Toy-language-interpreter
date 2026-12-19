package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunOneRoundTest {

    private Controller controllerFor(IStmt program, String logFile) throws Exception {
        Path logPath = Path.of("build", "test-logs", logFile);
        if (logPath.getParent() != null) {
            Files.createDirectories(logPath.getParent());
        }

        PrgState initialState = PrgState.of(program);
        Repository repo = new Repository(initialState, logPath.toString());
        return new Controller(repo, false);
    }

    private IStmt forkExample() {
        return Examples.all().stream()
                .filter(stmt -> containsFork(stmt) || stmt.toString().toLowerCase().contains("fork"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No fork example found in Examples.all()"));
    }

    private boolean containsFork(IStmt stmt) {
        if (stmt instanceof ForkStmt) {
            return true;
        }
        return stmt.toString().contains("fork(");
    }

    @Test
    void stackToListIsTopFirst() {
        MyStack<Integer> stack = new MyStack<>();
        stack.push(1);
        stack.push(2);

        assertEquals(List.of(2, 1), stack.toList());
    }

    @Test
    void forkCreatesASecondProgramStateAcrossRounds() throws Exception {
        Controller controller = controllerFor(forkExample(), "fork-round-test.txt");
        int maxStates = 0;

        try {
            while (controller.runOneRound()) {
                maxStates = Math.max(maxStates, controller.getPrgList().size());
            }
        } finally {
            controller.shutdown();
        }

        assertTrue(maxStates >= 2, "Expected fork to create at least 2 PrgStates, got " + maxStates);
        assertTrue(controller.isFinished());
    }

    @Test
    void roundByRoundExecutesForkProgramToCompletion() throws Exception {
        Controller controller = controllerFor(forkExample(), "output-round-test.txt");
        int rounds = 0;

        try {
            while (controller.runOneRound()) {
                rounds++;
            }
        } finally {
            controller.shutdown();
        }

        List<String> actualOutput = controller.getPrgList()
                .getFirst()
                .getOut()
                .toList()
                .stream()
                .map(Object::toString)
                .toList();

        assertTrue(rounds > 0);
        assertFalse(actualOutput.isEmpty());
        assertTrue(controller.isFinished());
    }

    @Test
    void finishedProgramDoesNotExecuteAgain() throws Exception {
        IStmt firstProgram = Examples.all().getFirst();
        Controller controller = controllerFor(firstProgram, "finished-round-test.txt");

        try {
            while (controller.runOneRound()) {
            }
            assertFalse(controller.runOneRound());
            assertTrue(controller.isFinished());
        } finally {
            controller.shutdown();
        }
    }
}
