package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.cobie.COBieImportRequest;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieImportEmailWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.cobie.COBieSheetProcessorLookup;
import logicole.servers.spacemanagement.business.cobie.ICOBieSheetProcessor;
import logicole.servers.spacemanagement.dao.ConfigurationDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Iterator;

@ApplicationScoped
public class COBieImportManager extends BaseManager {

    private static final String FROM_ADDRESS = "LogiCole-AutomatedEmail@DoNotReply";
    private static final int RECORD_PROGRESS_COUNT = 250;
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private COBieSheetProcessorLookup cobieSheetProcessorLookup;
    @Inject
    private ConfigurationDao configurationDao;

    public COBieImportStatus addCOBieImportRequest(COBieImportRequest cobieImportRequest) {
        COBieFileImport cfi = new COBieFileImport();

        cfi.importedBy = getCurrentUser().id;
        cfi.importedByName = getCurrentUser().fullName;
        cfi.siteRef = cobieImportRequest.siteRef;
        cfi.facilityRef = cobieImportRequest.facilityRef;
        cfi.managedByNodeRef = cobieImportRequest.managedByNodeRef;
        cfi.fileRef = cobieImportRequest.importFile.fileRef;
        cfi.processingStatus = "Queued for processing";
        cfi = cobieFileImportDao.insert(cfi);

        return createImportStatus(cfi);
    }

    public COBieFileImport getCOBieFileImportById(String id) {
        return cobieFileImportDao.findById(id);
    }

    public COBieImportStatus updateCOBieImportStatus(String cobieFileImportId, String message) {
        COBieFileImport cfi = cobieFileImportDao.updateStatus(cobieFileImportId, message);
        return createImportStatus(cfi);
    }

    public COBieImportStatus addInformationMessage(String cobieFileImportId, String message) {
        COBieFileImport cfi = cobieFileImportDao.addInformationMessage(cobieFileImportId, message);
        return createImportStatus(cfi);
    }

    public COBieImportStatus addWarningMessage(String cobieFileImportId, String message) {
        COBieFileImport cfi = cobieFileImportDao.addWarningMessage(cobieFileImportId, message);
        return createImportStatus(cfi);
    }

    public COBieImportStatus addErrorMessage(String cobieFileImportId, String message) {
        COBieFileImport cfi = cobieFileImportDao.addErrorMessage(cobieFileImportId, message);
        return createImportStatus(cfi);
    }

    public COBieImportStatus addDiagnosticMessage(String cobieFileImportId, String message) {
        COBieFileImport cfi = cobieFileImportDao.addDiagnosticMessage(cobieFileImportId, message);
        return createImportStatus(cfi);
    }

    protected COBieImportStatus createImportStatus(COBieFileImport cfi) {
        COBieImportStatus importStatus = new COBieImportStatus();
        importStatus.facilityRef = cfi.facilityRef;
        importStatus.cobieFileImportId = cfi.getId();
        importStatus.importFileName = cfi.fileRef.filePath;
        importStatus.uploadDate = cfi.fileRef.uploadDateTime;
        importStatus.processingStatus = cfi.processingStatus;
        return importStatus;
    }

    public EmailMessage getImportEmailNotification(COBieImportEmailWrapper emailWrapper) {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString = "";

        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        try {
            emailBodyString = fileUtil.getClasspathFileString(emailWrapper.notificationType.fileName);
            emailBodyString = emailBodyString.replace("@USER_NAME", emailWrapper.uploadedByUserName);
            emailBodyString = emailBodyString.replace("@UPLOADED_FILENAME", emailWrapper.uploadedFileName);
            emailBodyString = emailBodyString.replace("@UPLOAD_DATE", dateFormat.format(emailWrapper.uploadedDateTime));

            emailMessage.from = FROM_ADDRESS;
            emailMessage.to.add(emailWrapper.uploadedByUserEmail);
            emailMessage.subject = emailWrapper.notificationType.subject;

            emailMessage.body = emailBodyString;
        } catch (Exception e) {
            throw new ApplicationException("Failed to generate email notification for loadRoomFromDmlssRequest: ", e);
        }
        return emailMessage;
    }

    public COBieFileImport getCobiFileImportById(String cobieFileImportId) {
        return cobieFileImportDao.findById(cobieFileImportId);
    }

