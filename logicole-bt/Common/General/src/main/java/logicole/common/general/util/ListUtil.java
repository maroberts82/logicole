package logicole.common.general.util;

import logicole.common.general.immutability.ImmutableArrayList;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

@ApplicationScoped
public class ListUtil {

    public static <T> T getObjectFromList(int index, List<T> dataList) {
        T returnObj = null;
        if (!isEmpty(dataList)) {
            returnObj = dataList.get(index);
        }
        return returnObj;
    }

    public static boolean isEmpty(ImmutableArrayList<?> list) {
        return (list == null || list.isEmpty());
    }

    public static boolean isEmpty(List<?> list) {
        return (list == null || list.isEmpty());
    }

    public static String[] listOfStringsToArray(List<String> listOfItems) {
        String[] retVal;
        if (isEmpty(listOfItems)) {
            retVal = new String[0];
        } else {
            retVal = listOfItems.toArray(new String[listOfItems.size()]);
        }
        return retVal;
    }

    /* Items in the list T are expected to have a generated equals and
        hashcode. The equals should only consider the index/unique field(s)
        while the hash should contain all fields.
     */
    public <T> List<T> getUpdatedItems(
            List<T> list1,
            List<T> list2) {

        List<T> toUpdate = new ArrayList<>();

        if (list1 != null && list2 != null) {
            for (T list2Item : list2) {
                int index = list1.indexOf(list2Item);
                if (index >= 0) {
                    T list1Item = list1.get(index);
                    if (list1Item.hashCode() != list2Item.hashCode()) {
                        toUpdate.add(list2Item);
                    }
                }
            }
        }
        return toUpdate;
    }

    public <T> List<T> updateItems(List<T> originalList,
                                   List<T> itemsToUpdate) {

        if (itemsToUpdate != null && !itemsToUpdate.isEmpty()) {
            if (originalList != null && itemsToUpdate != null) {
                for (T perm : itemsToUpdate) {
                    int index = originalList.indexOf(perm);
                    originalList.set(index, perm);
                }
            }
        }
        return originalList;
    }

    public <T> List<T> subtractList(
            List<T> removeFrom,
            List<T> items) {

        List<T> removeRoles;
        if (removeFrom != null && items != null) {
            removeRoles = new ArrayList<>(removeFrom);
            List<T> itemRoles = new ArrayList<>(items);

            removeRoles.removeAll(itemRoles);
        } else {
            removeRoles = new ArrayList<>();
        }
        return removeRoles;

    }

    public <T> List<T> merge(List<T> original,
                             List<T> changedList) {

        List<T> itemsToUpdate = getUpdatedItems(original,
                changedList);

        original = updateItems(original, itemsToUpdate);

        List<T> itemsToAdd = subtractList(
                changedList,
                original);

        original.addAll(itemsToAdd);

        List<T> itemsToRemove = subtractList(
                original,
                changedList);

        original.removeAll(itemsToRemove);

        return original;
    }

    public boolean doesListContainValue(List<String> listA, List<String> listB) {
        for (String s : listA)
            for (String ss : listB)
                if (s.contains(ss)) return true;
        return false;
    }

    public ArrayList<String> commaDelimitedToList(String stringVal) {
        List<String> stringList = Arrays.asList(stringVal.split("\\s*,\\s*"));
        ArrayList<String> arryList = new ArrayList<>(stringList.size());
        arryList.addAll(stringList);
        return arryList;
    }

    public List<String> removeBlankValuesFromStringList(List<String> list) {
        List<String> newList = null;
        if (list != null) {
            newList = new ArrayList<>();
            for (String entry : list) {
                if (!StringUtil.isBlankOrNull(entry)) {
                    newList.add(entry);
                }
            }
        }
        return newList;
    }

    public <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = (ConcurrentHashMap.newKeySet());
        return t -> seen.add(keyExtractor.apply(t));
    }

    public boolean isNullOrEmpty(List<String> list) {
        return list == null || list.isEmpty();
    }

    public boolean areListsEqual(List list1, List list2) {
        Collections.sort(list1);
        Collections.sort(list2);
        return list1.equals(list2);
    }

    public String toCsv(List<String> list) {
        return String.join(",", list);
    }

}
