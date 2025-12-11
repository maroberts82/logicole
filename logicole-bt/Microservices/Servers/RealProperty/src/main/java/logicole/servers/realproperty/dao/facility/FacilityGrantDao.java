package logicole.servers.realproperty.dao.facility;

import logicole.common.datamodels.realproperty.facility.FacilityGrant;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FacilityGrantDao extends BaseRealPropertyDao<FacilityGrant> {

    private static final String COLLECTION_NAME = "FacilityGrant";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityGrantDao() {
        super(FacilityGrant.class, COLLECTION_NAME);
    }

    public List<FacilityGrant> getFacilityGrantsByFacilityId(String facilityId) {
        Query<FacilityGrant> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }
}
