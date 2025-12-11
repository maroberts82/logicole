package logicole.servers.spacemanagement.dao.cobie;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.space.cobie.staging.COBieFacilityImport;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class COBieFacilityImportDao extends BaseSpaceDao<COBieFacilityImport> {

    private static final String COLLECTION_NAME = "COBieFacilityImport";

    public COBieFacilityImportDao() {
        super(COBieFacilityImport.class, COLLECTION_NAME, true);
    }

    public List<COBieFacilityImport> findFacilitiesByFileImportId(String fileImportId) {
        Query<COBieFacilityImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return query.asList();
    }

    public DeleteResult deleteFacilitiesByFileImportId(String fileImportId) {
        Query<COBieFacilityImport> query = getQuery();
        query.field("cobieFileImportId").equal(fileImportId);
        return forceDeleteMany(query.getFilter());
    }
}
