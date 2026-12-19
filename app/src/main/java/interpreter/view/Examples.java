package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.util.List;

public class Examples {
    public static List<IStmt> all() {
        return List.of(
                EX1, EX2, EX3, EX4, EX5, EX6,
                EX7, EX8, EX9, EX10, EX11,
                EX12, EX13, EX14, EX15, EX16, EX17, EX18
        );
    }

    // Ex1: int v; v = 2; print(v)
    public static final IStmt EX1 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("v"))
            )
    );

    // Ex2: int a; int b; a = 2 + 3 * 5; b = a + 1; print(b)
    public static final IStmt EX2 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ArithExp(
                                    ArithOp.ADD,
                                    new ValueExp(new IntValue(2)),
                                    new ArithExp(
                                            ArithOp.MUL,
                                            new ValueExp(new IntValue(3)),
                                            new ValueExp(new IntValue(5))
                                    )
                            )),
                            new CompStmt(
                                    new AssignStmt("b", new ArithExp(
                                            ArithOp.ADD,
                                            new VarExp("a"),
                                            new ValueExp(new IntValue(1))
                                    )),
                                    new PrintStmt(new VarExp("b"))
                            )
                    )
            )
    );

    // Ex3: bool a; int v; a = true; (if a then v = 2 else v = 3); print(v)
    public static final IStmt EX3 = new CompStmt(
            new VarDeclStmt("a", new BoolType()),
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new BoolValue(true))),
                            new CompStmt(
                                    new IfStmt(
                                            new VarExp("a"),
                                            new AssignStmt("v", new ValueExp(new IntValue(2))),
                                            new AssignStmt("v", new ValueExp(new IntValue(3)))
                                    ),
                                    new PrintStmt(new VarExp("v"))
                            )
                    )
            )
    );

    // Ex4: File operations example
    public static IStmt fileExample(String fileName) {
        return new CompStmt(new VarDeclStmt("varf", new StringType()),
                new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue(fileName))),
                        new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))))))))));
    }
    public static final IStmt EX4 = fileExample("test.in");

    // Ex5: int a; int b; a = 5; b = 7; if a < b then print(a) else print(b)
    public static final IStmt EX5 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a", new ValueExp(new IntValue(5))),
                            new CompStmt(
                                    new AssignStmt("b", new ValueExp(new IntValue(7))),
                                    new IfStmt(
                                            new RelationalExp(Relop.LT, new VarExp("a"), new VarExp("b")),
                                            new PrintStmt(new VarExp("a")),
                                            new PrintStmt(new VarExp("b"))
                                    )
                            )
                    )
            )
    );

    // Ex6: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(v); print(a)[cite: 1]
    public static final IStmt EX6 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new PrintStmt(new VarExp("a"))
                                    )
                            )
                    )
            )
    );

    // Ex7: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(rH(v)); print(rH(rH(a)) + 5)[cite: 1]
    public static final IStmt EX7 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                            new PrintStmt(new ArithExp(
                                                    ArithOp.ADD,
                                                    new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                    new ValueExp(new IntValue(5))
                                            ))
                                    )
                            )
                    )
            )
    );

    // Ex8: Ref int v; new(v, 20); print(rH(v)); wH(v, 30); print(rH(v) + 5)[cite: 1]
    public static final IStmt EX8 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                            new CompStmt(
                                    new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                    new PrintStmt(new ArithExp(
                                            ArithOp.ADD,
                                            new ReadHeapExp(new VarExp("v")),
                                            new ValueExp(new IntValue(5))
                                    ))
                            )
                    )
            )
    );

    // Ex9: Ref int v; new(v, 20); Ref Ref int a; new(a, v); new(v, 30); print(rH(rH(a)))[cite: 1]
    public static final IStmt EX9 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v", new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new NewStmt("v", new ValueExp(new IntValue(30))),
                                            new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a"))))
                                    )
                            )
                    )
            )
    );

    // Ex10: int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)[cite: 1]
    public static final IStmt EX10 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v", new ValueExp(new IntValue(4))),
                    new CompStmt(
                            new WhileStmt(
                                    new RelationalExp(Relop.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new AssignStmt("v", new ArithExp(
                                                    ArithOp.SUB,
                                                    new VarExp("v"),
                                                    new ValueExp(new IntValue(1))
                                            ))
                                    )
                            ),
                            new PrintStmt(new VarExp("v"))
                    )
            )
    );

    public static final IStmt EX11 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new VarDeclStmt("a", new RefType(new IntType())),
                    new CompStmt(
                            new AssignStmt("v", new ValueExp(new IntValue(10))),
                            new CompStmt(
                                    new NewStmt("a", new ValueExp(new IntValue(22))),
                                    new CompStmt(
                                            new ForkStmt(
                                                    new CompStmt(
                                                            new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                                            new CompStmt(
                                                                    new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                                    new CompStmt(
                                                                            new PrintStmt(new VarExp("v")),
                                                                            new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                                    )
                                                            )
                                                    )
                                            ),
                                            new CompStmt(
                                                    new PrintStmt(new VarExp("v")),
                                                    new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                            )
                                    )
                            )
                    )
            )
    );

    // EX12: int v; v = true
    public static final IStmt EX12 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new AssignStmt("v", new ValueExp(new BoolValue(true)))
    );

    // EX13: Ref int a; new(a, true)
    public static final IStmt EX13 = new CompStmt(
            new VarDeclStmt("a", new RefType(new IntType())),
            new NewStmt("a", new ValueExp(new BoolValue(true)))
    );

    // EX14: int v; while (v) print(v)
    public static final IStmt EX14 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new WhileStmt(
                    new VarExp("v"),
                    new PrintStmt(new VarExp("v"))
            )
    );

    // EX15: int v; print(rH(v))
    public static final IStmt EX15 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new PrintStmt(new ReadHeapExp(new VarExp("v")))
    );

    // EX16: bool c; c = true; (if c then int x else int x); print(x)
    public static final IStmt EX16 = new CompStmt(
            new VarDeclStmt("c", new BoolType()),
            new CompStmt(
                    new AssignStmt("c", new ValueExp(new BoolValue(true))),
                    new CompStmt(
                            new IfStmt(
                                    new VarExp("c"),
                                    new VarDeclStmt("x", new IntType()),
                                    new VarDeclStmt("x", new IntType())
                            ),
                            new PrintStmt(new VarExp("x"))
                    )
            )
    );

    // EX17: int v; fork(int w); print(w)
    public static final IStmt EX17 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new ForkStmt(new VarDeclStmt("w", new IntType())),
                    new PrintStmt(new VarExp("w"))
            )
    );

    // EX18: int v; (if (v < 1) then print(v) else print(true + 1))
    public static final IStmt EX18 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new IfStmt(
                    new RelationalExp(Relop.LT, new VarExp("v"), new ValueExp(new IntValue(1))),
                    new PrintStmt(new VarExp("v")),
                    new PrintStmt(new ArithExp(
                            ArithOp.ADD,
                            new ValueExp(new BoolValue(true)),
                            new ValueExp(new IntValue(1))
                    ))
            )
    );
}