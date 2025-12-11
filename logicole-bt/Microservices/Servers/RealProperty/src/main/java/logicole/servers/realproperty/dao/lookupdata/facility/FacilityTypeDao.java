package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityType;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityTypeRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class FacilityTypeDao extends BaseLookUpDataDao<FacilityType> {

    private static final String COLLECTION_NAME = "FacilityType";
    private static final boolean ALLOW_DELETE = true;

    public FacilityTypeDao() {
        super(FacilityType.class, COLLECTION_NAME, FacilityTypeRef.class, ALLOW_DELETE);
    }

    public FacilityType findByName(String name) {
        String facilityTypeName = StringUtil.safeToLowercase(name).trim();

        Query<FacilityType> query = this.getQuery();
        query.field("name").equalIgnoreCase(facilityTypeName);
        return query.get();
    }
}
