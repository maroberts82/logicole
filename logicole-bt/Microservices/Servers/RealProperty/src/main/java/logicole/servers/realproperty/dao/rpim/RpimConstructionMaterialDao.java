package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimConstructionMaterial;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimConstructionMaterialDao extends BaseLookUpDataDao<RpimConstructionMaterial> {

    private static final String COLLECTION_NAME = "RpimConstructionMaterial";
    private static final boolean ALLOW_DELETE = true;

    public RpimConstructionMaterialDao() {
        super(RpimConstructionMaterial.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimConstructionMaterial findByCode(String code) {

        Query<RpimConstructionMaterial> query = getQuery();
        query.field("code").equal(code);
        RpimConstructionMaterial rpimConstructionMaterialDO = query.get();

        return rpimConstructionMaterialDO;
    }
}
