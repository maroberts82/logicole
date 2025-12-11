package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimInstallationOperationalStatus;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimInstallationOperationalStatusDao extends BaseLookUpDataDao<RpimInstallationOperationalStatus> {

    private static final String COLLECTION_NAME = "RpimInstallationOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public RpimInstallationOperationalStatusDao() {
        super(RpimInstallationOperationalStatus.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimInstallationOperationalStatus findByCode(String code) {

        Query<RpimInstallationOperationalStatus> query = getQuery();
        query.field("code").equal(code);
        RpimInstallationOperationalStatus rpiminstallationOperationalStatus = query.get();

        return rpiminstallationOperationalStatus;
    }
}
