package logicole.servers.realproperty.dao.staging;

import logicole.common.datamodels.realproperty.staging.StagingInstallation;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingInstallationDao extends BaseLookUpDataDao<StagingInstallation> {

    private static final String COLLECTION_NAME = "StagingInstallation";

    public StagingInstallationDao() {
        super(StagingInstallation.class, COLLECTION_NAME);
    }

    public List<StagingInstallation> getStagingInstallationsByCode(String code) {
        Query<StagingInstallation> query = this.getQuery();
        query.field("installationCode").equal(code);
        return query.asList();
    }
}
