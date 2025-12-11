package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ConstructionTypeDao extends BaseLookUpDataDao<ConstructionType> {

    private static final String COLLECTION_NAME = "ConstructionType";
    private static final boolean ALLOW_DELETE = true;

    public ConstructionTypeDao() {
        super(ConstructionType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public ConstructionType findByType(String code) {

        Query<ConstructionType> query = getQuery();
        query.field("code").equal(code);
        ConstructionType constructionType = query.get();

        return constructionType;
    }
}
