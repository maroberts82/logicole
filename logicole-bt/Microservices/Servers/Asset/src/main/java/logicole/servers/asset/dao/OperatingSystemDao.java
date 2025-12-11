package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.OperatingSystem;

import javax.enterprise.context.Dependent;

@Dependent
public class OperatingSystemDao extends BaseAssetDao<OperatingSystem> {

    private static final String COLLECTION_NAME = "OperatingSystem";
    private static final boolean ALLOW_DELETE = true;

    public OperatingSystemDao() {  super(OperatingSystem.class, COLLECTION_NAME, ALLOW_DELETE); }
}
