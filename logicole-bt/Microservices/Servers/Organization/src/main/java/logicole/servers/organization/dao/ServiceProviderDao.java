package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.ServiceProvider;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class ServiceProviderDao extends BaseOrganizationDao<ServiceProvider> {

    private static final String COLLECTION_NAME = "ServiceProvider";

    public ServiceProviderDao() {
        super(ServiceProvider.class, COLLECTION_NAME);
    }

    public List<ServiceProvider> findAllEnabled() {
        Query<ServiceProvider> query = getQuery();
        query.field("isEnabled").equal(true);
        return query.asList();
    }

    public List<ServiceProvider> findEnabledByIds(List<String> ids) {
        List<ObjectId> keys = new ArrayList<>();
        Query<ServiceProvider> query = getQuery();

        query.field("isEnabled").equal(true);
        for (String id : ids) {
            keys.add(new ObjectId(id));
        }
        query.field("_id").hasAnyOf(keys);

        return query.asList();
    }

    public ServiceProvider findByName(String name) {
        Query<ServiceProvider> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }

    public List<ServiceProvider> getServiceProvidersByRole(String roleId) {
        Query<ServiceProvider> query = getQuery();
        query.field("consumer.roleRefs.id").equal(roleId);
        return query.asList();
    }

    public void deleteRoleRefs(RoleRef roleRef) {
        deleteArrayRefs("consumer.roleRefs", roleRef);
    }

    public void updateRoleRefs(RoleRef roleRef) {
        updateArrayRefs("consumer.roleRefs", roleRef);
    }

}
