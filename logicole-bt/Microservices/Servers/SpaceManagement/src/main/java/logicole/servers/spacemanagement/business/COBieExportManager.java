package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.cobie.COBieExportRequest;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.space.cobie.staging.COBieExportEmailWrapper;
import logicole.common.datamodels.space.cobie.staging.COBieFileExport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.cobie.COBieCellStyleLookup;
import logicole.servers.spacemanagement.business.cobie.COBieFacilitySheetProcessor;
import logicole.servers.spacemanagement.business.cobie.COBiePicklistsSheetProcessor;
import logicole.servers.spacemanagement.business.cobie.COBieSheetProcessorLookup;
import logicole.servers.spacemanagement.business.cobie.ECOBieCellStyleType;
import logicole.servers.spacemanagement.business.cobie.ICOBieSheetProcessor;
import logicole.servers.spacemanagement.business.cobie.SheetProcessorUtility;
import logicole.servers.spacemanagement.dao.cobie.COBieFileExportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileExportDataDao;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@ApplicationScoped
public class COBieExportManager extends BaseManager {

    private static final String FROM_ADDRESS = "LogiCole-AutomatedEmail@DoNotReply";

    @Inject
    private COBieFileExportDao cobieFileExportDao;
    @Inject
    private COBieFileExportDataDao cobieFileExportDataDao;
    
    @Inject
    private FileUtil fileUtil;
    @Inject
    private COBieSheetProcessorLookup cobieSheetProcessorLookup;

    public COBieExportStatus addCOBieExportRequest(COBieExportRequest cobieExportRequest) {
        String prefix = cobieExportRequest.facilityRef.facilityNumber + "_" +
                cobieExportRequest.facilityRef.name;
        prefix = prefix.replace("\\", "-").replace("/", "-");
        String extension = "";
        if (cobieExportRequest.exportTemplateOnly) {
            extension = "_TEMPLATE";
        }
        extension += ".xlsx";
        String exportFileName = fileUtil.generateTempFilename(prefix, extension,
                cobieExportRequest.tempDirectory, "_",
                EDateTimeFormat.DATE_TIME_PATTERN_YYYYMMYDD_HHMMSS);
        exportFileName = exportFileName.replace("._TEMPLATE", "_TEMPLATE");

        COBieFileExport cfe = new COBieFileExport();
        CurrentUserBtRef user = this.getCurrentUser();
        cfe.exportedBy = user.id;
        cfe.exportedByName = user.fullName;
        cfe.exportTemplateOnly = cobieExportRequest.exportTemplateOnly;
        cfe.siteRef = cobieExportRequest.siteRef;
        cfe.facilityRef = cobieExportRequest.facilityRef;
        cfe.managedByNodeRef = cobieExportRequest.managedByNodeRef;
        cfe.exportFileName = exportFileName;
        cfe.fileRef = null;
        cfe.processingStatus = "Queued for processing";

        cfe = cobieFileExportDao.insert(cfe);
        return createExportStatus(cfe);
    }

    public COBieFileExport getCOBieFileExportById(String id) {
        return cobieFileExportDao.findById(id);
    }

    public COBieExportStatus updateCOBieImportStatus(String cobieFileExportId, String message) {
        COBieFileExport cfi = cobieFileExportDao.updateStatus(cobieFileExportId, message);
        return createExportStatus(cfi);
    }

    public COBieExportStatus addInformationMessage(String cobieFileExportId, String message) {
        COBieFileExport cfi = cobieFileExportDao.addInformationMessage(cobieFileExportId, message);
        return createExportStatus(cfi);
    }

    public COBieExportStatus addWarningMessage(String cobieFileExportId, String message) {
        COBieFileExport cfi = cobieFileExportDao.addWarningMessage(cobieFileExportId, message);
        return createExportStatus(cfi);
    }

    public COBieExportStatus addErrorMessage(String cobieFileExportId, String message) {
        COBieFileExport cfi = cobieFileExportDao.addErrorMessage(cobieFileExportId, message);
        return createExportStatus(cfi);
    }

    public COBieExportStatus addDiagnosticMessage(String cobieFileExportId, String message) {
        COBieFileExport cfi = cobieFileExportDao.addDiagnosticMessage(cobieFileExportId, message);
        return createExportStatus(cfi);
    }

    protected COBieExportStatus createExportStatus(COBieFileExport cfe) {
        COBieExportStatus exportStatus = new COBieExportStatus();
        exportStatus.facilityRef = cfe.facilityRef;
        exportStatus.cobieFileExportId = cfe.getId();
        exportStatus.exportFileName = cfe.exportFileName;
        exportStatus.requestDate = cfe._metadata.createdDate;
        exportStatus.exportedBy = cfe.exportedBy;
        exportStatus.processingStatus = cfe.processingStatus;
        return exportStatus;
    }

