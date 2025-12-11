package logicole.gateway.services.assemblage;

import logicole.apis.assemblage.IAllowanceImportMicroserviceApi;
import logicole.common.datamodels.assemblage.*;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.assemblage.logging.AMLogger;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.system.NotificationService;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.*;

@ApplicationScoped
public class AllowanceImportService extends BaseGatewayService<IAllowanceImportMicroserviceApi> {

    @Inject
    private OrganizationService organizationService;

    @Inject
    private AssemblageLookupService assemblageLookupService;

    @Inject
    AssemblageService assemblageService;

    @Inject
    NotificationService notificationService;

    @Inject
    MultiPartFormUtil uploadUtil;

    @Inject
    private StringUtil stringUtil;

    @Inject
    AMLogger amLogger;

    public AllowanceImportService() {
        super("AllowanceImport");
    }

    private static final String STATUS_IMPORTED = "Imported";
    private static final String STATUS_SUCCESS = "Success";
    private static final String STATUS_PROCESSED = "Processed";
    private static final String STATUS_PROCESSED_WITH_ERRORS = "Processed with Errors";
    private static final String STATUS_ERROR = "Error";

    private static final String ASI = "ASI";
    private static final String AS = "AS";

    private static final String TYPE_STANDARD = "Standard";
    private static final String TYPE_NON_STANDARD = "Non-Standard";

    private static final int SERIAL_REFERENCE = 0;
    private static final int DESCRIPTION = 1;
    private static final int IDENTIFIER = 2;
    private static final int INCREMENT = 3;
    private static final int TYPE = 4;
    private static final int PUBLISHED_DATE = 5;
    private static final int ASSOCIATED_ORG = 6;
    private static final int SUB_ASSEMBLAGE = 7;

    private static final int ITEM_ID = 1;
    private static final int MIN_QUANTITY_ALLOWANCE = 2;
    private static final int CRITICAL_CODE = 3;
    private static final int CRITICAL_QUANTITY = 4;

    private static final String EXT_DEL = ".del";
    private static final String EXT_TEXT = ".txt";
    private static final String EXT_EXCEL = ".xlsx";

    private static final String SHEET_ASSEMBLAGE = "Assemblage";
    private static final String SHEET_ASSEMBLAGE_ITEM = "Assemblage Item";

    private static final String REGEX_PIPE = "\\|";
    private static final String REGEX_NEWLINE = "\\n";
    private static final String REGEX_RETURN_NEWLINE = "[\\r\\n]";

    private static final String PUBLISHED_DATE_FORMAT = "dd/MM/yyyy";

    private static final Map<String, String> excelAssemblageLookup = initAssemblageMap();
    private static final Map<String, String> excelAssemblageItemLookup = initAssemblageItemMap();

    private static HashMap<String, String> initAssemblageMap() {
        HashMap<String, String> lookup = new HashMap<>();
        lookup.put("A", "Assemblage Reference");
        lookup.put("B", "Assemblage Description");
        lookup.put("C", "Assemblage ID");
        lookup.put("D", "Assemblage Increment/Version");
        lookup.put("E", "Standard/Non-Standard");
        lookup.put("F", "Allowance Publish Date");
        lookup.put("G", "Department");
        lookup.put("H", "Sub-Assemblage");
        return lookup;
    }

