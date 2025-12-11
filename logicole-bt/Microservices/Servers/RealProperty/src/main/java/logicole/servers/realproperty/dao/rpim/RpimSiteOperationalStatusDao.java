package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimSiteOperationalStatus;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimSiteOperationalStatusDao extends BaseLookUpDataDao<RpimSiteOperationalStatus> {

    private static final String COLLECTION_NAME = "RpimSiteOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public RpimSiteOperationalStatusDao() {
        super(RpimSiteOperationalStatus.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimSiteOperationalStatus findByCode(String code) {

        Query<RpimSiteOperationalStatus> query = getQuery();
        query.field("code").equal(code);
        RpimSiteOperationalStatus rpimSiteOperationalStatus = query.get();

        return rpimSiteOperationalStatus;
    }
}
