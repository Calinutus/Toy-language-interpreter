package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        if (!symTable.isDefined(varName)) {
            throw new StatementException("wH: variable " + varName + " is not declared");
        }

        if (!(symTable.lookup(varName) instanceof RefValue refVal)) {
            throw new StatementException("wH: variable " + varName + " is not a reference");
        }

        int address = refVal.address();
        if (!heap.isDefined(address)) {
            throw new StatementException("wH: address " + address + " is not defined in the heap");
        }

        IValue evaluatedVal = exp.eval(symTable, heap);

        if (!evaluatedVal.getType().equals(refVal.locationType())) {
            throw new StatementException("wH: type " + evaluatedVal.getType() +
                    " does not match location type " + refVal.locationType());
        }

        heap.update(address, evaluatedVal);

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!typeEnv.isDefined(varName)) {
            throw new TypeCheckException("wH: variable " + varName + " is not declared");
        }

        IType typeVar =  typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);

        if (!typeVar.equals(new RefType(typeExp))) {
            throw new TypeCheckException("wH: the variable has type " + typeVar
                    + ", the expression has type " + typeExp);
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}