    private static HashMap<String, String> initAssemblageItemMap() {
        HashMap<String, String> lookup = new HashMap<>();
        lookup.put("A", "Assemblage Reference");
        lookup.put("B", "Item ID");
        lookup.put("C", "Allowance");
        lookup.put("D", "Critical Code");
        lookup.put("E", "Critical Quantity");
        return lookup;
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public Integer getMaxFileSize() {
        return microservice.getMaxFileSize();
    }

    public List<AllowanceImport> getAllowanceImports() {

        List<AllowanceImport> allowanceImports = new ArrayList<>();

        CurrentUser currentUser = this.currentUserBT.getCurrentUser();
        String milServiceId = organizationService.getOrganization(currentUser.profile.currentNodeRef.id).milServiceId;
        String associatedOrganization = "AF".equals(milServiceId) ? "DF" : milServiceId;

        List<AllowanceImport> allAllowanceImports = microservice.getAllowanceImports();

        for (AllowanceImport allowanceImport : allAllowanceImports) {

            String associatedOrg = allowanceImport.associatedOrganization;
            if (associatedOrg != null && !associatedOrg.equalsIgnoreCase(associatedOrganization)) {
                for (String error : allowanceImport.errors) {
                    if (error.startsWith("Your user does not have access to upload files for Associated Organization")) {
                        allowanceImports.add(allowanceImport);
                        break;
                    }
                }
            } else {
                allowanceImports.add(allowanceImport);
            }
        }

        return allowanceImports;
    }

    public void deleteAllowanceImportById(@NotNull @QueryParam("allowanceImportId") String allowanceImportId) {
        microservice.deleteAllowanceImportById(allowanceImportId);
    }

    public void deleteAllowanceItemImportById(@NotNull @QueryParam("allowanceItemImportId") String allowanceItemImportId) {
        microservice.deleteAllowanceItemImportById(allowanceItemImportId);
    }

    public AllowanceImport updateAllowanceImport(@NotNull AllowanceImport allowanceImport) {
        return microservice.updateAllowanceImport(allowanceImport);
    }

    public AllowanceItemImport updateAllowanceItemImport(@NotNull AllowanceItemImport allowanceItemImport) {
        return microservice.updateAllowanceItemImport(allowanceItemImport);
    }

    public void updateAllowanceItemImports(@NotNull List<AllowanceItemImport> allowanceItemImports) {
        microservice.updateAllowanceItemImports(allowanceItemImports);
    }

    public List<AllowanceItemImport> getRelatedAllowanceItemImports(String allowanceImportId) {
        return microservice.getRelatedAllowanceItemImports(allowanceImportId);
    }

    public String importAllowanceFile(MultipartFormDataInput form) {

        // TODO need to replace this with Apache Kafka when it is ready

        String returnMessage = STATUS_SUCCESS;
        String fileName = "";

        ENotificationType eNotificationType = ENotificationType.ASSEMBLAGE_ALLOWANCE_IMPORT_COMPLETE;

        try {

            List<String> criticalCodes = assemblageLookupService.getCriticalCodesAsList();

            CurrentUser currentUser = this.currentUserBT.getCurrentUser();
            String milServiceId = organizationService.getOrganization(currentUser.profile.currentNodeRef.id).milServiceId;
            String associatedOrganization = "AF".equals(milServiceId) ? "DF" : milServiceId;
            String uploadedBy = currentUserBT.getCurrentUser().profile.getFullName();

            final InputPart inputPart = uploadUtil.getInputPart(form, "file");
            fileName = uploadUtil.getFileName(inputPart.getHeaders());

            final InputStream inputStream = inputPart.getBody(InputStream.class, null);

            importAllowanceFile(fileName, inputStream, criticalCodes, associatedOrganization, uploadedBy);

        } catch (IOException e) {

            eNotificationType = ENotificationType.ASSEMBLAGE_ALLOWANCE_IMPORT_ERROR;
            returnMessage = STATUS_ERROR;
        }

        try {
            sendAllowanceImportNotification(eNotificationType, fileName);
        } catch (ApplicationException e) {
            logger.info("Failed to send Assemblage Allowance Import Notifications: " + e.getMessage(), e);
        }

        return returnMessage;
    }

    public void importAllowanceFile(String fileName, InputStream inputStream, List <String> criticalCodes, String organization, String uploadedBy) throws IOException {

        if (isValidFileExtension(fileName, uploadedBy) && isFileNameUnique(fileName, uploadedBy)) {

            if (fileName.endsWith(EXT_DEL) || fileName.endsWith(EXT_TEXT)) {

                final byte[] fileContent = IOUtils.toByteArray(inputStream);
                final String fileContents = new String(fileContent);

                importTextFile(fileName, fileContents, criticalCodes, organization, uploadedBy);
            }

            else if (fileName.endsWith(EXT_EXCEL)) {

                final XSSFWorkbook workbook = new XSSFWorkbook(inputStream);

                importExcelFile(fileName, workbook, criticalCodes, organization, uploadedBy);
            }
        }
    }

    private boolean isValidFileExtension(String fileName, String uploadedBy) {

        if (!fileName.endsWith(EXT_DEL) && !fileName.endsWith(EXT_TEXT) && !fileName.endsWith(EXT_EXCEL)) {
            addFormatError(fileName, uploadedBy, "File extension must be .del, .txt, or .xlsx.", null);
            return false;
        }

        return true;
    }

    private boolean isFileNameUnique(String fileName, String uploadedBy) {

        if (microservice.fileNameExists(fileName)) {
            addFormatError(fileName, uploadedBy, String.format("File named '%s' already exists. Duplicate file names are not allowed.", fileName), null);
            return false;
        }

        return true;
    }

    private void importTextFile(String fileName, String fileContents, List <String> criticalCodes, String organization, String uploadedBy) {

        if (isTextFileValid(fileName, uploadedBy, fileContents)) {

            final String[] fileLines = fileContents.split(REGEX_NEWLINE);

            for (String fileLine : fileLines) {

                String[] dataValues = fileLine.split(REGEX_PIPE);

                if (validSerialReference(readDataValue(dataValues, SERIAL_REFERENCE), fileName, uploadedBy)) {

                    if (fileName.startsWith(ASI)) {

                        dataValues[CRITICAL_CODE] = readDataValue(dataValues, 4);
                        dataValues[CRITICAL_QUANTITY] = readDataValue(dataValues, 5);

                        importAllowanceItemImportFile(fileName, dataValues, criticalCodes, uploadedBy);

                    } else if ((fileName.startsWith(AS))) {

                        dataValues[ASSOCIATED_ORG] = readDataValue(dataValues, 7);
                        dataValues[SUB_ASSEMBLAGE] = readDataValue(dataValues, 9);

                        importAllowanceImportFile(fileName, dataValues, organization, uploadedBy);
                    }
                }
            }
        }
    }

    private boolean isTextFileValid(String fileName, String uploadedBy, String fileContents) {

        List<String> errors = new ArrayList<>();

        if (fileContents.length() == 0) {
            errors.add("File is empty.");
        }

        if (!fileName.startsWith(AS) && !fileName.startsWith(ASI)) {
            errors.add("File name must start with 'AS' or 'ASI'.");
        }

        if (errors.isEmpty()) {
            errors.addAll(validateTextFileContents(fileName, fileContents));
        }

        if (!errors.isEmpty()) {

            addFormatError(fileName, uploadedBy, "", errors);
            return false;
        }

        return true;
    }

    private List<String> validateTextFileContents(String fileName, String fileContents) {

        int lineNumber = 0;

        List<String> errors = new ArrayList<>();

        try {
            String[] fileLines = fileContents.split(REGEX_NEWLINE);

            for (String fileLine : fileLines) {

                lineNumber++;

                String[] dataValues = fileLine.split(REGEX_PIPE);

                if (fileName.startsWith(ASI)) {
                    if (dataValues.length < 3) {
                    errors.add(String.format("Line %s: Invalid format. Line must contain at least 3 pipe-delimited values.", lineNumber));
                    }
                } else if (fileName.startsWith(AS) && dataValues.length < 10) {
                    errors.add(String.format("Line %s: Invalid format. Line must contain at least 10 pipe-delimited values.", lineNumber));
                }
            }
        }

        catch (ApplicationException e)
        {
            errors.add("Invalid file format. ");
        }

        return errors;
    }

    private void importExcelFile(String fileName, XSSFWorkbook workbook, List <String> criticalCodes, String organization, String uploadedBy) {

        if (isExcelFileValid(fileName, uploadedBy, workbook)) {

            XSSFSheet assemblageSheet = workbook.getSheet(SHEET_ASSEMBLAGE);
            importExcelFileAssemblageSheet(fileName, assemblageSheet, organization, uploadedBy);

            XSSFSheet assemblageItemSheet = workbook.getSheet(SHEET_ASSEMBLAGE_ITEM);
            importExcelFileAssemblageItemSheet(fileName, assemblageItemSheet, criticalCodes, uploadedBy);
        }
    }

    private void importExcelFileAssemblageSheet(String fileName, XSSFSheet assemblageItemSheet, String organization, String uploadedBy) {

        String[] dataValues;

        Iterator<Row> rowIterator = assemblageItemSheet.iterator();

        boolean firstRow = true;

        while (rowIterator.hasNext()) {

            Row row = rowIterator.next();

            if (!firstRow) {

                dataValues = getDataValuesForExcel(row, 8);

                importAllowanceImportFile(fileName, dataValues, organization, uploadedBy);
            }

            firstRow = false;
        }
    }

    private void importExcelFileAssemblageItemSheet(String fileName, XSSFSheet assemblageItemSheet, List <String> criticalCodes, String uploadedBy) {

        String[] dataValues;

        Iterator<Row> rowIterator = assemblageItemSheet.iterator();

        boolean firstRow = true;
        while (rowIterator.hasNext()) {

            Row row = rowIterator.next();

            if (!firstRow) {

                dataValues = getDataValuesForExcel(row, 5);

                importAllowanceItemImportFile(fileName, dataValues, criticalCodes, uploadedBy);
            }

            firstRow = false;
        }
    }

    private String[] getDataValuesForExcel(Row row, int maxSize) {

        DataFormatter dataFormatter = new DataFormatter();

        String[] dataValues = new String[maxSize];

        for (int i = 0; i < row.getLastCellNum(); i++) {

            Cell cell = row.getCell(i);

            if (i < maxSize) {
                if (cell == null) {
                    dataValues[i] = "";
                }
                else {
                    dataValues[i] = dataFormatter.formatCellValue(cell);
                }
            }
            else {
                break;
            }
        }

        return dataValues;
    }

    private boolean isExcelFileValid(String fileName, String uploadedBy, XSSFWorkbook workbook) {

        List<String> errors = new ArrayList<>();

        XSSFSheet assemblageSheet = workbook.getSheet(SHEET_ASSEMBLAGE);
        XSSFSheet assemblageItemSheet = workbook.getSheet(SHEET_ASSEMBLAGE_ITEM);

        if (assemblageSheet == null) {
            errors.add("Worksheet is missing sheet named 'Assemblage'.");
        }

        if (assemblageItemSheet == null) {
            errors.add("Worksheet is missing sheet named 'Assemblage Item'.");
        }

        if (errors.isEmpty()) {
            errors.addAll(validateExcelFileContents(assemblageSheet, assemblageItemSheet));
        }

        if (!errors.isEmpty()) {

            addFormatError(fileName, uploadedBy,"", errors);
            return false;
        }

        return true;
    }

    private List<String> validateExcelFileContents(XSSFSheet assemblageSheet, XSSFSheet assemblageItemSheet) {

        List<String> errors = new ArrayList<>();

        try {

            if (assemblageSheet != null) {
                errors.addAll(validateSheet(assemblageSheet, excelAssemblageLookup, SHEET_ASSEMBLAGE, 8));
            }

            if (assemblageItemSheet != null) {
                errors.addAll(validateSheet(assemblageItemSheet, excelAssemblageItemLookup, SHEET_ASSEMBLAGE_ITEM, 5));
            }
        }

        catch (ApplicationException e)
        {
            errors.add("Invalid file format. ");
        }

        return errors;
    }

    private List<String> validateSheet(XSSFSheet sheet, Map<String, String> lookup, String worksheetName, int maxSize) {

        List<String> errors = new ArrayList<>();

        if (sheet != null) {
            Iterator<Row> rowIterator = sheet.iterator();

            boolean firstRow = true;

            while (rowIterator.hasNext()) {

                Row row = rowIterator.next();

                if (firstRow) {
                    errors.addAll(validateExcelSheetHeader(row, lookup, worksheetName));
                    firstRow = false;
                }
                else {
                    String[] dataValues = getDataValuesForExcel(row, maxSize);
                    errors.addAll(validateSerialReference(readDataValue(dataValues, SERIAL_REFERENCE)));
                }
            }
        }

        return errors;
    }

    private List<String> validateExcelSheetHeader(Row row, Map<String, String> lookup, String worksheetName) {

        DataFormatter dataFormatter = new DataFormatter();

        List<String> errors = new ArrayList<>();

        char col = 'A';

        for (int i = 0; i < row.getLastCellNum(); i++) {

            Cell cell = row.getCell(i);

            String mapValue = lookup.get(Character.toString(col));

            if (!mapValue.equals(dataFormatter.formatCellValue(cell))) {
                errors.add(String.format("Row 1, Column %s must be '%s' on the %s worksheet.", col, mapValue, worksheetName));
            }

            col++;
        }

        return errors;
    }

    private void addFormatError(String fileName, String uploadedBy, String error, List<String> errors) {

        if (errors == null) {
            errors = new ArrayList<>();
        }

        if (!StringUtil.isEmptyOrNull(error)) {
            errors.add(error);
        }

        AllowanceImport allowanceImport = new AllowanceImport();
        allowanceImport.fileName = fileName;
        allowanceImport.uploadedBy = uploadedBy;
        allowanceImport.processingStatus = STATUS_ERROR;
        allowanceImport.errors = errors;
        allowanceImport.formatError = true;

        microservice.insertAllowanceImport(allowanceImport);
    }

    private void importAllowanceItemImportFile(String fileName, String[] dataValues, List <String> criticalCodes, String uploadedBy) {

        AllowanceItemImport allowanceItemImport;

        List<String> errors = validateDetailFileContents(dataValues, criticalCodes);

        allowanceItemImport = moveDataToAllowanceItemImport(dataValues);
        allowanceItemImport.uploadedBy = uploadedBy;
        allowanceItemImport.fileName = fileName;

        if (!errors.isEmpty()) {
            allowanceItemImport.processingStatus = STATUS_ERROR;
            allowanceItemImport.errors = errors;
        }
        else {
            allowanceItemImport.processingStatus = STATUS_IMPORTED;
        }

        microservice.insertAllowanceItemImport(allowanceItemImport);
    }

    private void importAllowanceImportFile(String fileName, String[] dataValues, String organization, String uploadedBy) {

        AllowanceImport allowanceImport;

        List<String> errors = validateHeaderFileContents(dataValues, organization);

        allowanceImport = moveDataToAllowanceImport(dataValues);
        allowanceImport.uploadedBy = uploadedBy;
        allowanceImport.fileName = fileName;

        if (!errors.isEmpty()) {
            allowanceImport.processingStatus = STATUS_ERROR;
            allowanceImport.errors = errors;
        }
        else {
            allowanceImport.processingStatus = STATUS_IMPORTED;
        }

        microservice.insertAllowanceImport(allowanceImport);
    }

    private List<String> validateHeaderFileContents(String[] dataValues, String organization) {

        List<String> errors = new ArrayList<>();

        String identifier = readDataValue(dataValues, IDENTIFIER);
        String increment = readDataValue(dataValues, INCREMENT);
        String associatedOrg = readDataValue(dataValues, ASSOCIATED_ORG);
        String subAssemblage = readDataValue(dataValues, SUB_ASSEMBLAGE).replaceAll(REGEX_RETURN_NEWLINE, "");

        errors.addAll(validateDescription(readDataValue(dataValues, DESCRIPTION)));
        errors.addAll(validateIdentifier(identifier));
        errors.addAll(validateIncrement(increment));
        errors.addAll(validateType(readDataValue(dataValues, TYPE)));
        errors.addAll(validatePublishedDate(readDataValue(dataValues, PUBLISHED_DATE), identifier, increment, subAssemblage));
        errors.addAll(validateAssociatedOrg(associatedOrg, identifier, increment, subAssemblage, organization));
        errors.addAll(validateSubAssemblage(subAssemblage));

        return errors;
    }

    private List<String> validateDetailFileContents(String[] dataValues, List<String> criticalCodes) {

        String itemId = readDataValue(dataValues, ITEM_ID);
        String minQtyAllow = readDataValue(dataValues, MIN_QUANTITY_ALLOWANCE).replaceAll(REGEX_RETURN_NEWLINE, "");
        String criticalCode = readDataValue(dataValues, CRITICAL_CODE).replaceAll(REGEX_RETURN_NEWLINE, "");
        String criticalQty = readDataValue(dataValues, CRITICAL_QUANTITY).replaceAll(REGEX_RETURN_NEWLINE, "");

        List<String> errors = new ArrayList<>();

        errors.addAll(validateItemId(itemId));
        errors.addAll(validateMinimumQuantityAllowance(minQtyAllow, itemId));
        errors.addAll(validateCriticalCode(criticalCode, criticalCodes, itemId));
        errors.addAll(validateCriticalQuantity(criticalQty, itemId));
        errors.addAll(validateCritical(criticalCode, criticalQty, itemId));
        errors.addAll(validateQuantities(minQtyAllow, criticalQty, itemId));

        return errors;
    }

    private boolean validSerialReference(String serialReference, String fileName, String uploadedBy) {

        List<String> errors = validateSerialReference(serialReference);

        if (!errors.isEmpty()) {
            addFormatError(fileName, uploadedBy, "", errors);
            return false;
        }

        return true;
    }

    private List<String> validateSerialReference(String serialReference) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(serialReference)) {
            errors.add("Serial Reference is required.");
        } else {
            if (!StringUtil.isNumericString(serialReference, serialReference.length())) {
                errors.add(String.format("Serial Reference '%s' must be numeric.", serialReference));
            }
        }

