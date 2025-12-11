package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.SiteOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.installation.SiteOperationalStatusRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class SiteOperationalStatusDao extends BaseLookUpDataDao<SiteOperationalStatus> {

    private static final String COLLECTION_NAME = "SiteOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public SiteOperationalStatusDao() {
        super(SiteOperationalStatus.class, COLLECTION_NAME, SiteOperationalStatusRef.class, ALLOW_DELETE);
    }

    public SiteOperationalStatus findByCode(String code) {

        Query<SiteOperationalStatus> query = getQuery();
        query.field("code").equal(code);
        SiteOperationalStatus siteOperationalStatus = query.get();

        return siteOperationalStatus;
    }
}
