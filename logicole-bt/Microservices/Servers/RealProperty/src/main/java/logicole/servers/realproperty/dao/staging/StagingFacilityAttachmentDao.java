package logicole.servers.realproperty.dao.staging;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAttachment;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StagingFacilityAttachmentDao extends BaseLookUpDataDao<StagingFacilityAttachment> {
    private static final String COLLECTION_NAME = "StagingFacilityAttachment";
    private static final boolean ALLOW_DELETE = true;
    public StagingFacilityAttachmentDao() {
        super(StagingFacilityAttachment.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<StagingFacilityAttachment> findByFacility(String siteDodaac, String dmlssFacilitySerial){
        Query<StagingFacilityAttachment> query = getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssFacilitySerial").equal(dmlssFacilitySerial);
        return query.asList();
    }

    public List<StagingFacilityAttachment> findByRpsuid(String rpsuid){
        Query<StagingFacilityAttachment> query = getQuery();
        query.field("rpsuid").equal(rpsuid);
        return query.asList();
    }

    public DeleteResult deleteManyByDodaac(String dodaac, String dmlssSerial) {
        Query<StagingFacilityAttachment> query = getQuery();
        query.field("siteDodaac").equal(dodaac);
        query.field("dmlssFacilitySerial").equal(dmlssSerial);

        return forceDeleteMany(query.getFilter());
    }
}