package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.lookupdata.ZoneTypeRef;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class ZoneDao extends BaseSpaceDao<Zone> {

    private static final String COLLECTION_NAME = "Zone";

    private static final String NAME = "name";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String ZONE_TYPE_REF = "zoneTypeRef";
    private static final String ZONE_TYPE_REF_ID = ZONE_TYPE_REF + ".id";

    public ZoneDao() {
        super(Zone.class, COLLECTION_NAME, ZoneRef.class);
    }

    public List<Zone> findZonesByFacilityId(String facilityId) {
        Query<Zone> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public List<Zone> findZonesByFacilityIds(List<String> facilityIds) {
        Query<Zone> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        return query.asList();
    }

    public List<Zone> getZonesByIds(List<String> zoneIds) {
        Query<Zone> query = getQuery();
        List<ObjectId> zoneObjectIdList = new ArrayList();
        for (String zone : zoneIds) {
            zoneObjectIdList.add(new ObjectId(zone));
        }
        query.field("_id").in(zoneObjectIdList);
        return query.asList();
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateZoneTypeRefs(ZoneTypeRef zoneTypeRef) {
        return updateRefs(ZONE_TYPE_REF, zoneTypeRef);
    }

    public Zone findByName(String name, String facilityId, String zoneTypeId) {
        Query<Zone> query = getQuery();
        query.field(NAME).equal(name);
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(ZONE_TYPE_REF_ID).equal(zoneTypeId);
        return query.get();
    }

    public Zone getFacilityZoneByTypeId(String facilityId, String zoneTypeId) {
        Query<Zone> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(ZONE_TYPE_REF_ID).equal(zoneTypeId);
        return query.get();
    }
}
