package logicole.gateway.services.spacemanagement.cobie;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.ClientErrorException;

import logicole.apis.space.ICOBieBackgroundRequestMicroserviceApi;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.datamodels.space.cobie.staging.COBieExportEmailWrapper;
import logicole.common.datamodels.space.cobie.staging.COBieFileExport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieImportEmailWrapper;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.spacemanagement.COBieService;
import logicole.gateway.services.system.NotificationService;
import logicole.gateway.services.user.UserService;

@ApplicationScoped
public class COBieBackgroundRequestService extends BaseGatewayService<ICOBieBackgroundRequestMicroserviceApi> {
    @Inject
    private UserService userService;
    @Inject
    private COBieService cobieService;
    @Inject
    private COBieContactService cobieContactService;
    @Inject
    private COBieAttributeService cobieAttributeService;
    @Inject
    private COBieEquipmentService cobieEquipmentService;
    @Inject
    private COBieFloorService cobieFloorService;
    @Inject
    private COBieSpaceService cobieSpaceService;
    @Inject
    private COBieZoneService cobieZoneService;

    @Inject
    private FileManagerAdminService fileManagerAdminService;

    @Inject
    private NotificationService notificationService;

    public COBieBackgroundRequestService() {
        super("COBieBackgroundRequest");
    }

    public void processImportRequest(String cobieFileImportId) {
        File importFile = null;
        COBieImportEmailWrapper emailWrapper = new COBieImportEmailWrapper();
        try {
            String tempDirectory = System.getProperty("java.io.tmpdir");
            microservice.updateCOBieImportStatus(cobieFileImportId, "Processing.");
            COBieFileImport cobieFileImport = microservice.getCobieFileImportById(cobieFileImportId);
            String profileId = cobieFileImport.fileRef.uploadedBy;
            UserProfile messageRecipient = userService.getUserProfileById(profileId);
            emailWrapper.uploadedByUserEmail = messageRecipient.email;
            emailWrapper.uploadedByUserName = String.format("%s %s", messageRecipient.firstName,
                    messageRecipient.lastName);
            emailWrapper.uploadedDateTime = cobieFileImport.fileRef.uploadDateTime;
            emailWrapper.uploadedFileName = cobieFileImport.fileRef.uploadedFileName;

            byte[] fileContents = fileManagerAdminService
                    .getFileContentsAsPrimitiveByte(cobieFileImport.fileRef.fileId);
            importFile = writeTempImportFile(cobieFileImport.fileRef.uploadedFileName, tempDirectory, fileContents);

            microservice.processImportFile(importFile.getAbsolutePath(), cobieFileImportId);
            microservice.updateCOBieImportStatus(cobieFileImportId, "Processing complete.");
            emailWrapper.notificationType = ENotificationType.IMPORT_COBIE_FILE_SUCCEEDED;
            sendEmailNotification(cobieFileImportId, emailWrapper);
        } catch (ApplicationException | ClientErrorException | IOException ex) {
            microservice.updateCOBieImportStatus(cobieFileImportId, "Processing Failed.");
            String message = "ERROR in processImportRequest: " + ex.getMessage();
            emailWrapper.notificationType = ENotificationType.IMPORT_COBIE_FILE_FAILED;
            sendEmailNotification(cobieFileImportId, emailWrapper);
            logger.error("ERROR in processImportRequest");
            logger.error(ex);
            throw new ApplicationException(message, ex);
        }
    }

