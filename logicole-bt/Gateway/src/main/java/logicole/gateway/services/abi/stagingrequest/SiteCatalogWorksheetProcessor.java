package logicole.gateway.services.abi.stagingrequest;

import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.abi.AbiConfigurationService;
import logicole.gateway.services.product.ProductService;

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
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class SiteCatalogWorksheetProcessor {

    private static final String INFORMATION = "INFORMATION";
    private static final String ABOVE_THRESHOLD = "ABOVE THRESHOLD";
    private static final String BELOW_THRESHOLD = "BELOW_THRESHOLD";

    @Inject
    private ProductService productService;
    @Inject
    private ILogger logger;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private AbiConfigurationService abiConfigurationService;

    @Inject
    private LogAccumulator logAccumulator;

    public ABiManagerUploadFileBuilder createSpreadsheet(String category, StagingRequestQueueRecord requestRecord,
                                                         Integer minimumGroupSize, Integer minimumOrderSize,
                                                         Boolean mmcExists, ILogAccumulatorCallback flusher) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        String basename = "SiteCatalogNoABiRecord." + ((mmcExists) ? "mmcExists" : "mmcDoesntExist");
        String tempDirName = abiConfigurationService.getAbiTempDirectory();

        String filename = fileUtil.generateTempFilename(basename, "tsv", tempDirName);
        logAccumulator.addMessage(category, requestId, "Site Catalog No ABi Record Worksheet File: " + filename);
        String processLogFilename = fileUtil.generateTempFilename(basename + ".ProcessLog", "tsv", tempDirName);
        logAccumulator.addMessage(category, requestId, "Site Catalog No ABi Record Worksheet Process Log File: " + processLogFilename);

        Path filePath = Paths.get(filename);
        aBiManagerUploadFileBuilder.fileName = filename;
        Path logFilePath = Paths.get(processLogFilename);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE);
             BufferedWriter logWriter = Files.newBufferedWriter(logFilePath, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE)) {
            writeHeader(writer);
            writeLogHeader(logWriter);

            logArguments(category, requestId, logWriter, minimumGroupSize, minimumOrderSize, mmcExists);

            logAccumulator.addMessage(category, requestId, "Getting list of manufacturers.");

            List<String> manufacturerNames = productService.getDistinctManufacturerNames();
            logAccumulator.addMessage(category, requestId, "Number of Manufacturers: " +
                    manufacturerNames.size());

            String currentMfrGroup = "";
            for (String manufacturerName : manufacturerNames) {
                String thisMfrGroup = null;
                if (!StringUtil.isEmptyOrNull(manufacturerName)) {
                    thisMfrGroup = manufacturerName.substring(0, 1);


                    if (currentMfrGroup.compareTo(thisMfrGroup) != 0) {
                        String msg = "Processing manufacturer names starting with '" + thisMfrGroup + "'.";
                        logAccumulator.addMessage(category, requestId, msg);
                        writeLogDetails(logWriter, INFORMATION, msg);
                        currentMfrGroup = thisMfrGroup;
                    }
                }

                List<SiteCatalogRecord> siteCatalogRecords =
                        productService.getRecordsWithoutEnterpriseProductIdentifier(manufacturerName, mmcExists);
                long numRecords = siteCatalogRecords.size();
                writeLogDetails(logWriter, INFORMATION,
                        "Num records for Manufacturer " + manufacturerName + ": " + numRecords);
                if (numRecords == 0) {
                    continue;
                }
                sortSiteCatalogRecords(siteCatalogRecords);
                processManufacturerData(minimumGroupSize, minimumOrderSize, siteCatalogRecords,
                        writer, logWriter);
                flusher.flush();
            }


            logAccumulator.addMessage(category, requestId, "Site Catalog No ABi Record Worksheet generation is complete. Sending file to File Manager.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.exceptionFilename = processLogFilename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.SiteCatalogNoABiRecordWorksheet;
            logAccumulator.addMessage(category, requestId, "File is ready for download.");
            flusher.flush();

        } catch (IOException ex) {
            String message = "An error occurred while generating the Site Catalog No ABi Record Worksheet: " + ex.getMessage();
            logger.error(message);
            logAccumulator.addMessage(category, requestId, message);
            flusher.flush();
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private void sortSiteCatalogRecords(List<SiteCatalogRecord> siteCatalogRecords) {
        Collections.sort(siteCatalogRecords, (left, right) -> {
            int result;
            if ((left.ndc == null) && (right.ndc == null)) {
                result = 0;
            } else if ((left.ndc != null) && (right.ndc == null)) {
                result = -1;
            } else if ((left.ndc == null) && (right.ndc != null)) {
                result = 1;
            } else {
                result = left.ndc.compareTo(right.ndc);
            }
            if (result == 0) {
                if ((left.manufCatNum == null) && (right.manufCatNum == null)) {
                    result = 0;
                } else if ((left.manufCatNum != null) && (right.manufCatNum == null)) {
                    result = -1;
                } else if ((left.manufCatNum == null) && (right.manufCatNum != null)) {
                    result = 1;
                } else {
                    result = left.manufCatNum.compareTo(right.manufCatNum);
                }
            }
            return result;
        });
    }


    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);

        sb.append("manufacturerNm");
        sb.append("\t");
        sb.append("ndc");
        sb.append("\t");
        sb.append("manufCatNum");
        sb.append("\t");
        sb.append("Record Count");
        sb.append("\t");
        sb.append("Number of Sites");
        sb.append("\t");
        sb.append("Total Order Count");
        sb.append("\t");
        sb.append("Total Cost");
        sb.append("\t");
        sb.append("shortItemDesc");
        sb.append("\t");
        sb.append("productSeqId");
        sb.append("\t");
        sb.append("commodityClsNm");

        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeLogHeader(BufferedWriter logWriter) throws IOException {
        logWriter.write("Date/Time\tCategory\tMessage\tManufacturer" +
                "\tNDC\tMfr Catalog Number\tRecord Count\tNumber of Sites\tTotal Orders\tTotal Cost\r\n");
        logWriter.flush();
    }

    public void logArguments(String category, String requestId,
                             BufferedWriter logWriter, Integer minimumGroupSize,
                             Integer minimumOrderSize, Boolean mmcExists) throws IOException {
        String msg = "Minimum Order Count: " + minimumGroupSize;
        //abiSpreadsheetUtility.logMessage(category, requestId, msg);
        writeLogDetails(logWriter, INFORMATION, msg);

        msg = "Minimum Order Size: " + minimumOrderSize;
        //abiSpreadsheetUtility.logMessage(category, requestId, msg);
        writeLogDetails(logWriter, INFORMATION, msg);

        msg = "MMC ID Exists? " + mmcExists;
        //abiSpreadsheetUtility.logMessage(category, requestId, msg);
        writeLogDetails(logWriter, INFORMATION, msg);
    }

    private void processManufacturerData(Integer minimumGroupSize, Integer minimumOrderSize,
                                         List<SiteCatalogRecord> siteCatalogRecords,
                                         BufferedWriter writer,
                                         BufferedWriter logWriter) throws IOException {
        String currentLevel = null;
        Integer totalOrders = 0;
        int totalCost = 0;
        List<SiteCatalogRecord> groupRecords = new ArrayList<>();

        for (SiteCatalogRecord record : siteCatalogRecords) {
            String recordLevel = getRecordLevelString(record);
            if (currentLevel == null) {
                currentLevel = recordLevel;
            }

            if (!recordLevel.equals(currentLevel)) {
                processLevelBreak(minimumGroupSize, minimumOrderSize, writer, logWriter, groupRecords, totalOrders, totalCost);
                currentLevel = recordLevel;
                totalOrders = 0;
                totalCost = 0;
                groupRecords.clear();
            }
            totalOrders += record.orderCount;
            totalCost = totalCost + record.orderCost.getDoubleVal().intValue();
            groupRecords.add(record);
        }
        if (!groupRecords.isEmpty()) {
            processLevelBreak(minimumGroupSize, minimumOrderSize, writer, logWriter, groupRecords, totalOrders, totalCost);
        }
    }

    private void processLevelBreak(Integer minimumGroupSize, Integer minimumOrderSize,
                                   BufferedWriter writer, BufferedWriter logWriter,
                                   List<SiteCatalogRecord> groupRecords,
                                   Integer totalOrders, Integer totalCost) throws IOException {

        if ((totalOrders > minimumGroupSize) || (totalCost > minimumOrderSize)) {
            writeLogDetails(logWriter, ABOVE_THRESHOLD,
                    groupRecords,
                    totalOrders,
                    totalCost);

            writeDetails(writer, groupRecords, totalOrders, totalCost);
        } else {
            writeLogDetails(logWriter, BELOW_THRESHOLD,
                    groupRecords,
                    totalOrders,
                    totalCost);
        }
    }

    private String getRecordLevelString(SiteCatalogRecord record) {
        return record.manufacturerNm + "," + record.ndc + "," + record.manufCatNum;
    }

    private int getNumberOfSites(List<SiteCatalogRecord> records) {
        List<String> sites = new ArrayList<>();
        if (records != null) {
            records.forEach((record) -> {
                String site = record.siteDodaac;
                if (!sites.contains(site)) {
                    sites.add(site);
                }
            });
        }
        return sites.size();
    }

    private void writeLogDetails(BufferedWriter logWriter, String category, String message) throws IOException {
        logWriter.write(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()) + "\t" +
                category + "\t" +
                message +
                "\t\t\t\t\t\t\t" +
                "\r\n");
        logWriter.flush();
    }

    private void writeLogDetails(BufferedWriter logWriter, String category,
                                 List<SiteCatalogRecord> records,
                                 Integer totalOrders,
                                 Integer totalCost) throws IOException {

        SiteCatalogRecord record = records.get(0);
        String manufacturerName = record.manufacturerNm;
        String ndc = record.ndc;
        String manufacturerCatalogNumber = record.manufCatNum;

        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(category));
        sb.append("\t");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(manufacturerName));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(ndc));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(manufacturerCatalogNumber));
        sb.append("\t");
        sb.append(records.size());
        sb.append("\t");
        sb.append(getNumberOfSites(records));
        sb.append("\t");
        sb.append(totalOrders);
        sb.append("\t");
        sb.append(totalCost);

        sb.append("\r\n");
        String line = sb.toString();
        logWriter.write(line);
        logWriter.flush();
    }

    private void writeDetails(BufferedWriter writer, List<SiteCatalogRecord> records,
                              Integer totalOrders, Integer totalCost) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        SiteCatalogRecord record = records.get(0);
        if (!StringUtil.isEmptyOrNull(record.manufacturerNm)) {
            sb.append(StringUtil.doubleQuote(record.manufacturerNm));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.ndc)) {
            sb.append(StringUtil.doubleQuote(record.ndc));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.manufCatNum)) {
            sb.append(StringUtil.doubleQuote(record.manufCatNum));
        }
        sb.append("\t");
        sb.append(records.size());
        sb.append("\t");
        sb.append(getNumberOfSites(records));
        sb.append("\t");
        sb.append(totalOrders);
        sb.append("\t");
        sb.append(totalCost);
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.shortItemDesc)) {
            sb.append(StringUtil.doubleQuote(record.shortItemDesc));
        }
        sb.append("\t");
        if (null != record.productSeqId) {
            sb.append(StringUtil.doubleQuote(record.productSeqId.toString()));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.commodityClsNm)) {
            sb.append(StringUtil.doubleQuote(record.commodityClsNm));
        }

        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

}
