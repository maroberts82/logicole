package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.FederalSupplyClass;

import javax.enterprise.context.Dependent;

@Dependent
public class FederalSupplyClassDao extends BaseAssetDao<FederalSupplyClass> {
    private static final String COLLECTION_NAME = "FederalSupplyClass";
    private static final boolean ALLOW_DELETE = false;

    public FederalSupplyClassDao() {
        super(FederalSupplyClass.class, COLLECTION_NAME, ALLOW_DELETE);
    }
}
