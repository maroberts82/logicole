package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemUploadMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.AbiConfigurationService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import org.apache.commons.io.IOUtils;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ItemUploadService extends BaseGatewayService<IItemUploadMicroserviceApi> {

    public ItemUploadService() {
        super("Item");
    }

    @Inject
    AbiConfigurationService abiConfigurationService;
    @Inject
    FileManagerAdminService fileManagerAdminService;
    @Inject
    private MultiPartFormUtil multiPartFormUtil;
    @Inject
    private ItemTaskRequestService itemTaskRequestService;

    @Inject
    private ConfigurationManager configurationManager;

    public static final String UPLOAD_CATALOG_DATA = "UploadCatalogData";

    public FileManager uploadCatalogDataSpreadsheet(MultipartFormDataInput form) {

        InputPart inputPart = multiPartFormUtil.getInputPart(form, "file");
        String uploadedFileName = multiPartFormUtil.getFileName(inputPart.getHeaders());

        InputStream inputStream = null;
        byte[] content = null;
        try {
            inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);

            if (!contentIsValidSpreadsheet(content)) {
                String message = "File is not a valid Import (*.xlsx) File.";
                logger.error("ItemUploadService.uploadCatalogDataSpreadsheet ERROR: " + message);
                throw new ApplicationException(message);
            }
        } catch (IOException e) {
            String message = "An error occurred while reading the uploaded file.";
            this.logger.error(message);
            this.logger.error(e);
            throw new ApplicationException(message);
        }

        FileManager fileManagerFile = null;
        ItemTaskRequest request = null;

        try {
            fileManagerFile = uploadFile(inputPart, uploadedFileName);

            JSONUtil jsonUtil = new JSONUtil();
            request = new ItemTaskRequest();
            request.requestName = itemTaskRequestService.generateRequestName(UPLOAD_CATALOG_DATA);
            request.requestType = UPLOAD_CATALOG_DATA;
            request.argumentList.add(jsonUtil.serialize(fileManagerFile));
            request.status = ItemTaskRequest.STATUS_QUEUED;
            request.pkiDn = currentUserBT.getpkiDn();
            request = itemTaskRequestService.saveRequest(request);

            itemTaskRequestService.sendRequest(request);

            itemTaskRequestService.addInformationMessage(request.getId(), UPLOAD_CATALOG_DATA, "Process Catalog Upload Request was queued for processing.");
        } catch (Exception ioe) {
            String message = "File could not be uploaded: " + uploadedFileName + ": " + ioe.getMessage();
            this.logger.error(message);
            if (Objects.nonNull(request)) {
                if (Objects.nonNull(request.getId())) {
                    itemTaskRequestService.addErrorMessage(request.getId(), UPLOAD_CATALOG_DATA, message);
                    itemTaskRequestService.addException(request.getId(), UPLOAD_CATALOG_DATA, ioe);
                }
            }
            throw new ApplicationException("An error occurred while uploading the Catalog Data Spreadsheet '" + uploadedFileName + "'");
        }
        return fileManagerFile;
    }

    public void processUploadRequest(ItemTaskRequest request) {
        String id = request.getId();
        String category = UPLOAD_CATALOG_DATA;
        File importFile = null;
        try {
            FileManager fileManager = getFileManagerInfo(request);
            byte[] fileContents = fileManagerAdminService
                    .getFileContentsAsPrimitiveByte(fileManager.getId());
            String tempDirectory = System.getProperty("java.io.tmpdir");

            importFile = writeTempImportFile(fileManager.uploadedFileName, tempDirectory, fileContents);
            microservice.processUploadRequest(request.getId(), importFile.getAbsolutePath());
            fileManagerAdminService.removeFile(fileManager.getId());
        } catch (IOException ioe) {
            itemTaskRequestService.updateStatus(id, ItemTaskRequest.STATUS_ERROR);
            String message = "Error processing upload request.";
            request = itemTaskRequestService.addErrorMessage(id, category, message);
            request = itemTaskRequestService.addException(id, category, ioe);
            throw new ApplicationException(message, ioe);
        } finally {
            if (importFile != null) {
                boolean deleted = importFile.delete();
                if (!deleted) {
                    itemTaskRequestService.addErrorMessage(id, category,
                            "Temp file " + importFile.getAbsolutePath() + " could not be deleted.");
                }
            }
        }
    }

    private FileManager getFileManagerInfo(ItemTaskRequest request) throws IOException {
        String fileManagerJson = request.argumentList.get(0);
        JSONUtil jsonUtil = new JSONUtil();
        return jsonUtil.deserialize(fileManagerJson, FileManager.class);
    }

    private FileManager uploadFile(InputPart inputPart, String uploadedFileName) throws IOException {
        InputStream inputStream = inputPart.getBody(InputStream.class, null);
        byte[] content = IOUtils.toByteArray(inputStream);
        return fileManagerAdminService.uploadManaged(content, uploadedFileName);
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

    protected boolean contentIsValidSpreadsheet(byte[] content) {
        boolean isValidWorksheet = false;
        try {
            XSSFWorkbook workbook = openWorkbookFromByteArray(content);
            isValidWorksheet = validateColumns(workbook.getSheetAt(0));
            workbook.close();
        } catch (IOException e) {
            isValidWorksheet = false;
        }
        return isValidWorksheet;
    }

    protected XSSFWorkbook openWorkbookFromByteArray(byte[] content) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(content);
        // This is used to avoid a zip bomb error
        ZipSecureFile.setMinInflateRatio(0);
        XSSFWorkbook workbook = new XSSFWorkbook(bais);
        return workbook;
    }

    protected boolean validateColumns(XSSFSheet sheet) {
        List<String> columnNames = getWorksheetColumnNames(sheet);
        List<String> expectedColumnNames = getExpectedColumnNames();

        return columnNames.containsAll(expectedColumnNames);
    }

    protected List<String> getWorksheetColumnNames(XSSFSheet sheet) {
        List<String> columnNames = new ArrayList<>();
        Row row = sheet.getRow(0);
        Iterator<Cell> cellIterator = row.cellIterator();
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            if (cell.getCellType() != CellType.BLANK) {
                columnNames.add(cell.getStringCellValue());
            }
        }
        return columnNames;
    }

    protected List<String> getExpectedColumnNames() {
        List<String> expectedColumnNames = new ArrayList<>();
        expectedColumnNames.add("ITEM_SERIAL");
        expectedColumnNames.add("ITEM_ID");
        expectedColumnNames.add("MANUFACTURER_NM");
        expectedColumnNames.add("MANUF_CAT_NUM");
        expectedColumnNames.add("NDC");
        expectedColumnNames.add("LONG_ITEM_DESC");
        expectedColumnNames.add("SHORT_ITEM_DESC");
        expectedColumnNames.add("COMMODITY_CLS_NM");
        expectedColumnNames.add("BURDENED_PRICE_AMT");
        expectedColumnNames.add("IP_PACK_CD");
        expectedColumnNames.add("IP_PACK_QTY");
        expectedColumnNames.add("Abi");
        expectedColumnNames.add("Supplier Name");
        expectedColumnNames.add("ENTERPRISEPRODUCTIDENTIFIER");
        expectedColumnNames.add("MANUFACTURERNAME");
        expectedColumnNames.add("MANUFACTURERCATALOGNUMBER");
        return expectedColumnNames;
    }

}
