package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimSite;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimSiteDao extends BaseRealPropertyDao<RpimSite> {
    private static final String COLLECTION_NAME = "RpimSite";

    public RpimSiteDao() {
        super(RpimSite.class, COLLECTION_NAME);
    }

    public RpimSite findByRpSiteId(String siteUid) throws ApplicationException {
        RpimSite retVal = null;

        Query<RpimSite> query = getQuery();
        query.field("realPropertySiteUniqueIdentifier").equal(siteUid);

        List<RpimSite> rpimSiteList = query.asList();
        if(rpimSiteList == null || rpimSiteList.size() > 1){
            throw new ApplicationException("No rows or too many rows");
        }

        if (!rpimSiteList.isEmpty()) {
            retVal = rpimSiteList.get(0);
        }

        return retVal;
    }

}
