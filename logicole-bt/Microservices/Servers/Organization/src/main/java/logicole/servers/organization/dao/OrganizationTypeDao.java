package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.Objects;

@Dependent
public class OrganizationTypeDao extends BaseOrganizationDao<OrganizationType> {

    private static final String COLLECTION_NAME = "NodeType";

    private static final String DEV_TYPE_ID = "59c92bfb67c093f90b2f1159";
    private static final String ROOT_TYPE_ID = "58efd64244c0a5e103d6f38a";


    private static final String LEVEL = "level";


    public OrganizationTypeDao() {
        super(OrganizationType.class, COLLECTION_NAME, OrganizationTypeRef.class);
    }


    public OrganizationType findByName(String name) {

        Query<OrganizationType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }

    public OrganizationType findNextLevel(int level) {
        List<OrganizationType> list;
        Query<OrganizationType> query = getQuery();
        query.field(LEVEL).greaterThan(level);
        query.order(LEVEL);
        list = query.asList();
        return list != null ? list.get(0) : null;
    }

    public List<OrganizationType> getLevelsBelow(String id, boolean realPropertyTypes) {
        OrganizationType type = findById(id);
        Query<OrganizationType> query = getQuery();
        query.field(LEVEL).greaterThan(type.level);
        query.field(LEVEL).lessThan(999);
        if (!realPropertyTypes) {
            query.field("name").regexMatchIgnoreCase("^(?!Real Property).+");
        } else {
            query.field("name").startsWithIgnoreCase("Real Property");
        }
        query.order(LEVEL);
        return query.asList();
    }



    public List<OrganizationType> getAllNonRootOrganizationTypes() {
        Query<OrganizationType> query = getQuery();
        query.field("_id").notEqual(new ObjectId(DEV_TYPE_ID));
        query.field("_id").notEqual(new ObjectId(ROOT_TYPE_ID));
        query.order(LEVEL);
        return query.asList();
    }

    public List<OrganizationType> getAllButDevOrganizationTypes() {
        Query<OrganizationType> query = getQuery();
        query.field("_id").notEqual(new ObjectId(DEV_TYPE_ID));
        query.order(LEVEL);
        return query.asList();
    }

    public boolean isRootOrDevNodeType(String typeId) {
        Query<OrganizationType> query = getQuery();
        query.field("_id").equal(new ObjectId(typeId));
        query.field(LEVEL).lessThanOrEqual(0);
        return (Objects.nonNull(query.get()));
    }

    public List<OrganizationType> getAllOrderedTypes() {
        Query<OrganizationType> query = getQuery();
        query.order(LEVEL);
        return query.asList();

    }

}
