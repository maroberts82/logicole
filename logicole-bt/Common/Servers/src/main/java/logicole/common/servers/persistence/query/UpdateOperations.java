package logicole.common.servers.persistence.query;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import org.bson.conversions.Bson;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class UpdateOperations<T> {

    private static BigDecimal NEGATIVE_ONE = new BigDecimal(-1);
    private DBObject opList = new BasicDBObject();
    private List<String> affectedFields = new ArrayList<>();

    public UpdateOperations dec(String s) {
        addOperation("$inc", s, -1);
        return this;
    }

    public UpdateOperations dec(String s, int number) {
        addOperation("$inc", s, number * -1);
        return this;
    }

    public UpdateOperations dec(String s, BigDecimal number) {
        addOperation("$inc", s, number.multiply(NEGATIVE_ONE));
        return this;
    }

    //    public UpdateOperations disableValidation() {
    //       return this;
    //    }
    //
    //    public UpdateOperations enableValidation() {
    //       return this;
    //    }

    public UpdateOperations inc(String s) {
        addOperation("$inc", s, 1);
        return this;
    }

    public UpdateOperations inc(String s, int number) {
        addOperation("$inc", s, number);
        return this;
    }

    public UpdateOperations inc(String s, BigDecimal number) {
        addOperation("$inc", s, number);
        return this;
    }

    //    public UpdateOperations isolated() {
    //       return this;
    //    }
    //
    public boolean isIsolated() {
        return false;
    }

    //    public UpdateOperations max(String s, Number number) {
    //       return this;
    //    }
    //
    //    public UpdateOperations min(String s, Number number) {
    //       return this;
    //    }

    //    public UpdateOperations push(String s, Object o) {
    //       return this;
    //    }
    //
    //    public UpdateOperations removeAll(String s, Object o) {
    //       return this;
    //    }
    //
    //
    //    public UpdateOperations removeFirst(String s) {
    //       return this;
    //    }
    //
    //
    //    public UpdateOperations removeLast(String s) {
    //       return this;
    //    }

    public UpdateOperations set(String s, Object o) {
        addOperation("$set", s, o);
        return this;
    }

    //    public UpdateOperations setOnInsert(String s, Object o) {
    //       return this;
    //    }

    public UpdateOperations unset(String s) {
        addOperation("$unset", s, "");
        return this;
    }

    //    public UpdateOperations removeAll(String s, List list) {
    //       return this;
    //    }
    //
    //    public UpdateOperations push(String s, List list) {
    //       return this;
    //    }
    //
    //    public UpdateOperations addToSet(String s, List list) {
    //       return this;
    //    }
    //
    //    public UpdateOperations addAll(String s, List list, boolean b) {
    //       return this;
    //    }

    public UpdateOperations push(String s, Object o) {
        addOperation("$push", s, o);
        return this;
    }

    public UpdateOperations pushMany(String s, List objectList) {
        // adds multiple items/objects to an array
        BasicDBObject o = new BasicDBObject("$each", objectList);
        return this.push(s, o);
    }

    public UpdateOperations pull(String s, Object o) {
        addOperation("$pull", s, o);
        return this;
    }

    public Bson getOperations() {
        return (Bson) opList;
    }

    private void addOperation(String operator, String s, Object o) {
        affectedFields.add(s);
        if (opList.containsField(operator)) {
            BasicDBObject updateObj = (BasicDBObject)opList.get(operator);
            updateObj.append(s, o);
        } else {
            opList.put(operator, new BasicDBObject(s, o));
        }
    }

    public List<String> getAffectedFields() {
        return affectedFields;
    }
}