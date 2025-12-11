package logicole.servers.realproperty.dao;

import logicole.common.datamodels.realproperty.RpirInstallation;

import javax.enterprise.context.Dependent;

@Dependent
public class RpirInstallationDao extends BaseRealPropertyDao<RpirInstallation> {
    
    private static final String COLLECTION_NAME = "RpirInstallation";
    
    public RpirInstallationDao() { super(RpirInstallation.class, COLLECTION_NAME, true); }
    
}
