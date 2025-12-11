package logicole.servers.realproperty.dao;

import logicole.common.datamodels.realproperty.RpirAsset;

import javax.enterprise.context.Dependent;

@Dependent
public class RpirAssetDao extends BaseRealPropertyDao<RpirAsset> {
    
    private static final String COLLECTION_NAME = "RpirAsset";
    
    public RpirAssetDao() { super(RpirAsset.class, COLLECTION_NAME, true); }
    
}
