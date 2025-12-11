package logicole.servers.spacemanagement.dao.cobie;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class COBieFileImportDao extends BaseSpaceDao<COBieFileImport> {

    private static final String COLLECTION_NAME = "COBieFileImport";

    public COBieFileImportDao() {
        super(COBieFileImport.class, COLLECTION_NAME, true);
    }

    public COBieFileImport updateStatus(String cobieFileImportId, String newStatus) {
        return findAndUpdateField(cobieFileImportId, "processingStatus", newStatus);
    }

    public COBieFileImport addInformationMessage(String cobieFileImportId, String message) {
        return findAndAppendToList(cobieFileImportId, "information", message);
    }

    public COBieFileImport addWarningMessage(String cobieFileImportId, String message) {
        return findAndAppendToList(cobieFileImportId, "warnings", message);
    }

    public COBieFileImport addErrorMessage(String cobieFileImportId, String message) {
        return findAndAppendToList(cobieFileImportId, "errors", message);
    }

    public COBieFileImport addDiagnosticMessage(String cobieFileImportId, String message) {
        return findAndAppendToList(cobieFileImportId, "diagnostics", message);
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {

        String refId = organizationRef.getId();

        Query<COBieFileImport> query = getQuery();
        query.field("managedByNodeRef.id").equal(refId);

        UpdateOperations<COBieFileImport> operations = getDatabaseOperation();
        operations.set("managedByNodeRef", organizationRef);

        return this.update(query, operations);
    }
}
