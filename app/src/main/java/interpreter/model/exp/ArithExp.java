package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record ArithExp(ArithOp op, IExp left, IExp right) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable , IHeap heap) throws MyException {
        IValue v1 = left.eval(symTable , heap);
        if (!v1.getType().equals(new IntType()))
            throw new ExpressionException("first operand is not an integer");
        IValue v2 = right.eval(symTable , heap);
        if (!v2.getType().equals(new IntType()))
            throw new ExpressionException("second operand is not an integer");

        IntValue i1 = (IntValue) v1;
        IntValue i2 = (IntValue) v2;
        int n1 = i1.val();
        int n2 = i2.val();

        return switch (op) {
            case ADD -> new IntValue(n1 + n2);
            case SUB -> new IntValue(n1 - n2);
            case MUL -> new IntValue(n1 * n2);
            case DIV -> {
                if (n2 == 0) throw new ExpressionException("division by zero");
                yield new IntValue(n1 / n2);
            }
        };
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typecheck(typeEnv);
        IType t2 = right.typecheck(typeEnv);

        if(!t1.equals(new IntType())){
            throw new TypeCheckException("first operand of " + this + " is not an integer");
        }

        if(!t2.equals(new IntType())){
            throw new TypeCheckException("second operand of " + this + " is not an integer");
        }
        return new IntType();
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}