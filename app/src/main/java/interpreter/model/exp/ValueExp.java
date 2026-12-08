package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record ValueExp(IValue val) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable , IHeap heap) throws ExpressionException {
        return val;
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv){
        return val.getType();
    }



    @Override
    public String toString() {
        return val.toString();
    }
}