package logicole.common.general.immutability;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ImmutableArrayList<T> implements IImmutableList<T>, Iterable<T>{
    private final ArrayList<T> list = new ArrayList<T>();

    public ImmutableArrayList() {
    }

    public ImmutableArrayList(List<T> regularList){

        list.addAll(regularList);
    }

    public ImmutableArrayList(ImmutableArrayList<T> originalList){
        list.addAll(originalList.list);
    }


    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return list.contains(o);
    }

    @Override
    public Iterator iterator() {
        return list.iterator();
    }

    @Override
    public Object[] toArray() {
        return list.toArray();
    }

    @Override
    public T get(int index) {
        return list.get(index);
    }

    @Override
    public int indexOf(Object o) {
        return list.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return list.lastIndexOf(0);
    }

    @Override
    public ListIterator listIterator() {
        return list.listIterator();
    }

    @Override
    public ListIterator listIterator(int index) {
        return list.listIterator(index);
    }

    @Override
    public IImmutableList subList(int fromIndex, int toIndex) {
        List<T> newList = list.subList(fromIndex, toIndex);
        return new ImmutableArrayList(newList);
    }

    @Override
    public boolean containsAll(Collection c) {
        return list.containsAll(c);
    }

    @Override
    public Object[] toArray(Object[] a) {
        return list.toArray(a);
    }

    public List<T> asList() {
        return new ArrayList<>(list);
    }
}
