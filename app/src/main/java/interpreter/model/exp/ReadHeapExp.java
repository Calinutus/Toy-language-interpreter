package interpreter.model.exp;


import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public record ReadHeapExp(IExp exp) implements  IExp{
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        IValue val = exp.eval(symTable, heap);
        if (!(val instanceof RefValue refVal)) {
            throw new MyException("ReadHeap: expression " + exp + " is not a RefValue");
        }
        int address = refVal.address();
        if(!heap.isDefined(address)) {
            throw new MyException("ReadHeap: address " + address + " is not defined in the heap");
        }
        return heap.get(address);
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (exp.typecheck(typeEnv) instanceof RefType(IType inner)) {
            return inner;
        }

        throw new TypeCheckException("the argument of " + this + " is not a reference");
    }

    @Override
    public String toString(){return "rH(" + exp + ")";}
}
