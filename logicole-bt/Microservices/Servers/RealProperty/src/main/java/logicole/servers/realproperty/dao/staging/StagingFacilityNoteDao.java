package logicole.servers.realproperty.dao.staging;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.realproperty.staging.StagingFacilityNote;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingFacilityNoteDao extends BaseLookUpDataDao<StagingFacilityNote> {
    private static final String COLLECTION_NAME = "StagingFacilityNote";
    private static final boolean ALLOW_DELETE = true;
    public StagingFacilityNoteDao() {
        super(StagingFacilityNote.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<StagingFacilityNote> findByFacility(String siteDodaac, String dmlssFacilitySerial){
        Query<StagingFacilityNote> query = getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssFacilitySerial").equal(dmlssFacilitySerial);
        return query.asList();
    }

    public List<StagingFacilityNote> findByRpsuid(String rpsuid){
        Query<StagingFacilityNote> query = getQuery();
        query.field("rpsuid").equal(rpsuid);
        return query.asList();
    }

    public DeleteResult deleteManyByDodaacFacility(String dodaac, String facilitySerial) {
        Query<StagingFacilityNote> query = getQuery();
        query.field("siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }
}