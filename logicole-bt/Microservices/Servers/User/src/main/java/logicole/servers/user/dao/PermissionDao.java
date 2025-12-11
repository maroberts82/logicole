package logicole.servers.user.dao;

import logicole.common.datamodels.user.*;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class PermissionDao extends BaseUserDao<Permission> {

    private static final String COLLECTION_NAME = "Permission";

    public PermissionDao() {
        super(Permission.class, COLLECTION_NAME, PermissionRef.class, true);
    }

    @Override
    public List<Permission> findAll() {
        Query<Permission> query = getQuery();
        return query.asList();
    }

    public List<Permission> findByIds(String... ids) {
        List<ObjectId> keys = new ArrayList<>();

        Query<Permission> query = getQuery();

        for (String id : ids) {
            keys.add(new ObjectId(id));
        }

        query.field("_id").hasAnyOf(keys);

        return query.asList();
    }

    public List<Permission> findByName(String name) {

        Query<Permission> query = getQuery();
        query.field("name").equal(name);

        return query.asList();
    }

    public List<Permission> findByElementId(String elementId) {

        Query<Permission> query = getQuery();
        query.criteria("elementRefs.id").equal(elementId);
        return query.asList();
    }

    public List<Permission> findByEndpointId(String endpointId) {
        Query<Permission> query = getQuery();
        query.criteria("endpointRefs.id").equal(endpointId);
        return query.asList();
    }

    public List<Permission> findByStateId(String stateId) {
        Query<Permission> query = getQuery();
        query.criteria("stateRefs.id").equal(stateId);
        return query.asList();
    }

    public List<Permission> findByReportId(String reportId) {
        Query<Permission> query = getQuery();
        query.criteria("reportRefs.id").equal(reportId);
        return query.asList();
    }

    public PermissionRef getPermissionRef(String permissionId) {
        Permission permission = findById(permissionId);
        PermissionRef ref = new PermissionRef();
        ref.id = permission.getId();
        ref.name = permission.name;
        return ref;
    }

}
