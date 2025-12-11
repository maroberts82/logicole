package logicole.servers.realproperty.dao.staging;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingFacilityDao extends BaseLookUpDataDao<StagingFacility> {

    private static final String COLLECTION_NAME = "StagingFacility";
    private static final boolean ALLOW_DELETE = true;

    public StagingFacilityDao() {
        super(StagingFacility.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<StagingFacility> findByRpsuid(String rpsuid) {
        Query<StagingFacility> query = getQuery();
        query.field("rpsuid").equal(rpsuid);
        return query.asList();
    }

    public DeleteResult deleteManyByDodaacFacility(String dodaac, String facilitySerial) {
        Query<StagingFacility> query = getQuery();
        query.field("siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

}