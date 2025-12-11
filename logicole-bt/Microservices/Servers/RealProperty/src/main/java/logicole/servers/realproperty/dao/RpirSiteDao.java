package logicole.servers.realproperty.dao;

import logicole.common.datamodels.realproperty.RpirSite;

import javax.enterprise.context.Dependent;

@Dependent
public class RpirSiteDao extends BaseRealPropertyDao<RpirSite> {
    
    private static final String COLLECTION_NAME = "RpirSite";
    
    public RpirSiteDao() { super(RpirSite.class, COLLECTION_NAME, true); }
    
}
