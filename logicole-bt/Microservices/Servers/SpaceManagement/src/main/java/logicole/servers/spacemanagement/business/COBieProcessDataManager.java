package logicole.servers.spacemanagement.business;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.dao.cobie.COBieProcessDataRequestDao;

@ApplicationScoped
public class COBieProcessDataManager extends BaseManager {
    @Inject
    private COBieProcessDataRequestDao cobieProcessDataRequestDao;

    public COBieProcessDataRequest addCOBieProcessDataRequest(COBieProcessDataRequest cobieProcessDataRequest) {
        return cobieProcessDataRequestDao.save(cobieProcessDataRequest);
    }

	public COBieProcessDataRequest getCOBieProcessDataRequestById(String cobieProcessDataRequestId) {
		return cobieProcessDataRequestDao.findById(cobieProcessDataRequestId);
	}

    public COBieProcessDataRequest updateStatus(String cobieProcessDataRequestId,
                            String status) {
        return cobieProcessDataRequestDao.updateStatus(cobieProcessDataRequestId,
                            status);
    }

	public void deleteRequest(String cobieProcessDataRequestId) {
        cobieProcessDataRequestDao.deleteById(cobieProcessDataRequestId);
	}

	public COBieProcessDataRequest addInformationMessage(String cobieProcessDataRequestId, String message) {
        COBieProcessDataRequest request = cobieProcessDataRequestDao.findById(cobieProcessDataRequestId);
        request.information.add(message);
        return cobieProcessDataRequestDao.save(request);
	}

	public COBieProcessDataRequest addDiagnosticMessage(String cobieProcessDataRequestId, String message) {
        COBieProcessDataRequest request = cobieProcessDataRequestDao.findById(cobieProcessDataRequestId);
        request.diagnostics.add(message);
        return cobieProcessDataRequestDao.save(request);
	}

	public COBieProcessDataRequest addCOBieProcessDataRequestErrorMessage(String cobieProcessDataRequestId,
			String message) {
        COBieProcessDataRequest request = cobieProcessDataRequestDao.findById(cobieProcessDataRequestId);
        request.errors.add(message);
        return cobieProcessDataRequestDao.save(request);
	}
}