    public void processExportRequest(String cobieFileExportDataId) {
        COBieFileExportData cobieFileExportData = cobieService.getCOBieFileExportDataById(cobieFileExportDataId);
        String cobieFileExportId = cobieFileExportData.cobieFileExportId;
        COBieExportEmailWrapper emailWrapper = new COBieExportEmailWrapper();
        try {
            microservice.updateCOBieExportStatus(cobieFileExportData.cobieFileExportId, "Processing.");
            microservice.processExportRequest(cobieFileExportDataId);
            storeCOBieExportFile(cobieFileExportId);
            cobieService.deleteCOBieFileExportDataRecordById(cobieFileExportDataId);
            COBieFileExport cobieFileExport = microservice.getCobieFileExportById(cobieFileExportId);
            String profileId = cobieFileExport.exportedBy;
            UserProfile messageRecipient = userService.getUserProfileById(profileId);
            emailWrapper.requestedByUserEmail = messageRecipient.email;
            emailWrapper.requestedByUserName = String.format("%s %s", messageRecipient.firstName,
                    messageRecipient.lastName);
            emailWrapper.createdDateTime = cobieFileExport.fileRef.uploadDateTime;
            emailWrapper.exportFileName = cobieFileExport.fileRef.uploadedFileName;

            emailWrapper.notificationType = ENotificationType.EXPORT_COBIE_FILE_SUCCEEDED;
            microservice.updateCOBieExportStatus(cobieFileExportId, "Processing complete.");
            sendEmailNotification(cobieFileExportId, emailWrapper);
        } catch (ApplicationException | ClientErrorException | IOException ex) {
            microservice.updateCOBieExportStatus(cobieFileExportId, "Processing Failed.");
            String message = "ERROR in processExportRequest: " + ex.getMessage();
            emailWrapper.notificationType = ENotificationType.EXPORT_COBIE_FILE_FAILED;
            sendEmailNotification(cobieFileExportId, emailWrapper);
            logger.error("ERROR in processExportRequest");
            logger.error(ex);
            throw new ApplicationException(message, ex);
        }
    }

    public COBieImportStatus addCOBieImportInformationMessage(String cobieFileImportId, String message) {
        return microservice.addCOBieImportInformationMessage(cobieFileImportId, message);
    }

    public COBieFileExport getCobieFileExportById(String cobieFileExportId) {
        return microservice.getCobieFileExportById(cobieFileExportId);
    }

    public COBieExportStatus updateCOBieExportStatus(String cobieFileExportId, String message) {
        return microservice.updateCOBieExportStatus(cobieFileExportId, message);
    }

    public COBieExportStatus addCOBieExportInformationMessage(String cobieFileExportId, String message) {
        return microservice.addCOBieExportInformationMessage(cobieFileExportId, message);
    }

    public COBieExportStatus addCOBieExportWarningMessage(String cobieFileExportId, String message) {
        return microservice.addCOBieExportWarningMessage(cobieFileExportId, message);
    }

    public COBieExportStatus addCOBieExportErrorMessage(String cobieFileExportId, String message) {
        return microservice.addCOBieExportErrorMessage(cobieFileExportId, message);
    }

    public void updateExportFileRef(String cobieFileExportId, FileRef fileRef) {
        microservice.updateExportFileRef(cobieFileExportId, fileRef);
    }

    public COBieProcessDataRequest getCOBieProcessDataRequestById(String cobieProcessDataRequestId) {
        return microservice.getCOBieProcessDataRequestById(cobieProcessDataRequestId);
    }

