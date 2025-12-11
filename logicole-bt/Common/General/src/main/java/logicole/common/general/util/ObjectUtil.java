package logicole.common.general.util;

import javax.enterprise.context.ApplicationScoped;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;

@ApplicationScoped
public class ObjectUtil {

    public static Object[] getObjectFieldValues(Object object) {
        return Arrays.stream(object.getClass().getDeclaredFields())
                .sorted(Comparator.comparing(Field::getName))
                .map(field -> {
                    try {
                        return field.get(object);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("Failed to get enumeration field value", e);
                    }})
                .toArray();
    }

    public static <T> T[] combineArrays(T[] array1, T[] array2) {
        T[] result = Arrays.copyOf(array1, array1.length + array2.length);
        System.arraycopy(array2, 0, result, array1.length, array2.length);
        return result;
    }

}