package logicole.common.servers.persistence.query;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.mongodb.client.FindIterable;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.EFilterOperator;
import org.bson.BSONObject;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.mongodb.client.model.Projections.exclude;
import static com.mongodb.client.model.Projections.fields;
import static com.mongodb.client.model.Projections.include;
import static logicole.common.servers.persistence.query.QueryOperation.eq;
import static logicole.common.servers.persistence.query.QueryOperation.exists;

public class Query<T> {

    private List<Constraint> constraints = new ArrayList<>();
    private Map<String, Object> filters = new HashMap<>();
    private String order = null;
    private Sort[] sorts = new Sort[0];
    private BaseMongoDao dao;
    private int limit;
    private int offset;
    private Map<String, Boolean> projections = new HashMap<>();

    public Query(BaseMongoDao dao) {
        this.dao = dao;
    }

    public Constraint criteria(String s) {
        return field(s);
    }

    public Constraint field(String s) {
        Constraint constraint = new Constraint(s);
        this.constraints.add(constraint);
        return constraint;
    }

    public Query filter(String s, Object o) {
        filters.put(s, o);
        return this;
    }

    public Query project(String s, boolean b) {
        projections.put(s, b);
        return this;
    }

    public void textSearch(String searchString) {
        Constraint c = new Constraint(searchString, EFilterOperator.TEXT);
        this.constraints.add(c);
    }

    public Constraint or(Constraint... constraints) {
        List<Constraint> list = Arrays.asList(constraints);
        return or(list);
    }

    public Constraint or(List<Constraint> list) {
        removeDuplicates(list);
        Constraint fe = new Constraint(list, EFilterOperator.OR);
        this.constraints.add(fe);
        return fe;
    }

    public Constraint and(Constraint... constraints) {
        List<Constraint> list = Arrays.asList(constraints);
        return and(list);
    }

    public Constraint and(List<Constraint> list) {
        removeDuplicates(list);
        Constraint fe = new Constraint(list, EFilterOperator.AND);
        this.constraints.add(fe);
        return fe;
    }

    private void removeDuplicates(List<Constraint> constraints) {
        this.constraints.removeAll(constraints);
    }

    public Query order(String s) {
        this.order = s;
        return this;
    }

    public Query<T> order(Sort... sorts) {
        this.sorts = sorts;
        return this;
    }

    public <L> List<L> asList() {
        return asList(this.dao.getClassType());
    }

    public <C> List<C> asList(Class<C> classType) {

        Bson filter = getFilter();
        Bson sort = getSort();
        Bson projection = getProjections();
        List<C> list;

        if (offset > 0) {
            list = dao.findAllForType(filter, sort, projection, limit, offset, classType);
        } else {
            list = dao.findAllForType(filter, sort, projection, limit, classType);
        }
        return list;
    }

    Bson getProjections() {
        Bson projection = null;
        Set<Map.Entry<String, Boolean>> entries = this.projections.entrySet();
        if (!entries.isEmpty()) {
            List<String> includes = new ArrayList<>();
            List<String> excludes = new ArrayList<>();
            for (Map.Entry<String, Boolean> entry : entries) {
                if (Boolean.TRUE.equals(entry.getValue())) {
                    includes.add(entry.getKey());
                } else {
                    excludes.add(entry.getKey());
                }
            }
            projection = fields(include(includes), exclude(excludes));
        }
        return projection;
    }

    Bson getSort() {
        DBObject sort = getSorts();
        Bson bson = null;
        if (sort != null && !sort.keySet().isEmpty()) {
            bson = (Bson) sort;
        }
        return bson;
    }

    public Bson getFilter() {
        BasicDBObject queryObj = new BasicDBObject();
        applyConstraints(queryObj);
        applyFilters(queryObj);

        return queryObj;
    }

    public long count() {
        Bson filter = getFilter();
        return dao.count(filter);
    }

    public Query<T> limit(int limit) {
        this.limit = limit;
        return this;
    }

    public Query offset(int offset) {
        this.offset = offset;
        return this;
    }

    public T get() {
        Bson filter = getFilter();
        Bson sort = getSort();
        return this.get(filter, sort);
    }

    public T get(Bson filter){
        return (T) dao.find(filter).first();
    }

    public T get(Bson filter, Bson sort) {
        FindIterable findIterable = dao.find(filter);

        if (sort != null) findIterable = findIterable.sort(sort);

        return (T) findIterable.first();
    }

    public T get(Bson filter, List<String> includeProjections, List<String> excludeProjections) {
        return (T) dao.find(filter).projection(fields(include(includeProjections), fields(exclude(excludeProjections)))).first();
    }

    public <C> List<C> distinct(String fieldName, BasicDBObject dbo) {
        return distinct(fieldName, dbo, String.class);
    }

    public <C> List<C> distinct(String fieldName, Class clazz) {
        return distinct(fieldName, new BasicDBObject(), clazz);
    }

    public <C> List<C> distinct(String fieldName, BasicDBObject dbo, Class clazz) {
        return dao.distinct(clazz, fieldName, dbo);
    }

    public <C> List<C> distinct(String fieldName, Bson filter, Class clazz) {
        BasicDBObject dbo = (BasicDBObject) filter;
        return dao.distinct(clazz, fieldName, dbo);
    }

    public <C> List<C> distinctWhereExists(String fieldName, Class clazz) {
        return dao.distinctWhereExists(clazz, fieldName);
    }

    public T findFirst() {
        Bson filter = getFilter();
        return (T) dao.find(filter).first();
    }

    private void applyFilters(BasicDBObject dbObject) {
        if (!this.filters.isEmpty()) {
            for (Map.Entry<String, Object> entry : this.filters.entrySet()) {
                dbObject.append(entry.getKey(), entry.getValue());
            }
        }
    }

    private DBObject getSorts() {
        BasicDBObject sortList = null;
        if (this.order != null) {
            sortList = new BasicDBObject();
            sortList.put(this.order, 1);
        }
        if (this.sorts != null && sorts.length > 0) {
            if (sortList == null) {
                sortList = new BasicDBObject();
            }
            for (Sort sort : this.sorts) {
                sortList.put(sort.getField(), sort.getOrder());
            }
        }
        return sortList;
    }

    private void applyConstraints(DBObject queryObj) {
        List<BasicDBObject> list = new ArrayList<>();
        if (!dao.getAllowDelete()) {
            List<BasicDBObject> orList = new ArrayList<>();
            orList.add(new BasicDBObject("_metadata.isDeleted", exists(false)));
            orList.add(new BasicDBObject("_metadata.isDeleted", eq(false)));

            list.add(QueryOperation.or(orList));
        }
        for (Constraint fe : constraints) {
            list.add(fe.getCriteria());
        }

        if (!list.isEmpty()) {
            BasicDBObject and = QueryOperation.and(list);
            queryObj.putAll((BSONObject) and);
        }
    }
}
