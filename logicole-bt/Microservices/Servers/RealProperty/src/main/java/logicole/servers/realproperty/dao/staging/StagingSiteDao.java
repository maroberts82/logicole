package logicole.servers.realproperty.dao.staging;

import logicole.common.datamodels.realproperty.staging.StagingSite;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingSiteDao extends BaseLookUpDataDao<StagingSite> {

    private static final String COLLECTION_NAME = "StagingSite";

    public StagingSiteDao() {
        super(StagingSite.class, COLLECTION_NAME);
    }

    public List<StagingSite> getStagingSitesByUid(String uid) {
        Query<StagingSite> query = this.getQuery();
        query.field("rpsuid").equal(uid);
        return query.asList();
    }
}