    public boolean processImportFile(String absolutePath, String cobieFileImportId) {
        HashMap<String, ICOBieSheetProcessor> sheetProcessorLookup = cobieSheetProcessorLookup.getSheetProcessorLookup();
        COBieFileImport coBieFileImport = cobieFileImportDao.findById(cobieFileImportId);
        addDiagnosticMessage(cobieFileImportId, "Opening spreadsheet temp file '" + absolutePath +
                "' (uploaded file '" + coBieFileImport.fileRef.uploadedFileName + "') for import.");
        addInformationMessage(cobieFileImportId, "Opening spreadsheet '" +
                coBieFileImport.fileRef.uploadedFileName + "' for import.");
        try (FileInputStream inputStream = new FileInputStream(new File(absolutePath))) {
            // This is used to avoid a zip bomb error
            ZipSecureFile.setMinInflateRatio(0);
            Workbook workbook = new XSSFWorkbook(inputStream);
            int numberOfSheets = workbook.getNumberOfSheets();
            addInformationMessage(cobieFileImportId, "Spreadsheet contains " + numberOfSheets + " sheets.");
            for (int i = 0; i < numberOfSheets; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName();
                ICOBieSheetProcessor proc = sheetProcessorLookup.get(sheetName);
                if ((proc == null) || (!proc.supportsImport())) {
                    addWarningMessage(cobieFileImportId, "Skipping processing for Sheet '" + sheetName + "'");
                } else if (proc.supportsImport()){
                    addInformationMessage(cobieFileImportId, "Processing Sheet '" + sheetName + "'");
                    HashMap<Integer, String> columnNameLookup = buildColumnNameLookup(sheet);
                    Iterator<Row> iterator = sheet.iterator();
                    if (iterator.hasNext()) {
                        // skip over heading row
                        iterator.next();
                    }
                    int recordCount = 0;
                    while (iterator.hasNext()) {
                        Row nextRow = iterator.next();
                        if (rowContainsData(nextRow)) {
                            int progressCount = recordCount % RECORD_PROGRESS_COUNT;
                            if ((progressCount == 0) && (recordCount > 0)) {
                                addDiagnosticMessage(cobieFileImportId, "   Processing sheet '" +
                                        sheetName + "' record " + recordCount + ".");
                            }
                            HashMap<String, Object> cellLookup = buildCellLookup(columnNameLookup, nextRow);
                            proc.processImportRow(cobieFileImportId, cellLookup);
                            recordCount++;
                        }
                    }
                    addInformationMessage(cobieFileImportId, "   Processed " + recordCount + " input records.");
                }
            }
            addInformationMessage(cobieFileImportId, "COBie Import complete.");
            workbook.close();
        } catch (Exception e) {
            addErrorMessage(cobieFileImportId, "An error occurred while importing file '" + absolutePath + "'.");
            addDiagnosticMessage(cobieFileImportId, ExceptionUtility.createExceptionErrorMessage(e));
        }
        return true;
    }

    private boolean rowContainsData(Row row) {
        if (row == null) {
            return false;
        }
        if (row.getLastCellNum() <= 0) {
            return false;
        }
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK && !StringUtil.isBlankOrNull(cell.toString())) {
                return true;
            }
        }
        return false;
    }

    protected HashMap<String, Object> buildCellLookup(HashMap<Integer, String> columnNameLookup, Row nextRow) {
        Iterator<Cell> cellIterator = nextRow.cellIterator();
        HashMap<String, Object> cellLookup = new HashMap<>();
        while (cellIterator.hasNext()) {
            Cell nextCell = cellIterator.next();
            int columnIndex = nextCell.getColumnIndex();
            if (!columnNameLookup.containsKey(columnIndex)) {
                continue;
            }
            Object val = "";
            CellType ct = nextCell.getCellType();
            boolean addValueToLookup = true;
            if (ct == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(nextCell)) {
                    val = nextCell.getDateCellValue();
                } else {
                    val = nextCell.getNumericCellValue();
                }
            } else if (ct == CellType.STRING) {
                val = nextCell.getStringCellValue();
            } else if (ct == CellType.BOOLEAN) {
                val = nextCell.getBooleanCellValue();
            } else {
                addValueToLookup = false;
            }
            if (addValueToLookup) {
                cellLookup.put(columnNameLookup.get(columnIndex), val);
            }
        }
        return cellLookup;
    }

    protected HashMap<Integer, String> buildColumnNameLookup(Sheet sheet) {
        HashMap<Integer, String> lookup = new HashMap<>();
        Row row = sheet.getRow(0);
        Iterator<Cell> cellIterator = row.cellIterator();
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            if (cell.getCellType() != CellType.BLANK) {
                lookup.put(cell.getColumnIndex(), cell.getStringCellValue());
            }
        }
        return lookup;
    }

    public Integer getMaxCOBieImportAttachmentSize() {
        Configuration config = configurationDao.getMaxCOBieImportAttachmentSize();
        if (config == null) {
            throw new ApplicationException("Maximum COBie Import Attachment Size is not configured.");
        }
        return Integer.valueOf(config.value);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        if (refObjectName.equals("OrganizationRef")) {
            var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            cobieFileImportDao.updateOrganizationRef(organizationRef);
        }

    }


}
