package interpreter;

import interpreter.model.adt.*;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class PrgStateTest {

    @Test
    void testPrgStateInitialization() {
        IStack<IStmt> stack = new MyStack<>();
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IList<IValue> out = new MyList<>();
        IDictionary<StringValue, BufferedReader> fileTable = new MyDictionary<>();
        IHeap heap = new MyHeap();

        IStmt dummyStmt = new NopStmt();

        PrgState state = new PrgState(stack, symTable, out, fileTable, heap, dummyStmt);

        assertFalse(state.getExeStack().isEmpty());
        assertNotNull(state.getSymTable());
        assertNotNull(state.getOut());
        assertNotNull(state.getFileTable());
        assertNotNull(state.getHeap());
        assertEquals(dummyStmt, state.getOriginalProgram());
    }

    @Test
    void testPrgStateOfFactory() {
        IStmt dummyStmt = new NopStmt();
        PrgState state = PrgState.of(dummyStmt);

        assertFalse(state.getExeStack().isEmpty());
        assertNotNull(state.getSymTable());
        assertNotNull(state.getOut());
        assertNotNull(state.getFileTable());
        assertNotNull(state.getHeap());
        assertEquals(dummyStmt, state.getOriginalProgram());
    }
}