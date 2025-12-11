package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatusRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class InstallationOperationalStatusDao extends BaseLookUpDataDao<InstallationOperationalStatus> {

    private static final String COLLECTION_NAME = "InstallationOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public InstallationOperationalStatusDao() {
        super(InstallationOperationalStatus.class, COLLECTION_NAME, InstallationOperationalStatusRef.class, ALLOW_DELETE);
    }

    public InstallationOperationalStatus findByCode(String code) {

        Query<InstallationOperationalStatus> query = getQuery();
        query.field("code").equal(code);
        InstallationOperationalStatus installationOperationalStatus = query.get();

        return installationOperationalStatus;
    }
}
