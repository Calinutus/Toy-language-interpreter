package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {
    private List<T> list = new ArrayList<>();

    @Override
    public synchronized void add(T elem) {
        list.add(elem);
    }

    @Override
    public synchronized T get(int index) throws ADTException {
        if (index < 0 || index >= list.size()) throw new ADTException("Index" + index + "not in the list");
        return list.get(index);
    }

    @Override
    public synchronized int size() {
        return list.size();
    }

    @Override
    public synchronized boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public synchronized List<T> toList() {
        return List.copyOf(list);
    }

    @Override
    public synchronized String toString() {
        return list.toString();
    }
}