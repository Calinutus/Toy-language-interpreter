package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();

        if (!symTable.isDefined(varName))
            throw new StatementException("readFile: variable " + varName + " is not defined");
        if (!symTable.lookup(varName).getType().equals(new IntType()))
            throw new StatementException("readFile: variable " + varName + " is not of type int");
        if (!(exp.eval(symTable , state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("readFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(fileName))
            throw new StatementException("readFile: file " + fileName + " is not open in FileTable");

        BufferedReader reader = fileTable.lookup(fileName);

        try {
            String line = reader.readLine();
            int intVal;
            if (line == null) {
                intVal = 0;
            } else {
                try {
                    intVal = Integer.parseInt(line.strip());
                } catch (NumberFormatException e) {
                    throw new StatementException("readFile: invalid number format in file " + fileName + ": " + e.getMessage());
                }
            }
            symTable.put(varName, new IntValue(intVal));
        } catch (IOException e) {
            throw new StatementException("readFile: error reading from file " + fileName + ": " + e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!typeEnv.isDefined(varName)){
            throw new TypeCheckException("readFile: variable " + varName + " is not declared");
        }
        IType typeExp = exp.typecheck(typeEnv);
        if (!typeExp.equals(new StringType())) {
            throw new TypeCheckException("readFile: file path expression is not a string");
        }

        IType typeVar = typeEnv.lookup(varName);
        if (!typeVar.equals(new IntType())) {
            throw new TypeCheckException("readFile: variable " + varName + " is not an integer");
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}