    public EmailMessage getExportEmailNotification(COBieExportEmailWrapper emailWrapper) {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString = "";

        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        try {
            emailBodyString = fileUtil.getClasspathFileString(emailWrapper.notificationType.fileName);
            emailBodyString = emailBodyString.replace("@USER_NAME", emailWrapper.requestedByUserName);
            emailBodyString = emailBodyString.replace("@EXPORTED_FILENAME", emailWrapper.exportFileName);
            emailBodyString = emailBodyString.replace("@EXPORT_DATE", dateFormat.format(emailWrapper.createdDateTime));

            emailMessage.from = FROM_ADDRESS;
            emailMessage.to.add(emailWrapper.requestedByUserEmail);
            emailMessage.subject = emailWrapper.notificationType.subject;

            emailMessage.body = emailBodyString;
        } catch (Exception e) {
            throw new ApplicationException("Failed to generate email notification for loadRoomFromDmlssRequest: ", e);
        }
        return emailMessage;
    }

    public boolean processExportRequest(String cobieFileExportDataId) {
        COBieFileExportData cobieFileExportData = cobieFileExportDataDao.findById(cobieFileExportDataId);
        String cobieFileExportId = cobieFileExportData.cobieFileExportId;
        COBieFileExport cobieFileExport = cobieFileExportDao.findById(cobieFileExportId);

        try (Workbook workbook = new XSSFWorkbook()) {
            COBieCellStyleLookup cellStyleLookup = new COBieCellStyleLookup(workbook);

            List<ICOBieSheetProcessor> sheetProcessorList = cobieSheetProcessorLookup.getSheetProcessorList();
            for (ICOBieSheetProcessor processor : sheetProcessorList) {
                addInformationMessage(cobieFileExportId, "Creating sheet '" + processor.getSheetName() + "'.");
                Sheet sheet = workbook.createSheet(processor.getSheetName());
                Row headerRow = processor.writeColumnHeaderRow(sheet);
                if (headerRow != null) {
                   headerRow.setHeight(SheetProcessorUtility.convertHeightToTwips(124));
                    SheetProcessorUtility.applyStyleToRow(headerRow, cellStyleLookup.getCellStyle(ECOBieCellStyleType.HEADER));
                }
                if ((processor.supportsExport() && !cobieFileExport.exportTemplateOnly) ||
                    (processor instanceof COBieFacilitySheetProcessor) ||
                    (processor instanceof COBiePicklistsSheetProcessor)) {
                    addInformationMessage(cobieFileExportId, "   Writing data to sheet '" + processor.getSheetName() + "'.");
                    processor.writeSpreadsheetData(cobieFileExportId, this,
                            cobieFileExport.facilityRef, cobieFileExportData, sheet);
                    SheetProcessorUtility.autoSizeColumn(sheet, 0, sheet.getRow(0).getLastCellNum());
                } else {
                    SheetProcessorUtility.createNewRow(sheet);
                }
                addInformationMessage(cobieFileExportId, "   Applying styles to sheet '" + processor.getSheetName() + ".");
                processor.applyStyles(cobieFileExportId, sheet, cellStyleLookup);
                addInformationMessage(cobieFileExportId, "   '" + processor.getSheetName() +
                        "' sheet processing complete.");
            }
            addInformationMessage(cobieFileExportId, "Writing workbook to disk.");
            writeWorkbookToFile(workbook, cobieFileExportId, cobieFileExport.exportFileName);
            addInformationMessage(cobieFileExportId, "Processing complete.");
        } catch (IOException ex) {
            addErrorMessage(cobieFileExportId, "An error occurred creating export file '" + cobieFileExport.exportFileName + "'.");
            addDiagnosticMessage(cobieFileExportId, ExceptionUtility.createExceptionErrorMessage(ex));
        }
        return true;
    }

    protected void writeWorkbookToFile(Workbook workbook, String cobieFileExportId, String exportFileName) {
        try (OutputStream fileOut = new FileOutputStream(exportFileName)) {
            workbook.write(fileOut);
            addInformationMessage(cobieFileExportId, "COBie Export complete.");
        } catch (IOException e) {
            addErrorMessage(cobieFileExportId, "An error occurred while exporting file '" + exportFileName + "'.");
            addDiagnosticMessage(cobieFileExportId, ExceptionUtility.createExceptionErrorMessage(e));
        }
    }

    public boolean updateExportFileRef(String cobieFileExportId, FileRef fileRef) {
        COBieFileExport cobieFileExport = cobieFileExportDao.findById(cobieFileExportId);
        cobieFileExport.fileRef = fileRef;
        cobieFileExportDao.update(cobieFileExport);
        return true;
    }

    public COBieFileExport getCobiFileExportById(String cobieFileExportId) {
        return cobieFileExportDao.findById(cobieFileExportId);
    }

    public boolean updateExportFileName(String cobieFileExportId, String fileName) {
        COBieFileExport cobieFileExport = cobieFileExportDao.findById(cobieFileExportId);
        cobieFileExport.exportFileName = fileName;
        cobieFileExportDao.update(cobieFileExport);
        return true;

    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        if (refObjectName.equals("OrganizationRef")) {
            var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            cobieFileExportDao.updateOrganizationRef(organizationRef);
        }

    }
}
