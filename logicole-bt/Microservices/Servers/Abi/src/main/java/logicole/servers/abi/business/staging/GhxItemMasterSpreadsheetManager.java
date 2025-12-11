package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.product.ProductSeqIdInfo;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.MmcManager;
import logicole.servers.abi.business.staging.business.ABiStagingRequestQueueManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class GhxItemMasterSpreadsheetManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private MmcManager mmcManager;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private ABiStagingUtility spreadsheetUtility;

    public ABiManagerUploadFileBuilder buildGHXItemMasterSpreadsheet(StagingRequestQueueRecord requestRecord,
            List<ProductSeqIdInfo> productSeqIdInfoList) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        // 1. Run aggregation to get list of productSeqId/TotalOrderCost/TotalSiteCount
        // objects
        spreadsheetUtility.logMessage(category, requestRecord.requestId,
                "Getting Product Sequence ID Information List.");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = this.buildGHXItemMasterSpreadsheet(category,
                requestRecord.requestId, productSeqIdInfoList);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "Spreadsheet generation is complete.";

        stagingRequestQueueDao.update(requestRecord);
        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder buildGHXItemMasterSpreadsheet(String category, String requestId,
            List<ProductSeqIdInfo> productSeqIdInfoList) throws IOException, ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        this.logger.info("BuildSpreadsheet: Starting...");
        String filename = abiFileManager.generateTempFilename("GhxExport", "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        List<ProductSeqIdInfo> exceptionList = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE)) {
            writeHeader(writer);
            for (ProductSeqIdInfo row : productSeqIdInfoList) {
                Integer prodSeqId = row.productSeqId;
                AbiCatalogStaging stagingRecord = abiCatalogStagingDao
                        .findGhxRecordByMmcProductIdentifier(prodSeqId);
                if (stagingRecord != null) {
                    writeStagingRecord(writer, stagingRecord, row);
                } else {
                    Item mmcItem = mmcManager.getMmcItem(prodSeqId);
                    if (mmcItem != null) {
                        writeMmcProductRecord(writer, mmcItem, row);
                    } else {
                        this.logger.warn("BuildSpreadsheet: Could not find staging or product record for ProdSeqID: "
                                + prodSeqId);
                        exceptionList.add(row);
                    }
                }
            }
            spreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.GhxExport;
            if (!exceptionList.isEmpty()) {
                String exceptionFilename = filename.replace("GhxExport", "GhxExport.EXCEPTIONS");
                writeExceptionSpreadsheet(exceptionFilename, exceptionList);
                aBiManagerUploadFileBuilder.exceptionFilename = exceptionFilename;
            }

        } catch (IOException ex) {
            logger.error(
                    "An error occurred while generating the GHX Ongoing Data Export Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        this.logger.info("BuildSpreadsheet: Complete.");
        return aBiManagerUploadFileBuilder;
    }

    private void writeStagingRecord(BufferedWriter writer, AbiCatalogStaging stagingRecord, ProductSeqIdInfo row)
            throws IOException {
        List<String> mmcStringList = spreadsheetUtility.buildStringListFromIntegerList(stagingRecord.mmcProductIdentifiers);
        for (String mmcId : mmcStringList) {
            StringBuilder sb = new StringBuilder(100);
            sb.append(replaceNullWithEmptyString(stagingRecord.ghxProductIdentifier));
            sb.append("\t");
            sb.append(mmcId);
            sb.append("\t");
            sb.append("DOD");
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.ghxManufacturer)));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.manufacturerCatalogNumber)));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.longItemDescription)));
            sb.append("\t");
            sb.append(replaceNullWithEmptyString(stagingRecord.unspscCode));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.hcpcsCode)));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.hazardCode)));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(stagingRecord.latexCode)));
            sb.append("\t");
            sb.append(uppercaseText(replaceNullWithEmptyString(getYorNValue(stagingRecord.implant))));
            sb.append("\t");
            sb.append(row.siteCount);
            sb.append("\t");
            sb.append(row.orderCount);
            sb.append("\t");
            sb.append(row.orderCost);
            sb.append("\t");
            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        }
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("ghxRecordId");
        sb.append("\t");
        sb.append("providerItemNum");
        sb.append("\t");
        sb.append("facilityId");
        sb.append("\t");
        sb.append("mfrName");
        sb.append("\t");
        sb.append("mfrPartNum");
        sb.append("\t");
        sb.append("longItemDesc");
        sb.append("\t");
        sb.append("unspscCd");
        sb.append("\t");
        sb.append("hcpcsCd");
        sb.append("\t");
        sb.append("hazardCd");
        sb.append("\t");
        sb.append("latexFlag");
        sb.append("\t");
        sb.append("implantFlag");
        sb.append("\t");
        sb.append("Sites");
        sb.append("\t");
        sb.append("OrderCount");
        sb.append("\t");
        sb.append("OrderCost");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeMmcProductRecord(BufferedWriter writer, Item productRecord, ProductSeqIdInfo row)
            throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.mmcProductIdentifiers.get(0))));
        sb.append("\t");
        sb.append("DOD");
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.manufacturer)));
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.manufacturerCatalogNumber)));
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.longItemDescription)));
        sb.append("\t");
        sb.append("\t");
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.hazardCode)));
        sb.append("\t");
        sb.append(uppercaseText(replaceNullWithEmptyString(productRecord.latexCode)));
        sb.append("\t");
        sb.append("\t");
        sb.append(row.siteCount);
        sb.append("\t");
        sb.append(row.orderCount);
        sb.append("\t");
        sb.append(row.orderCost);
        sb.append("\t");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private Object replaceNullWithEmptyString(Object value) {
        if (value == null) {
            return "";
        } else {
            return value;
        }
    }

    private Object uppercaseText(Object objValue) {
        Object result = objValue;
        if (objValue.getClass() == String.class) {
            String strValue = (String) objValue;
            result = strValue.toUpperCase();
        }
        return result;
    }

    private String getYorNValue(String implant) {
        String result = null;
        if (implant != null) {
            if (implant.equalsIgnoreCase("yes")) {
                result = "Y";
            } else if (implant.equalsIgnoreCase("no")) {
                result = "N";
            }
        }
        return result;
    }

    private void writeExceptionSpreadsheet(String exceptionFilename, List<ProductSeqIdInfo> exceptionList)
            throws IOException {
        Path filePath = Paths.get(exceptionFilename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE)) {
            writeExceptionHeader(writer);
            for (ProductSeqIdInfo row : exceptionList) {
                writeExceptionRecord(writer, row);
            }
        }
    }

    private void writeExceptionHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("providerItemNum");
        sb.append("\t");
        sb.append("Sites");
        sb.append("\t");
        sb.append("OrderCount");
        sb.append("\t");
        sb.append("OrderCost");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeExceptionRecord(BufferedWriter writer, ProductSeqIdInfo row) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(replaceNullWithEmptyString(row.productSeqId));
        sb.append("\t");
        sb.append(row.siteCount);
        sb.append("\t");
        sb.append(row.orderCount);
        sb.append("\t");
        sb.append(row.orderCost);
        sb.append("\t");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
