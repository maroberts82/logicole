package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterial;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterialRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ConstructionMaterialDao extends BaseLookUpDataDao<ConstructionMaterial> {

    private static final String COLLECTION_NAME = "ConstructionMaterial";
    private static final boolean ALLOW_DELETE = true;

    public ConstructionMaterialDao() {
        super(ConstructionMaterial.class, COLLECTION_NAME, ConstructionMaterialRef.class, ALLOW_DELETE);
    }

    public ConstructionMaterial findByCode(String code) {

        Query<ConstructionMaterial> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public ConstructionMaterial findByCodeIgnoreCase(String code) {

        Query<ConstructionMaterial> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
