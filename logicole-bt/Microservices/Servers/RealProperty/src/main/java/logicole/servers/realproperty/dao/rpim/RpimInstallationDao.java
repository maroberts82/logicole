package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimInstallation;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimInstallationDao extends BaseRealPropertyDao<RpimInstallation> {
    private static final String COLLECTION_NAME = "RpimInstallation";

    public RpimInstallationDao() { super(RpimInstallation.class, COLLECTION_NAME); }

    public RpimInstallation findByRpuid(String installationCode) throws ApplicationException {
        RpimInstallation retVal = null;

        Query<RpimInstallation> query = getQuery();
        query.field("installationCode").equal(installationCode);

        List<RpimInstallation> rpimInstallationList = query.asList();
        if(rpimInstallationList == null || rpimInstallationList.size() > 1){
            throw new ApplicationException("No rows or too many rows");
        }

        if (!rpimInstallationList.isEmpty()) {
            retVal = rpimInstallationList.get(0);
        }

        return retVal;
    }

    public RpimInstallation findByInstalltionCode(String code) {
        Query<RpimInstallation> query = getQuery();
        query.field("installationCode").equal(code);
        return query.get();

    }
}
