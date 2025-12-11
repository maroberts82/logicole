package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.RoleOfCare;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RoleOfCareDao extends BaseAssemblageDao<RoleOfCare> {

    private static final String COLLECTION_NAME = "RoleOfCare";

    private static final String DESCRIPTION = "description";
    private static final String PRIORITY_ID = "_id";
    private static final String ROLE = "role";
    private static final String ISAFUNIQUE = "isAfUnique";

    public RoleOfCareDao() {
        super(RoleOfCare.class, COLLECTION_NAME);
    }

    public List<RoleOfCare> getRoleOfCareOptions() {
        Query<RoleOfCare> query = getQuery();
        return query.asList();
    }
}
