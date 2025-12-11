package logicole.servers.realproperty.dao.lookupdata;

import logicole.common.datamodels.realproperty.lookupdata.facility.PermitType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class PermitTypeDao extends BaseLookUpDataDao<PermitType> {

    private static final String COLLECTION_NAME = "PermitType";

    public PermitTypeDao() {
        super(PermitType.class, COLLECTION_NAME);
    }

    public PermitType findByName(String name) {
        Query<PermitType> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }
}