    public COBieProcessDataRequest addCOBieProcessDataRequestInformationMessage(String cobieProcessDataRequestId, String message) {
        return microservice.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId, message);
    }

    public COBieProcessDataRequest addCOBieProcessDataRequestErrorMessage(String cobieProcessDataRequestId,
            String message) {
        return microservice.addCOBieProcessDataRequestErrorMessage(cobieProcessDataRequestId, message);
    }

    public COBieProcessDataRequest addCOBieProcessDataRequestDiagnosticMessage(String cobieProcessDataRequestId,
            String message) {
        return microservice.addCOBieProcessDataRequestDiagnosticMessage(cobieProcessDataRequestId, message);
    }

    public void processCOBieContacts(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieContactService.processCOBieContactImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void processCOBieFloors(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieFloorService.processCOBieFloorImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void processCOBieSpaces(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieSpaceService.processCOBieSpaceImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void processCOBieZones(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieZoneService.processCOBieZoneImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void processCOBieEquipment(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieEquipmentService.processCOBieEquipmentImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.cobieEquipmentImportIdsList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void processCOBieAttributes(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieAttributeService.processCOBieAttributeImports(cobieProcessDataRequestId,
                cobieProcessDataRequest.idList, cobieProcessDataRequest.capacityUnits, cobieProcessDataRequest.specificationUnits);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieContacts(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieContactService.deleteCOBieContactImports(cobieProcessDataRequestId,
            cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieFloors(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieFloorService.deleteCOBieFloorImports(cobieProcessDataRequestId, cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieSpaces(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieSpaceService.deleteCOBieSpaceImports(cobieProcessDataRequestId,
            cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieZones(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieZoneService.deleteCOBieZoneImports(cobieProcessDataRequestId,
            cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieEquipment(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieEquipmentService.deleteCOBieEquipmentImports(cobieProcessDataRequestId,
            cobieProcessDataRequest.cobieEquipmentImportIdsList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void deleteCOBieAttributes(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieAttributeService.deleteCOBieAttributes(cobieProcessDataRequestId,
            cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void findDuplicateCOBieFloors(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieFloorService.findDuplicateCOBieFloors(cobieProcessDataRequestId, cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void findDuplicateCOBieSpaces(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieSpaceService.findDuplicateCOBieSpaces(cobieProcessDataRequestId, cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void findDuplicateCOBieZones(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieZoneService.findDuplicateCOBieZones(cobieProcessDataRequestId, cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void findDuplicateCOBieEquipment(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieEquipmentService.findDuplicateCOBieEquipment(cobieProcessDataRequestId, cobieProcessDataRequest.cobieEquipmentImportIdsList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    public void findDuplicateCOBieAttributes(String cobieProcessDataRequestId) {
        COBieProcessDataRequest cobieProcessDataRequest = updateRequestForProcessing(cobieProcessDataRequestId);
        cobieAttributeService.findDuplicateCOBieAttributes(cobieProcessDataRequestId, cobieProcessDataRequest.idList);
        microservice.deleteRequest(cobieProcessDataRequestId);
    }

    protected File writeTempImportFile(String uploadedFileName, String tempDirectory, byte[] fileContents)
            throws IOException {

        uploadedFileName = uploadedFileName.replace("/", "-").replace("\\", "-");
        File file = File.createTempFile(uploadedFileName + ".", ".tmp", new File(tempDirectory));

        try (OutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(fileContents);
            outputStream.flush();
        }
        return file;
    }

    protected void sendEmailNotification(String cobieFileImportId, COBieImportEmailWrapper emailWrapper) {
        try {
            EmailMessage msg = microservice.getImportEmailNotification(emailWrapper);
            notificationService.sendEmail(msg);
        } catch (IOException ioe) {
            microservice.addCOBieImportErrorMessage(cobieFileImportId, "Could not send notification email.");
        }
    }

    protected void sendEmailNotification(String cobieFileExportId, COBieExportEmailWrapper emailWrapper) {
        try {
            EmailMessage msg = microservice.getExportEmailNotification(emailWrapper);
            notificationService.sendEmail(msg);
        } catch (IOException ioe) {
            microservice.addCOBieExportErrorMessage(cobieFileExportId, "Could not send notification email.");
        }
    }

    protected void storeCOBieExportFile(String cobieFileExportId) throws IOException {
        COBieFileExport cobieFileExport = microservice.getCobieFileExportById(cobieFileExportId);
        UserProfile userProfile = userService.getUserProfileById(cobieFileExport.exportedBy);
        File exportFile = new File(cobieFileExport.exportFileName);
        byte[] bytesArray = new byte[(int) exportFile.length()];
        try (FileInputStream fileInputStream = new FileInputStream(exportFile)) {
            int bytesRead = fileInputStream.read(bytesArray);
            if (bytesRead == -1) {
                throw new IOException("An error occurred reading the input stream for COBie Export File");
            }
        }
        microservice.addCOBieExportInformationMessage(cobieFileExportId, "Uploading export file to File Manager.");
        FileManager uploadedFile = fileManagerAdminService.uploadManaged(bytesArray, exportFile.getName());
        microservice.addCOBieExportInformationMessage(cobieFileExportId, "File uploaded successfully.");

        FileRef fileRef = new FileRef();
        fileRef.uploadedByName = userProfile.firstName + " " + userProfile.lastName;
        fileRef.uploadedBy = userProfile.getId();
        fileRef.id = uploadedFile.getId();
        fileRef.filePath = uploadedFile.filePath;
        fileRef.fileId = uploadedFile.getId();
        fileRef.fileSize = uploadedFile.fileSize;
        fileRef.uploadedFileName = uploadedFile.uploadedFileName;
        fileRef.uploadDateTime = uploadedFile.uploadDateTime;

        microservice.addCOBieExportInformationMessage(cobieFileExportId,
                "Updating file reference on File Export request.");
        microservice.updateExportFileRef(cobieFileExportId, fileRef);

        Files.delete(Path.of(cobieFileExport.exportFileName));
        File f = new File(cobieFileExport.exportFileName);
        microservice.updateExportFileName(cobieFileExportId, f.getName());
    }

    protected COBieProcessDataRequest updateRequestForProcessing(String cobieProcessDataRequestId) {
        return microservice.updateStatus(cobieProcessDataRequestId, "Processing request.");
    }

}
