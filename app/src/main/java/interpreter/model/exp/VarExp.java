package interpreter.model.exp;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;


public record VarExp(String key) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable , IHeap heap) throws ExpressionException {
        try {
            return symTable.lookup(key);
        } catch (ADTException e) {
            throw new ExpressionException("Variable " + key + " is not defined!");
        }
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(key)) {
            throw new TypeCheckException("variable " + key + " is not declared");
        }
        return typeEnv.lookup(key);
    }

    @Override
    public String toString() {
        return key;
    }
}