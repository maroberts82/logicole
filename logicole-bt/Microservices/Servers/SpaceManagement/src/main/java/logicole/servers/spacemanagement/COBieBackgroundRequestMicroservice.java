package logicole.servers.spacemanagement;

import java.io.IOException;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import logicole.apis.space.ICOBieBackgroundRequestMicroserviceApi;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.datamodels.space.cobie.staging.COBieExportEmailWrapper;
import logicole.common.datamodels.space.cobie.staging.COBieFileExport;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieImportEmailWrapper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.business.COBieImportManager;
import logicole.servers.spacemanagement.business.COBieProcessDataManager;

@ApplicationScoped
public class COBieBackgroundRequestMicroservice extends Microservice implements ICOBieBackgroundRequestMicroserviceApi {

    @Inject
    private COBieImportManager cobieImportManager;
    @Inject
    private COBieExportManager cobieExportManager;
    @Inject
    private COBieProcessDataManager cobieProcessDataManager;

    public COBieBackgroundRequestMicroservice() {
        super("Space Management COBie Background Request");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = cobieImportManager;
    }

    public COBieImportStatus updateCOBieImportStatus(String cobieFileImportId, String message) {
        return cobieImportManager.updateCOBieImportStatus(cobieFileImportId, message);
    }

    @Override
    public COBieImportStatus addCOBieImportInformationMessage(String cobieFileImportId, String message) {
        return cobieImportManager.addInformationMessage(cobieFileImportId, message);
    }

    @Override
    public COBieImportStatus addCOBieImportErrorMessage(String cobieFileImportId, String message) {
        return cobieImportManager.addErrorMessage(cobieFileImportId, message);
    }

    @Override
    public COBieExportStatus updateCOBieExportStatus(String cobieFileExportId, String message) {
        return cobieExportManager.updateCOBieImportStatus(cobieFileExportId, message);
    }

    @Override
    public COBieExportStatus addCOBieExportInformationMessage(String cobieFileExportId, String message) {
        return cobieExportManager.addInformationMessage(cobieFileExportId, message);
    }

    @Override
    public COBieExportStatus addCOBieExportWarningMessage(String cobieFileExportId, String message) {
        return cobieExportManager.addWarningMessage(cobieFileExportId, message);
    }

    @Override
    public COBieExportStatus addCOBieExportErrorMessage(String cobieFileExportId, String message) {
        return cobieExportManager.addErrorMessage(cobieFileExportId, message);
    }

    @Override
    public EmailMessage getImportEmailNotification(COBieImportEmailWrapper emailWrapper) throws IOException {
        return cobieImportManager.getImportEmailNotification(emailWrapper);
    }

    @Override
    public EmailMessage getExportEmailNotification(COBieExportEmailWrapper emailWrapper) throws IOException {
        return cobieExportManager.getExportEmailNotification(emailWrapper);
    }

    @Override
    public COBieFileImport getCobieFileImportById(String cobieFileImportId) {
        return cobieImportManager.getCobiFileImportById(cobieFileImportId);
    }

    @Override
    public COBieFileExport getCobieFileExportById(String cobieFileExportId) {
        return cobieExportManager.getCobiFileExportById(cobieFileExportId);
    }

    @Override
    public boolean processImportFile(String absolutePath, String cobieFileImportId) {
        return cobieImportManager.processImportFile(absolutePath, cobieFileImportId);
    }

    @Override
    public boolean processExportRequest(String cobieFileExportDataId) {
        return cobieExportManager.processExportRequest(cobieFileExportDataId);
    }

    @Override
    public boolean updateExportFileRef(String cobieFileExportId, FileRef fileRef) {
        return cobieExportManager.updateExportFileRef(cobieFileExportId, fileRef);
    }

    @Override
    public boolean updateExportFileName(String cobieFileExportId, String name) {
        return cobieExportManager.updateExportFileName(cobieFileExportId, name);
    }

    @Override
    public COBieProcessDataRequest getCOBieProcessDataRequestById(String cobieProcessDataRequestId) {
        return cobieProcessDataManager.getCOBieProcessDataRequestById(cobieProcessDataRequestId);
    }

    @Override
    public COBieProcessDataRequest updateStatus(String cobieProcessDataRequestId, String newStatus) {
        return cobieProcessDataManager.updateStatus(cobieProcessDataRequestId, newStatus);
    }

    @Override
    public void deleteRequest(String cobieProcessDataRequestId) {
        cobieProcessDataManager.deleteRequest(cobieProcessDataRequestId);
    }

    @Override
    public COBieProcessDataRequest addCOBieProcessDataRequestInformationMessage(String cobieProcessDataRequestId, String message) {
        return cobieProcessDataManager.addInformationMessage(cobieProcessDataRequestId, message);
    }

    @Override
    public COBieProcessDataRequest addCOBieProcessDataRequestDiagnosticMessage(String cobieProcessDataRequestId,
            String message) {
        return cobieProcessDataManager.addDiagnosticMessage(cobieProcessDataRequestId, message);
    }

    @Override
    public COBieProcessDataRequest addCOBieProcessDataRequestErrorMessage(String cobieProcessDataRequestId,
            String message) {
        return cobieProcessDataManager.addCOBieProcessDataRequestErrorMessage(cobieProcessDataRequestId, message);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        cobieExportManager.processDataReferenceUpdate(dataReferenceUpdate);
        cobieImportManager.processDataReferenceUpdate(dataReferenceUpdate);
    }
}
