package logicole.servers.abi.business.item;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.abi.item.ItemTaskRequestDetail;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.SpreadsheetManager;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;

@ApplicationScoped
public class ItemUploadManager extends BaseManager {
//    @Inject
//    private ItemTaskRequestDao itemTaskRequestDao;
    @Inject
    private CatalogImportDataDao catalogImportDataDao;
    @Inject
    private SpreadsheetManager spreadsheetManager;
    @Inject
    private ItemTaskRequestManager itemTaskRequestManager;

    public ItemTaskRequest processUploadRequest(String requestId, String filePath) {
        String category = "UploadCatalogData";
        ItemTaskRequest request = null;
        File f = new File(filePath);
        request = itemTaskRequestManager.updateStatus(requestId, ItemTaskRequest.STATUS_PROCESSING);
        request = itemTaskRequestManager.addDetail(requestId, category, ItemTaskRequestDetail.INFORMATION,
                "opening file '" + f.getName() + "' (" + filePath + ")");
        try {
            Workbook workbook = spreadsheetManager.openWorkbook(filePath);
            if (Objects.isNull(workbook)) {
                String message = "Could not open spreadsheet";
                itemTaskRequestManager.addErrorMessage(requestId, category, message);
                throw new ApplicationException(message);
            }
            if (workbook.getNumberOfSheets() < 1) {
                String message = "Worksheet does not contain any sheets";
                itemTaskRequestManager.addErrorMessage(requestId, category, message);
                throw new ApplicationException(message);
            }
            Sheet sheet = workbook.getSheetAt(0);
            HashMap<Integer, String> columnNameLookup = spreadsheetManager.buildColumnNameLookup(sheet);
            request = itemTaskRequestManager.addDetail(requestId, category, ItemTaskRequestDetail.INFORMATION,
                    "Sheet " + sheet.getSheetName() + " contains " + sheet.getLastRowNum() + " rows.");
            Iterator<Row> rowIterator = sheet.rowIterator();
            int recordCount = 0;
            Date requestDate = new Date();
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                recordCount++;
                if (recordCount > 1) {
                    if ((recordCount % 10) == 0) {
                        request = itemTaskRequestManager.addDetail(requestId, category, ItemTaskRequestDetail.INFORMATION,
                                "Processing row " + recordCount);
                    }
                    HashMap<String, Object> cellDataLookup = spreadsheetManager.buildCellDataLookup(columnNameLookup, row);
                    CatalogImportData catalogImportData = new CatalogImportData();
                    catalogImportData.requestDate = requestDate;
                    catalogImportData.requestId = request.getId();
                    catalogImportData.requestName = request.requestName;
                    catalogImportData.isProcessed = false;

                    catalogImportData.itemSerial = spreadsheetManager.getStringValue(cellDataLookup.get("ITEM_SERIAL"));
                    catalogImportData.itemId = spreadsheetManager.getStringValue(cellDataLookup.get("ITEM_ID"));
                    catalogImportData.manufacturerName = spreadsheetManager.getStringValue(cellDataLookup.get("MANUFACTURER_NM"));
                    catalogImportData.manufacturerCatalogNumber = spreadsheetManager.getStringValue(cellDataLookup.get("MANUF_CAT_NUM"));
                    catalogImportData.ndc = spreadsheetManager.getStringValue(cellDataLookup.get("NDC"));
                    catalogImportData.longItemDescription = spreadsheetManager.getStringValue(cellDataLookup.get("LONG_ITEM_DESC"));
                    catalogImportData.shortItemDescription = spreadsheetManager.getStringValue(cellDataLookup.get("SHORT_ITEM_DESC"));
                    catalogImportData.commodityClassName = spreadsheetManager.getStringValue(cellDataLookup.get("COMMODITY_CLS_NM"));
//                    catalogImportData.burdenedPriceAmount = spreadsheetManager.getMonetaryValue(cellDataLookup.get("BURDENED_PRICE_AMT"));
                    catalogImportData.ipPackCode = spreadsheetManager.getStringValue(cellDataLookup.get("IP_PACK_CD"));

                    Object ipPackQtyVal = cellDataLookup.get("IP_PACK_QTY");
                    int ipPackQty = 0;
                    if (spreadsheetManager.isDoubleValue(ipPackQtyVal)) {
                        Double value = spreadsheetManager.getDoubleValue(ipPackQtyVal);
                        if (Objects.nonNull(value)) {
                            ipPackQty = value.intValue();
                        }
                    } else if (spreadsheetManager.isIntegerValue(ipPackQtyVal)) {
                        ipPackQty = spreadsheetManager.getIntegerValue(ipPackQtyVal);
                    } else {
                        String value = spreadsheetManager.getStringValue(ipPackQtyVal);
                        ipPackQty = Integer.parseInt(value);
                    }
                    catalogImportData.ipPackQuantity = ipPackQty;

                    Object burdenedPriceAmountObj = cellDataLookup.get("BURDENED_PRICE_AMT");

                    MonetaryValue burdenedPriceAmount = new MonetaryValue(0);
                    if (spreadsheetManager.isDoubleValue(burdenedPriceAmountObj)) {
                        Double value = spreadsheetManager.getDoubleValue(burdenedPriceAmountObj);
                        burdenedPriceAmount =  new MonetaryValue(value);
                    } else if (spreadsheetManager.isIntegerValue(burdenedPriceAmountObj)) {
                        burdenedPriceAmount = new MonetaryValue(spreadsheetManager.getIntegerValue(burdenedPriceAmountObj));
                    } else {
                        String value = spreadsheetManager.getStringValue(burdenedPriceAmountObj);
                        burdenedPriceAmount  = new MonetaryValue(value);
                    }
                    catalogImportData.burdenedPriceAmount = burdenedPriceAmount;
                    
                    catalogImportData.abiPackCode = spreadsheetManager.getStringValue(cellDataLookup.get("Abi"));
                    catalogImportData.supplierName = spreadsheetManager.getStringValue(cellDataLookup.get("Supplier Name"));
                    catalogImportData.enterpriseProductIdentifier = spreadsheetManager.getStringValue(cellDataLookup.get("ENTERPRISEPRODUCTIDENTIFIER"));
                    catalogImportData.abiManufacturerName = spreadsheetManager.getStringValue(cellDataLookup.get("MANUFACTURERNAME"));
                    catalogImportData.abiManufacturerCatalogNumber = spreadsheetManager.getStringValue(cellDataLookup.get("MANUFACTURERCATALOGNUMBER"));
                    catalogImportData.supplierItemIdentifier = spreadsheetManager.getStringValue(cellDataLookup.get("Supplier Item Identifier"));
                    catalogImportDataDao.insertNewRecord(catalogImportData);
                }
            }
            request = itemTaskRequestManager.addDetail(requestId, category, ItemTaskRequestDetail.INFORMATION,
                    "Spreadsheet data processing complete.");
            request = itemTaskRequestManager.updateStatus(requestId, ItemTaskRequest.STATUS_COMPLETE);

        } catch (IOException ioe) {
            String message = "Error processing upload request.";
            request = itemTaskRequestManager.addException(requestId, category, message, ioe);
            throw new ApplicationException(message, ioe);
        }
        return request;
    }
}
