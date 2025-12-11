package logicole.common.general.immutability;

import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;

public interface IImmutableList<T> {
    int size();
    boolean isEmpty();
    boolean contains(Object o);
    Iterator<T> iterator();
    Object[] toArray();
    <T> T[] toArray(T[] a);
    boolean containsAll(Collection<?> c);
    boolean equals(Object o);
    int hashCode();
    T get(int index);
    int indexOf(Object o);
    int lastIndexOf(Object o);
    ListIterator<T> listIterator();
    ListIterator<T> listIterator(int index);
    IImmutableList<T> subList(int fromIndex, int toIndex);
}
