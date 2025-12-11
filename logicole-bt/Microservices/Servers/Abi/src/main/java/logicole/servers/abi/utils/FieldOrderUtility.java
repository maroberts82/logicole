package logicole.servers.abi.utils;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@ApplicationScoped
public class FieldOrderUtility extends BaseManager {
    public List<Field> sortFields(List<Field> fieldList) {
        Field[] fieldArray = new Field[fieldList.size()];
        fieldList.toArray(fieldArray);
        Arrays.sort(fieldArray, new Comparator<Field>() {
            @Override
            public int compare(Field f1, Field f2) {
                FieldOrder fo1 = f1.getAnnotation(FieldOrder.class);
                FieldOrder fo2 = f2.getAnnotation(FieldOrder.class);
                int returnVal;

                if ((fo1 != null) && (fo2 != null)) {
                    returnVal = fo1.fieldNumber() - fo2.fieldNumber();
                } else if ((fo1 != null) && (fo2 == null)) {
                    returnVal = -1;
                } else if ((fo1 == null) && (fo2 != null)) {
                    returnVal = 1;
                } else {
                    returnVal = f1.getName().compareTo(f2.getName());
                }
                return returnVal;
            }
        });
        List<Field> returnList = Arrays.asList(fieldArray);
        return returnList;
    }

    public List<Field> removeFields(List<Field> fieldList) {
        List<Field> newFieldList = new ArrayList<>();
        for (Field field : fieldList) {
            String fieldName = field.getName();
            switch (fieldName) {
                case "_metadata":
                    break;
                case "modifiedMillis":
                    break;
                case "refHash":
                    break;
                case "modifiedDate":
                    break;
                case "_isDeleted":
                    break;
                case "_id":
                    break;
                default:
                    newFieldList.add(field);
            }
        }
        return newFieldList;
    }
}
