package logicole.common.servers.persistence.query;

import com.mongodb.BasicDBObject;
import com.mongodb.client.model.Filters;
import org.bson.conversions.Bson;

import java.util.regex.Pattern;

public class QueryOperation {

    public static BasicDBObject and(Object and) {
        return new BasicDBObject("$and", and);
    }

    public static BasicDBObject or(Object or) {
        return new BasicDBObject("$or", or);
    }

    public static BasicDBObject exists(boolean exists) {
        return new BasicDBObject("$exists", exists);
    }

    public static BasicDBObject eq(Object value) {
        return new BasicDBObject("$eq", value);
    }

    public static BasicDBObject neq(Object value) { return new BasicDBObject("$ne", value); }

    public static BasicDBObject greaterThan(Object value) {
        return new BasicDBObject("$gt", value);
    }

    public static BasicDBObject greaterThanOrEq(Object value) {
        return new BasicDBObject("$gte", value);
    }

    public static BasicDBObject lessThanOrEq(Object value) {
        return new BasicDBObject("$lte", value);
    }

    public static BasicDBObject lessThan(Object value) {
        return new BasicDBObject("$lt", value);
    }

    public static BasicDBObject in(Object value) {
        return new BasicDBObject("$in", value);
    }

    public static BasicDBObject hasNoneOf(Object value) {
        return new BasicDBObject("$nin", value);
    }

    public static BasicDBObject regex(Object value) {
        return new BasicDBObject("$regex", Pattern.quote(value.toString()));
    }

    public static BasicDBObject isEmpty() {
        return new BasicDBObject("$size", 0);
    }
}
