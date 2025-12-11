package logicole.servers.realproperty.dao.staging;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.staging.StagingFacilityPermit;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingFacilityPermitDao extends BaseRealPropertyDao<StagingFacilityPermit> {
    private static final String COLLECTION_NAME = "StagingFacilityPermit";
    private static final boolean ALLOW_DELETE = true;

    public StagingFacilityPermitDao() {
        super(StagingFacilityPermit.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<StagingFacilityPermit> findByFacility(Facility facility) {
        Query<StagingFacilityPermit> query = getQuery();
        query.field("siteDodaac").equal(facility.siteDodaac);
        query.field("dmlssFacilitySerial").equal(facility.dmlssFacilitySerial.toString());
        return query.asList();
    }

    public DeleteResult deleteManyByDodaacFacility(String dodaac, String facilitySerial) {
        Query<StagingFacilityPermit> query = getQuery();
        query.field("siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }
}