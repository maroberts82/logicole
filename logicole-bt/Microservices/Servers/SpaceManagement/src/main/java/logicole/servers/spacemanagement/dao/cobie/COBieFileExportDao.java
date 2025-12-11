package logicole.servers.spacemanagement.dao.cobie;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class COBieFileExportDao extends BaseSpaceDao<COBieFileExport> {
    private static final String COLLECTION_NAME = "COBieFileExport";

    public COBieFileExportDao() {
        super(COBieFileExport.class, COLLECTION_NAME, true);
    }

    public COBieFileExport updateStatus(String cobieFileExportId, String newStatus) {
        return findAndUpdateField(cobieFileExportId, "processingStatus", newStatus);
    }

    public COBieFileExport addInformationMessage(String cobieFileExportId, String message) {
        return findAndAppendToList(cobieFileExportId, "information", message);
    }

    public COBieFileExport addWarningMessage(String cobieFileExportId, String message) {
        return findAndAppendToList(cobieFileExportId, "warnings", message);
    }

    public COBieFileExport addErrorMessage(String cobieFileExportId, String message) {
        return findAndAppendToList(cobieFileExportId, "errors", message);
    }

    public COBieFileExport addDiagnosticMessage(String cobieFileExportId, String message) {
        return findAndAppendToList(cobieFileExportId, "diagnostics", message);
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {

        String refId = organizationRef.getId();

        Query<COBieFileExport> query = getQuery();
        query.field("managedByNodeRef.id").equal(refId);

        UpdateOperations<COBieFileExport> operations = getDatabaseOperation();
        operations.set("managedByNodeRef", organizationRef);

        return this.update(query, operations);
    }
}
