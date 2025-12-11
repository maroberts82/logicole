package logicole.common.servers.persistence.query;

import com.mongodb.BasicDBObject;
import com.mongodb.client.model.Filters;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.servers.persistence.EFilterOperator;
import org.bson.BSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Constraint {

    private List<Constraint> constraints = new ArrayList<>();
    private String fieldName = null;
    private EFilterOperator filterOperator = null;
    private boolean isApplyNot = false;
    private Object value;
    private Pattern pattern;

    String getFieldName() {
        return fieldName;
    }

    EFilterOperator getFilterOperator() {
        return filterOperator;
    }

    boolean getIsApplyNot() {
        return isApplyNot;
    }

    Object getValue() {
        return value;
    }

    Pattern getPattern() {
        return pattern;
    }

    public Constraint(String fieldName) {
        this.fieldName = fieldName;
    }

    public Constraint(String searchString, EFilterOperator filterOperator) {
        this.value = searchString;
        this.filterOperator = filterOperator;
    }

    public Constraint(List<Constraint> constraints, EFilterOperator filterOperator) {
        if (filterOperator == null || !(filterOperator == EFilterOperator.AND || filterOperator == EFilterOperator.OR)) {
            throw new FatalProcessingException("Filter operator must be And or Or for a list of Constraints");
        }
        this.constraints = constraints;
        this.filterOperator = filterOperator;
    }

    public void append(Constraint constraint) {
        constraints.add(constraint);
    }

    BasicDBObject getCriteria() {
        BasicDBObject criteria = new BasicDBObject();
        if (fieldName == null) {
            switch (filterOperator) {
                case AND:
                    List<BSONObject> addList = new ArrayList<>();
                    for (Constraint constraint : constraints) {
                        BSONObject newAnd = constraint.getCriteria();
                        addList.add(newAnd);
                    }
                    criteria = QueryOperation.and(addList);
                    break;
                case OR:
                    List<BSONObject> orList = new ArrayList<>();
                    for (Constraint constraint : constraints) {
                        BSONObject newOr = constraint.getCriteria();
                        orList.add(newOr);
                    }
                    criteria = QueryOperation.or(orList);
                    break;
            }
        } else {
            criteria = new BasicDBObject();
            switch (filterOperator) {
                case EQUAL:
                    if (isApplyNot) {
                        if (pattern == null) {
                            criteria.append(getFieldName(), QueryOperation.neq(getValue()));
                        } else {
                            criteria.append(getFieldName(), getPattern());
                        }
                    } else {
                        if (pattern == null) {
                            criteria.append(getFieldName(), QueryOperation.eq(getValue()));
                        } else {
                            criteria.append(getFieldName(), getPattern());
                        }
                    }
                    break;
                case EXISTS:
                    if (isApplyNot) {
                        criteria.append(getFieldName(), QueryOperation.exists(false));
                    } else {
                        criteria.append(getFieldName(), QueryOperation.exists(true));
                    }
                    break;
                case GREATER_THAN:
                    criteria.append(getFieldName(), QueryOperation.greaterThan(getValue()));
                    break;
                case GREATER_THAN_OR_EQUAL:
                    criteria.append(getFieldName(), QueryOperation.greaterThanOrEq(getValue()));
                    break;
                case LESS_THAN_OR_EQUAL:
                    criteria.append(getFieldName(), QueryOperation.lessThanOrEq(getValue()));
                    break;
                case LESS_THAN:
                    criteria.append(getFieldName(), QueryOperation.lessThan(getValue()));
                    break;
                case IN:
                    criteria.append(getFieldName(), QueryOperation.in(getValue()));
                    break;
                case HAS_NONE_OF:
                    criteria.append(getFieldName(), QueryOperation.hasNoneOf(getValue()));
                    break;
                case TEXT:
                    criteria.append("$text", Filters.text(getValue().toString()));
                case EMPTY:
                    criteria.append(getFieldName(), QueryOperation.isEmpty());
            }
        }
        return criteria;
    }

    public Constraint contains(final String token) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(Pattern.quote(token));
        return this;
    }

    public Constraint containsIgnoreCase(final String token) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(Pattern.quote(token));
        return this;
    }

    public Constraint exists() {
        this.filterOperator = EFilterOperator.EXISTS;
        this.isApplyNot = false;
        return this;
    }

    public Constraint doesNotExist() {
        this.filterOperator = EFilterOperator.EXISTS;
        this.isApplyNot = true;
        return this;
    }

    public Constraint equal(Object o) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.value = o;
        return this;
    }

    public Constraint regexMatch(String o) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(o);
        return this;
    }

    public Constraint regexMatchIgnoreCase(String o) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(o, Pattern.CASE_INSENSITIVE);
        return this;
    }

    public Constraint equalIgnoreCase(final String token) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile("^" + Pattern.quote(token) + "$", Pattern.CASE_INSENSITIVE);
        return this;
    }

    public Constraint greaterThan(Object o) {
        this.filterOperator = EFilterOperator.GREATER_THAN;
        this.value = o;
        return this;
    }

    public Constraint greaterThanOrEq(Object o) {
        this.filterOperator = EFilterOperator.GREATER_THAN_OR_EQUAL;
        this.value = o;
        return this;
    }

    public Constraint lessThan(Object o) {
        this.filterOperator = EFilterOperator.LESS_THAN;
        this.value = o;
        return this;
    }

    public Constraint lessThanOrEqual(Object o) {
        this.filterOperator = EFilterOperator.LESS_THAN_OR_EQUAL;
        this.value = o;
        return this;
    }

    public Constraint notEqual(Object o) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.value = o;
        this.isApplyNot = true;
        return this;
    }

    public Constraint notEqualIgnoreCase(String o) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile("^" + Pattern.quote(o) + "$", Pattern.CASE_INSENSITIVE);
        this.isApplyNot = true;
        return this;
    }

    public Constraint in(Iterable iterable) {
        this.filterOperator = EFilterOperator.IN;
        this.value = iterable;
        return this;
    }

    public Constraint hasAnyOf(Iterable iterable) {
        return in(iterable);
    }

    public Constraint hasNoneOf(Iterable iterable) {
        this.filterOperator = EFilterOperator.HAS_NONE_OF;
        this.value = iterable;
        return this;
    }

    public Constraint startsWith(String prefix) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.value = Pattern.compile("^" + Pattern.quote(prefix));
        return this;
    }

    public Constraint startsWithIgnoreCase(String prefix) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile("^" + Pattern.quote(prefix), 2);
        return this;
    }

    public Constraint endsWith(String suffix) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(Pattern.quote(suffix) + "$");
        return this;
    }

    public Constraint endsWithIgnoreCase(String suffix) {
        this.filterOperator = EFilterOperator.EQUAL;
        this.pattern = Pattern.compile(Pattern.quote(suffix) + "$", Pattern.CASE_INSENSITIVE);
        return this;
    }

    public Constraint isEmpty() {
        this.filterOperator = EFilterOperator.EMPTY;
        return this;
    }
}
