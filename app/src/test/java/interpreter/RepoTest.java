package interpreter;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepoTest {

    @TempDir
    Path dir;

    @Test
    void testInitialPrgList() {
        PrgState initialState = PrgState.of(new NopStmt());
        IRepository repo = new Repository(initialState, dir.resolve("log1.txt").toString());

        List<PrgState> list = repo.getPrgList();
        assertEquals(1, list.size());
        assertEquals(initialState, list.get(0));
    }

    @Test
    void testSetPrgListAndDefensiveCopy() {
        PrgState initialState = PrgState.of(new NopStmt());
        IRepository repo = new Repository(initialState, dir.resolve("log2.txt").toString());

        PrgState secondState = PrgState.of(new NopStmt());
        List<PrgState> updated = new ArrayList<>();
        updated.add(initialState);
        updated.add(secondState);

        repo.setPrgList(updated);
        updated.clear();

        assertEquals(2, repo.getPrgList().size());
        assertEquals(initialState, repo.getPrgList().get(0));
        assertEquals(secondState, repo.getPrgList().get(1));
    }
}