        return errors;
    }

    private List<String> validateDescription(String description) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(description)) {
            errors.add("Description is required.");
        } else {

            if (description.length() > 198) {
                errors.add(String.format("Description cannot exceed 198 characters in length. Current length is %s.", description.length()));
            }
        }

        return errors;
    }

    private List<String> validateIdentifier(String identifier) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(identifier)) {
            errors.add("Identifier is required.");
        } else {

            if (!StringUtil.isAlphanumericString(identifier)) {
                errors.add(String.format("Identifier '%s' must be alphanumeric.", identifier));
            }

            if (identifier.length() > 4) {
                errors.add(String.format("Identifier cannot exceed 4 characters in length. Current length is %s.", identifier.length()));
            }
        }

        return errors;
    }

    private List<String> validateIncrement(String increment) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(increment)) {
            errors.add("Increment/Version is required.");
        } else {

            if (!StringUtil.isAlphanumericString(increment)) {
                errors.add(String.format("Increment/Version '%s' must be alphanumeric.", increment));
            }

            if (increment.length() > 13) {
                errors.add(String.format("Increment/Version cannot exceed 13 characters in length. Current length is %s.", increment.length()));
            }
        }

        return errors;
    }

    private List<String> validateType(String type) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(type)) {
            errors.add("Standard/Non-Standard Indicator is required.");
        } else {

            if (!"N".equals(type) && !"S".equals(type)) {
                errors.add(String.format("Standard/Non-Standard Indicator '%s' must be S or N.", type));
            }
        }

        return errors;
    }

    private List<String> validatePublishedDate(String publishedDate, String identifier, String increment, String subAssemblage) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(publishedDate)) {
            errors.add("Published Date is required.");
        } else if (!DateUtil.isValidLocalDate(publishedDate, PUBLISHED_DATE_FORMAT)) {
            errors.add(String.format(
                    "Published Date '%s' must be a valid date in DD/MM/YYYY format for Assemblage %s %s %s.",
                    publishedDate, identifier, increment, subAssemblage));
        }

        return errors;
    }

    private List<String> validateAssociatedOrg(String associatedOrg, String identifier, String increment, String subAssemblage, String organization) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(associatedOrg)) {
            errors.add("Associated Organization is required.");
        } else if (!associatedOrg.equals(organization)) {
            errors.add(String.format(
                    "Your user does not have access to upload files for Associated Organization '%s' for Assemblage %s %s %s.",
                    associatedOrg, identifier, increment, subAssemblage));
        }

        return errors;
    }

    private List<String> validateSubAssemblage(String subAssemblage) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(subAssemblage)) {
            errors.add("Sub Assemblage is required.");
        } else {

            if (!StringUtil.isAlphanumericString(subAssemblage)) {
                errors.add(String.format("Sub Assemblage '%s' must be alphanumeric.", subAssemblage));
            }

            if (subAssemblage.length() > 6) {
                errors.add(String.format("Sub Assemblage cannot exceed 6 characters in length. Current length is %s.", subAssemblage.length()));
            }
        }

        return errors;
    }

    private List<String> validateItemId(String itemId) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(itemId)) {
            errors.add("Item ID is required.");
        } else {

            if (!StringUtil.isAlphanumericString(itemId)) {
                errors.add(String.format("Item ID '%s' must be alphanumeric.", itemId));
            }
        }

        return errors;
    }

    private List<String> validateMinimumQuantityAllowance(String minQtyAllow, String itemId) {

        List<String> errors = new ArrayList<>();

        if (StringUtil.isEmptyOrNull(minQtyAllow)) {
            errors.add("Allow Quantity is required.");
        } else {

            try {
                int iMinQtyAllow = Integer.parseInt(minQtyAllow);

                if (iMinQtyAllow < 0) {
                    errors.add(String.format("Allow Quantity '%s' cannot be less than zero for Item '%s'.", minQtyAllow, itemId));
                }
            } catch (NumberFormatException nfe) {
                errors.add(String.format("Allow Quantity '%s' must be numeric for Item '%s'.", minQtyAllow, itemId));
            }
        }

        return errors;
    }

    private List<String> validateCriticalCode(String criticalCode, List<String> criticalCodes, String itemId) {

        List<String> errors = new ArrayList<>();

        if (!StringUtil.isEmptyOrNull(criticalCode) && !criticalCodes.contains(criticalCode)) {
            errors.add(String.format("Critical Code '%s' is not valid for Item '%s'.", criticalCode, itemId));
        }

        return errors;
    }

    private List<String> validateCriticalQuantity(String criticalQty, String itemId) {

        List<String> errors = new ArrayList<>();

        if (!StringUtil.isEmptyOrNull(criticalQty)) {

            try {
                int iCriticalQty = Integer.parseInt(criticalQty);

                if (iCriticalQty < 0) {
                    errors.add(String.format("Critical Quantity '%s' cannot be less than zero for Item '%s'.", criticalQty, itemId));
                }
            }
            catch (NumberFormatException nfe) {
                errors.add(String.format("Critical Quantity '%s' must be numeric for Item '%s'.", criticalQty, itemId));
            }
        }

        return errors;
    }

    private List<String> validateCritical(String criticalCode, String criticalQty, String itemId) {

        List<String> errors = new ArrayList<>();

        if (!StringUtil.isEmptyOrNull(criticalQty) && StringUtil.isEmptyOrNull(criticalCode)) {

            try {
                int iCriticalQty = Integer.parseInt(criticalQty);

                if (iCriticalQty > 0) {
                    errors.add(String.format("Critical Code is required if a Critical Quantity is provided for Item '%s'.", itemId));
                }
            }
            catch (NumberFormatException nfe) {
                // catch block is intended to be empty because this exception is being handled in the validateCriticalQuantity method
            }
        }

        else if (StringUtil.isEmptyOrNull(criticalQty) && !StringUtil.isEmptyOrNull(criticalCode)) {
            errors.add(String.format("Critical Quantity is required if a Critical Code is provided for Item '%s'.", itemId));
        }

        return errors;
    }

    private List<String> validateQuantities(String minQtyAllow, String criticalQty, String itemId) {

        List<String> errors = new ArrayList<>();

        try {

            int iMinQtyAllow = Integer.parseInt(minQtyAllow);
            int iCriticalQty = Integer.parseInt(criticalQty);

            if ((iMinQtyAllow > 0) && (iCriticalQty > iMinQtyAllow)) {
                errors.add(String.format("Critical Quantity '%s' cannot be greater than Allow Quantity '%s' for Item '%s'.", criticalQty, minQtyAllow, itemId));
            }

        } catch (NumberFormatException nfe) {

            // catch block is intended to be empty because this exception is already handled when validating individual quantities
        }

        return errors;
    }

    private AllowanceImport moveDataToAllowanceImport(String[] dataValues) {

        String type = readDataValue(dataValues, TYPE).toUpperCase();
        String publishedDate = readDataValue(dataValues, PUBLISHED_DATE);

        AllowanceImport allowanceImport = new AllowanceImport();

        allowanceImport.serialReference = readDataValue(dataValues, SERIAL_REFERENCE);
        allowanceImport.description = readDataValue(dataValues, DESCRIPTION);
        allowanceImport.identifier = readDataValue(dataValues, IDENTIFIER).toUpperCase();
        allowanceImport.increment = readDataValue(dataValues, INCREMENT).toUpperCase();

        if (stringUtil.equalsNullSafe("S", type)) {
            allowanceImport.type = TYPE_STANDARD;
        } else if (stringUtil.equalsNullSafe("N", type)) {
            allowanceImport.type = TYPE_NON_STANDARD;
        }

        allowanceImport.associatedOrganization = readDataValue(dataValues, ASSOCIATED_ORG).toUpperCase();
        allowanceImport.subAssemblage = readDataValue(dataValues, SUB_ASSEMBLAGE).toUpperCase().replaceAll(REGEX_RETURN_NEWLINE, "");
        allowanceImport.assemblage = allowanceImport.identifier + " " + allowanceImport.increment + " " + allowanceImport.subAssemblage;

        try
        {
            if (DateUtil.isValidLocalDate(publishedDate, PUBLISHED_DATE_FORMAT)) {
                allowanceImport.publishedDate = DateUtil.convertStrToDateDdmmyyyy(publishedDate);
            }
        }

        catch (ParseException e) {
            allowanceImport.errors.add(
                    String.format("Error converting the Published Date from string to date. Published Date is: '%s' ",
                            publishedDate));
        }

        return allowanceImport;
    }

    private AllowanceItemImport moveDataToAllowanceItemImport(String[] dataValues) {

        AllowanceItemImport allowanceItemImport = new AllowanceItemImport();
        allowanceItemImport.serialReference = readDataValue(dataValues, SERIAL_REFERENCE);
        allowanceItemImport.itemId = readDataValue(dataValues, ITEM_ID).toUpperCase();
        allowanceItemImport.minimumQuantityAllowance = readDataValue(dataValues, MIN_QUANTITY_ALLOWANCE).replaceAll(REGEX_RETURN_NEWLINE, "");
        allowanceItemImport.criticalCode = readDataValue(dataValues, CRITICAL_CODE).toUpperCase().replaceAll(REGEX_RETURN_NEWLINE, "");
        allowanceItemImport.criticalQuantity = readDataValue(dataValues, CRITICAL_QUANTITY).replaceAll(REGEX_RETURN_NEWLINE, "");
        return allowanceItemImport;
    }

    public AllowanceImport processAllowanceImports(AssemblageInfo assemblageInfo) {

        List<Assemblage> assemblages = assemblageInfo.assemblages;
        AllowanceImport allowanceImport = assemblageInfo.allowanceImport;
        List<AllowanceItemImport> allowanceItemImports = getRelatedAllowanceItemImports(allowanceImport.getId());

        for (Assemblage assemblage : assemblages) {

            List<AssemblageItem> assemblageItems = microservice.getItemsByAssemblageId(assemblage.getId());
            addOrUpdateItems(assemblage, assemblageItems, allowanceItemImports);
            deleteItems(assemblageItems, allowanceItemImports);
        }

        setProcessingStatus(allowanceImport);
        setProcessingStatus(allowanceItemImports);

        updateAllowanceItemImports(allowanceItemImports);
        return microservice.updateAllowanceImport(allowanceImport);
    }

    private void addOrUpdateItems(Assemblage assemblage, List<AssemblageItem> assemblageItems, List <AllowanceItemImport> allowanceItemImports) {

        boolean foundInAssemblage;

        for (AllowanceItemImport allowanceItemImport : allowanceItemImports) {

            foundInAssemblage = false;

            for (AssemblageItem assemblageItem : assemblageItems) {

                if (matchFound(assemblageItem, allowanceItemImport)) {

                    updateItem(assemblageItem, allowanceItemImport);
                    foundInAssemblage = true;
                    break;
                }
            }

            if (!foundInAssemblage) {
                addToAssemblage(assemblage, allowanceItemImport);
            }
        }
    }

    private void updateItem(AssemblageItem assemblageItem, AllowanceItemImport allowanceItemImport) {

        validatedQuantities(assemblageItem, allowanceItemImport);

        if (allowanceItemImport.errors.isEmpty()) {

            if (Integer.parseInt(allowanceItemImport.minimumQuantityAllowance) == 0) {
                deleteItem(assemblageItem);
            }

            else {
                assemblageItem.allowanceUpdateDate = new Date();
                setMinimumQuantityAllowance(allowanceItemImport, assemblageItem);
                setCriticalIndicator(allowanceItemImport, assemblageItem);
                setCriticalCode(allowanceItemImport, assemblageItem);
                setCriticalQuantity(allowanceItemImport, assemblageItem);

                microservice.updateAssemblageItem(assemblageItem);
            }
        }
    }

    private void addToAssemblage(Assemblage assemblage, AllowanceItemImport allowanceItemImport) {

        List<AssemblageItem> assemblageItems = assemblageService.getAssemblageItems(assemblage, allowanceItemImport.itemId);

        if (!assemblageItems.isEmpty()) {

            for (AssemblageItem assemblageItem : assemblageItems) {
                assemblageItem.assemblageRef = assemblage.getRef();
                assemblageItem.minimumQuantityAllowance = Integer.parseInt(allowanceItemImport.minimumQuantityAllowance);
                setCriticalRef(allowanceItemImport, assemblageItem);
            }

            assemblageService.addAssemblageItems(assemblageItems);

        }  else if (TYPE_STANDARD.equals(assemblage.type)) {

            allowanceItemImport.errors.add(
                String.format("Item was not added to Assemblage '%s'.  Unable to find Authoritative Product information for Item %s. ",
                getAssemblage(assemblage), allowanceItemImport.itemId));
        }
    }

    private void validatedQuantities(AssemblageItem assemblageItem, AllowanceItemImport allowanceItemImport) {

        String assemblage = getAssemblage(assemblageItem);
        String minQtyAllow = allowanceItemImport.minimumQuantityAllowance;
        String criticalQty = allowanceItemImport.criticalQuantity;
        Integer iDeferredQty = assemblageItem.deferredQuantity;

        try {

            if (iDeferredQty == null) {
                iDeferredQty = 0;
            }

            int iMinQtyAllow = Integer.parseInt(minQtyAllow);
            int iCriticalQty = Integer.parseInt(criticalQty);

            if ((iDeferredQty + iCriticalQty) > iMinQtyAllow) {

                allowanceItemImport.errors.add(String.format(
                    "Assemblage '%s' was not updated.  Sum of Deferred Quantity '%s' and Critical Quantity '%s' cannot be greater than Allow Quantity '%s'.",
                    assemblage, iDeferredQty, iCriticalQty, iMinQtyAllow));
            }

        } catch (NumberFormatException nfe) {

            // catch block is intended to be empty because this exception is already handled when validating individual quantities
        }
    }

    private String getAssemblage(Assemblage assemblage) {
        return assemblage.identifier + " " +
                assemblage.increment + " " +
                assemblage.instance + " " +
                assemblage.subAssemblage;
    }

    private String getAssemblage(AssemblageItem assemblageItem) {
        return assemblageItem.assemblageRef.identifier + " " +
               assemblageItem.assemblageRef.increment + " " +
               assemblageItem.assemblageRef.instance + " " +
               assemblageItem.assemblageRef.subAssemblage;
    }

    private String readDataValue(String[] dataValues, int index) {

        String dataValue = "";

        if (dataValues != null && dataValues.length > index) {
            dataValue = dataValues[index];
        }

        return dataValue == null ? "": dataValue;
    }

    private void setCriticalRef(AllowanceItemImport allowanceItemImport, AssemblageItem assemblageItem) {
        if (!StringUtil.isEmptyOrNull(allowanceItemImport.criticalCode) ||
                (!StringUtil.isEmptyOrNull(allowanceItemImport.criticalQuantity))) {
            assemblageItem.criticalRef = new CriticalRef();
            assemblageItem.isCritical = true;
            assemblageItem.criticalRef.criticalCode = allowanceItemImport.criticalCode;
            assemblageItem.criticalQuantity = Integer.parseInt(allowanceItemImport.criticalQuantity);
        }
    }

    private void setMinimumQuantityAllowance(AllowanceItemImport allowanceItemImport, AssemblageItem assemblageItem) {

        int updated = allowanceItemImport.minimumQuantityAllowance == null ? 0 : Integer.parseInt(allowanceItemImport.minimumQuantityAllowance);
        int current = assemblageItem.minimumQuantityAllowance == null ? 0 : assemblageItem.minimumQuantityAllowance;

        if (updated != current) {
            assemblageItem.previousQuantityAllowance = current;
            assemblageItem.minimumQuantityAllowance = updated;

            amLogger.logAssemblageItemChange(assemblageItem, "Minimum Quantity Allowance", Integer.toString(current), Integer.toString(updated), currentUserBT);
        }
    }

    private void setCriticalIndicator(AllowanceItemImport allowanceItemImport, AssemblageItem assemblageItem) {

        boolean updated = !StringUtil.isEmptyOrNull(allowanceItemImport.criticalCode) || !StringUtil.isEmptyOrNull(allowanceItemImport.criticalQuantity);
        boolean current = assemblageItem.isCritical == null ? false : assemblageItem.isCritical;

        if (updated != current) {

            assemblageItem.isCritical = updated;

            amLogger.logAssemblageItemChange(assemblageItem, "Critical Indicator", Boolean.toString(current), Boolean.toString(updated), currentUserBT);
        }
    }

    private void setCriticalCode(AllowanceItemImport allowanceItemImport, AssemblageItem assemblageItem) {

        String updated = allowanceItemImport.criticalCode == null ? "" : allowanceItemImport.criticalCode;
        String current = "";

        if (assemblageItem.criticalRef != null) {
            current = assemblageItem.criticalRef.criticalCode == null ? "" : assemblageItem.criticalRef.criticalCode;
        }

        if (!updated.equals(current)) {

            if (assemblageItem.criticalRef == null) {
                assemblageItem.criticalRef = new CriticalRef();
            }

            assemblageItem.criticalRef.criticalCode = updated;

            amLogger.logAssemblageItemChange(assemblageItem, "Critical Code", current, updated, currentUserBT);
        }
    }

    private void setCriticalQuantity(AllowanceItemImport allowanceItemImport, AssemblageItem assemblageItem) {

        int updated = allowanceItemImport.criticalQuantity == null ? 0 : Integer.parseInt(allowanceItemImport.criticalQuantity);
        int current = assemblageItem.criticalQuantity == null ? 0 : assemblageItem.criticalQuantity;

        if (updated != current) {

            assemblageItem.criticalQuantity = updated;

            amLogger.logAssemblageItemChange(assemblageItem, "Critical Quantity", Integer.toString(current), Integer.toString(updated), currentUserBT);
        }

    }

    private void deleteItems(List<AssemblageItem> assemblageItems, List <AllowanceItemImport> allowanceItemImports) {

        boolean foundInImport;

        for (AssemblageItem assemblageItem : assemblageItems) {

            foundInImport = false;

            for (AllowanceItemImport allowanceItemImport : allowanceItemImports) {

                if (matchFound(assemblageItem, allowanceItemImport)) {
                    foundInImport = true;
                    break;
                }
            }

            if (!foundInImport) {
                deleteItem(assemblageItem);
            }
        }
    }

    private void deleteItem(AssemblageItem assemblageItem) {

        if (assemblageItem.onHandQuantity != null && assemblageItem.dueInQuantity != null &&
           (assemblageItem.onHandQuantity > 0 || assemblageItem.dueInQuantity > 0)) {

            assemblageItem.previousQuantityAllowance = assemblageItem.minimumQuantityAllowance;
            assemblageItem.allowanceUpdateDate = new Date();
            assemblageItem.minimumQuantityAllowance = 0;
            clearCommingledRef(assemblageItem);
            clearCriticalRef(assemblageItem);
            clearDeferredRef(assemblageItem);
            microservice.updateAssemblageItem(assemblageItem);

        } else {

            microservice.deleteAssemblageItem(assemblageItem);
        }
    }

    private void clearCriticalRef(AssemblageItem assemblageItem) {

        assemblageItem.criticalRef = new CriticalRef();
        assemblageItem.criticalNote = "";
        assemblageItem.criticalQuantity = 0;
        assemblageItem.isCritical = false;
    }

    private void clearDeferredRef(AssemblageItem assemblageItem) {

        assemblageItem.deferredRef = new DeferredRef();
        assemblageItem.deferredNote = "";
        assemblageItem.deferredQuantity = 0;
        assemblageItem.isDeferred = false;
    }

    private void clearCommingledRef(AssemblageItem assemblageItem) {

        assemblageItem.commingledRef = new CommingledRef();
        assemblageItem.commingledNote = "";
        assemblageItem.commingledQuantity = 0;
        assemblageItem.isCommingled = false;
    }

    private void setProcessingStatus(AllowanceImport allowanceImport) {

        if (allowanceImport.errors.isEmpty()) {
            allowanceImport.processingStatus = STATUS_PROCESSED;
        } else {
            allowanceImport.processingStatus = STATUS_ERROR;
        }
    }

    private void setProcessingStatus(List<AllowanceItemImport> allowanceItemImports) {

        for (AllowanceItemImport allowanceItemImport : allowanceItemImports) {
            if (allowanceItemImport.errors.isEmpty()) {
                allowanceItemImport.processingStatus = STATUS_PROCESSED;
            } else {
                allowanceItemImport.processingStatus = STATUS_PROCESSED_WITH_ERRORS;
            }
        }
    }

    private boolean matchFound(AssemblageItem assemblageItem, AllowanceItemImport allowanceItemImport) {

        boolean matchFound = false;

        if (assemblageItem.catalogRef != null &&
                assemblageItem.catalogRef.catalogItemIdentifier != null &&
                assemblageItem.catalogRef.catalogItemIdentifier.equals(allowanceItemImport.itemId)) {
            matchFound = true;
        }

        return matchFound;
    }

    private void sendAllowanceImportNotification(ENotificationType notificationType, String fileName) {

        UserProfile userProfile= this.getCurrentUser().profile;

        ArrayList<UserProfile> usersToNotify = new ArrayList<>();
        usersToNotify.add(userProfile);

        Map<String, String> notificationData = new HashMap<>();
        notificationData.put("@USER_NAME", userProfile.getFullName());
        notificationData.put("@UPLOADED_FILENAME", fileName);
        notificationData.put("@UPLOAD_DATE", DateUtil.getFriendlyDateString(new Date()));
        notificationData.put("@FILE_TYPE", "Assemblage Allowance File Upload");

        sendNotification(usersToNotify, userProfile, notificationType, notificationData);
    }

    private void sendNotification(List<UserProfile> usersToNotify, UserProfile userProfile, ENotificationType notificationType, Map<String, String> notificationData) {

        ApplicationNotificationWrapper wrapper = new ApplicationNotificationWrapper();
        wrapper.usersToNotify.addAll(usersToNotify);
        wrapper.notificationType = notificationType;
        wrapper.messageData = notificationData;
        wrapper.submitterProfile = userProfile;
        wrapper.emailAddresses = notificationService.findEmailAddressesToNotify(usersToNotify);
        wrapper = microservice.getAllowanceImportNotifications(wrapper);

        notificationService.sendEmail(wrapper.emailMessage);
    }
}