package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.SoftwareNomenclature;

import javax.enterprise.context.Dependent;

@Dependent
public class SoftwareNomenclatureDao extends BaseAssetDao<SoftwareNomenclature> {

    private static final String COLLECTION_NAME = "SoftwareNomenclature";
    private static final boolean ALLOW_DELETE = true;

    public SoftwareNomenclatureDao() {
        super(SoftwareNomenclature.class, COLLECTION_NAME, ALLOW_DELETE);
    }
}
