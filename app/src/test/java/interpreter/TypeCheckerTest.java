package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {

    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    @Test
    void testExpressionTypes() throws MyException {
        IDictionary<String, IType> env = emptyEnv();
        env.put("x", new IntType());
        env.put("b", new BoolType());
        env.put("s", new StringType());
        env.put("r", new RefType(new IntType()));

        assertEquals(new IntType(), new ValueExp(new IntValue(10)).typecheck(env));
        assertEquals(new BoolType(), new ValueExp(new BoolValue(true)).typecheck(env));
        assertEquals(new StringType(), new ValueExp(new StringValue("abc")).typecheck(env));

        assertEquals(new IntType(), new VarExp("x").typecheck(env));
        assertEquals(new BoolType(), new VarExp("b").typecheck(env));
        assertEquals(new RefType(new IntType()), new VarExp("r").typecheck(env));

        assertEquals(new IntType(), new ArithExp(ArithOp.ADD, new VarExp("x"), new ValueExp(new IntValue(2))).typecheck(env));
        assertEquals(new BoolType(), new LogicExp(LogicOp.AND, new VarExp("b"), new ValueExp(new BoolValue(false))).typecheck(env));
        assertEquals(new BoolType(), new RelationalExp(Relop.LT, new VarExp("x"), new ValueExp(new IntValue(5))).typecheck(env));
        assertEquals(new IntType(), new ReadHeapExp(new VarExp("r")).typecheck(env));
    }

    @Test
    void testExpressionErrors() throws MyException {
        IDictionary<String, IType> env = emptyEnv();
        env.put("x", new IntType());
        env.put("b", new BoolType());

        assertThrows(TypeCheckException.class, () -> new VarExp("missing").typecheck(env));

        assertThrows(TypeCheckException.class, () ->
                new ArithExp(ArithOp.ADD, new VarExp("b"), new ValueExp(new IntValue(1))).typecheck(env));
        assertThrows(TypeCheckException.class, () ->
                new ArithExp(ArithOp.SUB, new VarExp("x"), new VarExp("b")).typecheck(env));

        assertThrows(TypeCheckException.class, () ->
                new LogicExp(LogicOp.AND, new VarExp("x"), new VarExp("b")).typecheck(env));
        assertThrows(TypeCheckException.class, () ->
                new LogicExp(LogicOp.OR, new VarExp("b"), new VarExp("x")).typecheck(env));

        assertThrows(TypeCheckException.class, () ->
                new RelationalExp(Relop.EQ, new VarExp("b"), new ValueExp(new IntValue(1))).typecheck(env));
        assertThrows(TypeCheckException.class, () ->
                new RelationalExp(Relop.GT, new VarExp("x"), new VarExp("b")).typecheck(env));

        assertThrows(TypeCheckException.class, () ->
                new ReadHeapExp(new VarExp("x")).typecheck(env));
    }

    @Test
    void testDeclarationsAndAssignments() throws MyException {
        IDictionary<String, IType> env = emptyEnv();
        IDictionary<String, IType> afterDecl = new VarDeclStmt("v", new IntType()).typecheck(env);
        assertTrue(afterDecl.isDefined("v"));
        assertEquals(new IntType(), afterDecl.lookup("v"));

        IStmt duplicateDecl = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new VarDeclStmt("v", new BoolType())
        );
        assertThrows(TypeCheckException.class, () -> duplicateDecl.typecheck(emptyEnv()));

        IStmt wrongAssign = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> wrongAssign.typecheck(emptyEnv()));

        IStmt undeclaredAssign = new AssignStmt("v", new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> undeclaredAssign.typecheck(emptyEnv()));
    }

    @Test
    void testScopeIsolationInIfWhileAndFork() {
        IStmt ifScope = new CompStmt(
                new VarDeclStmt("c", new BoolType()),
                new CompStmt(
                        new IfStmt(
                                new VarExp("c"),
                                new VarDeclStmt("x", new IntType()),
                                new VarDeclStmt("x", new IntType())
                        ),
                        new PrintStmt(new VarExp("x"))
                )
        );
        assertThrows(TypeCheckException.class, () -> ifScope.typecheck(emptyEnv()));

        IStmt whileScope = new CompStmt(
                new WhileStmt(
                        new ValueExp(new BoolValue(false)),
                        new VarDeclStmt("x", new IntType())
                ),
                new PrintStmt(new VarExp("x"))
        );
        assertThrows(TypeCheckException.class, () -> whileScope.typecheck(emptyEnv()));

        IStmt forkScope = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new ForkStmt(new VarDeclStmt("w", new IntType())),
                        new PrintStmt(new VarExp("w"))
                )
        );
        assertThrows(TypeCheckException.class, () -> forkScope.typecheck(emptyEnv()));
    }

    @Test
    void testHeapAndFileErrors() {
        IStmt newWrongType = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> newWrongType.typecheck(emptyEnv()));

        IStmt writeHeapWrongType = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new WriteHeapStmt("a", new ValueExp(new BoolValue(true)))
        );
        assertThrows(TypeCheckException.class, () -> writeHeapWrongType.typecheck(emptyEnv()));

        IStmt openNonString = new OpenRFileStmt(new ValueExp(new IntValue(42)));
        assertThrows(TypeCheckException.class, () -> openNonString.typecheck(emptyEnv()));

        IStmt closeNonString = new CloseRFileStmt(new ValueExp(new BoolValue(false)));
        assertThrows(TypeCheckException.class, () -> closeNonString.typecheck(emptyEnv()));

        IStmt readIntoNonInt = new CompStmt(
                new VarDeclStmt("s", new StringType()),
                new ReadFileStmt(new ValueExp(new StringValue("test.in")), "s")
        );
        assertThrows(TypeCheckException.class, () -> readIntoNonInt.typecheck(emptyEnv()));

        IStmt readNonStringPath = new CompStmt(
                new VarDeclStmt("n", new IntType()),
                new ReadFileStmt(new ValueExp(new IntValue(1)), "n")
        );
        assertThrows(TypeCheckException.class, () -> readNonStringPath.typecheck(emptyEnv()));
    }

    @Test
    void testAllExamples() throws MyException {
        List<IStmt> wellTyped = List.of(
                Examples.EX1,
                Examples.EX2,
                Examples.EX3,
                Examples.EX4,
                Examples.EX5,
                Examples.EX6,
                Examples.EX7,
                Examples.EX8,
                Examples.EX9,
                Examples.EX10,
                Examples.EX11
        );
        for (IStmt program : wellTyped) {
            program.typecheck(emptyEnv());
        }

        List<IStmt> illTyped = List.of(
                Examples.EX12,
                Examples.EX13,
                Examples.EX14,
                Examples.EX15,
                Examples.EX16,
                Examples.EX17,
                Examples.EX18
        );
        for (IStmt program : illTyped) {
            assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
        }
    }
}