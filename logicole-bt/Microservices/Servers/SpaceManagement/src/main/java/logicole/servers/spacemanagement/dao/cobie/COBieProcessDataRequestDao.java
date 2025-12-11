package logicole.servers.spacemanagement.dao.cobie;

import javax.enterprise.context.Dependent;

import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

@Dependent
public class COBieProcessDataRequestDao extends BaseSpaceDao<COBieProcessDataRequest> {
    private static final String COLLECTION_NAME = "COBieProcessDataRequest";

    public COBieProcessDataRequestDao() {
        super(COBieProcessDataRequest.class, COLLECTION_NAME, true);
    }

	public COBieProcessDataRequest updateStatus(String cobieProcessDataRequestId, 
                String newStatus) {
        return findAndUpdateField(cobieProcessDataRequestId, "processingStatus", newStatus);
	}
}
