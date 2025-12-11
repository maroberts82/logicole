package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.SoftwareCompany;

import javax.enterprise.context.Dependent;

@Dependent
public class SoftwareCompanyDao extends BaseAssetDao<SoftwareCompany> {

    private static final String COLLECTION_NAME = "SoftwareCompany";
    private static final boolean ALLOW_DELETE = true;

    public SoftwareCompanyDao() {  super(SoftwareCompany.class, COLLECTION_NAME, ALLOW_DELETE); }

}
