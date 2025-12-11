package logicole.servers.help.business;

import com.fasterxml.jackson.core.JsonParseException;
import logicole.common.datamodels.help.HelpCenterExportSummary;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


class ImportExportUtil {

    private static final String ZIP_DIR_PATH = "help/exports/zip";
    private static final String EXPORT_SUMMARY_DIR_PATH = "help/exports/summary";
    private static final String IMPORT_SUMMARY_DIR_PATH = "help/imports/summary";
    private static final String HELP_SUB_DIR = "help";
    private static final String ZIP_EXTENSION = ".zip";
    private static final String JSON_EXTENSION = ".json";

    static final String RELEASE_RECORDS_ENTRY = "ReleaseRecords";
    static final String HELP_ASSET_RECORDS_ENTRY = "HelpAssetRecords";
    static final String HELP_ASSET_FORMAT_RECORDS_ENTRY = "HelpAssetFormatRecords";
    static final String CONTEXT_MAP_RECORDS_ENTRY = "HelpContextMapRecords";
    static final String FILE_MANAGER_RECORDS_ENTRY = "FileManagerRecords";

    private static final String ZIP_FILENAME_BASE = "helpCenterExport-";
    private static final String EXPORT_SUMMARY_FILENAME_BASE = "helpCenterExport-Summary-";
    private static final String IMPORT_SUMMARY_FILENAME_BASE = "helpCenterImport-Summary-";

    private ImportExportUtil() {
    }

    static String getHelFilesBasePath(String unmanagedFileRoot) {
        return joinPathElements(unmanagedFileRoot, HELP_SUB_DIR);
    }

    static String getExportedZipFileDir(String sharedFileRoot) {
        return joinPathElements(sharedFileRoot, ZIP_DIR_PATH);
    }

    static String getExportedSummaryDir(String sharedFileRoot) {
        return joinPathElements(sharedFileRoot, EXPORT_SUMMARY_DIR_PATH);
    }

    static String getImportedSummaryDir(String unmanagedFileRoot) {
        return joinPathElements(unmanagedFileRoot, IMPORT_SUMMARY_DIR_PATH);
    }

//    static String getRelativeTocJsonPath(HelpContent tocHelpContent) {
//        return TOC_DIR_PATH + tocHelpContent._id + TOC_JSON_FILE;
//    }
//
//    static String getFullTocJsonPath(String unmanagedFileRoot, HelpContent tocHelpContent) {
//        return joinPathElements(unmanagedFileRoot, ImportExportUtil.getRelativeTocJsonPath(tocHelpContent));
//    }

    static String getExportSummaryFilePath(String sharedFileRoot, HelpCenterExportSummary summary) {
        return joinPathElements(ImportExportUtil.getExportedSummaryDir(sharedFileRoot), summary.exportSummaryFilename);
    }

    static String getImportSummaryFilePath(String unmanagedFileRoot, HelpCenterExportSummary summary) {
        return joinPathElements(ImportExportUtil.getImportedSummaryDir(unmanagedFileRoot), summary.importSummaryFilename);
    }

    static String getZipFilePath(String sharedFileRoot, HelpCenterExportSummary summary) {
        return joinPathElements(ImportExportUtil.getExportedZipFileDir(sharedFileRoot), summary.zipFilename);
    }

    static String joinPathElements(String path1, String path2) {
        return Paths.get(path1, path2).toString();
    }

    static HelpCenterExportSummary getNewExportSummary(HelpCenterExportSummary userDefinedValues) {
        HelpCenterExportSummary summary = new HelpCenterExportSummary();
        summary.sourceEnv = userDefinedValues.sourceEnv;
        summary.release = userDefinedValues.release;
        summary.description = userDefinedValues.description;
        summary.summaryCounts = new ArrayList<>();
        summary.exportedRelease = new ArrayList<>();
        summary.exportedHelpAsset = new ArrayList<>();
        summary.exportedHelpAssetFormat = new ArrayList<>();
        summary.exportedFiles = new ArrayList<>();
        summary.exportDiscrepancies = new ArrayList<>();
        summary.importedRelease = new ArrayList<>();
        summary.importedHelpAsset = new ArrayList<>();
        summary.importedHelpAssetFormat = new ArrayList<>();
        summary.importedFiles = new ArrayList<>();
        summary.importDiscrepancies = new ArrayList<>();

        summary.exportInProgress = true;
        summary.exportDate = new Date();
        summary.exportDateTimeStr = new SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss").format(summary.exportDate);
        summary.exportSummaryFilename = EXPORT_SUMMARY_FILENAME_BASE + summary.exportDateTimeStr + JSON_EXTENSION;
        summary.zipFilename = ZIP_FILENAME_BASE + summary.exportDateTimeStr + ZIP_EXTENSION;

        summary.importInProgress = false;
        summary.importDate = null;
        summary.importDateTimeStr = "";
        summary.importSummaryFilename = "";

        return summary;
    }

    static HelpCenterExportSummary getNewImportSummary(HelpCenterExportSummary exportSummary) {
        HelpCenterExportSummary summary = new HelpCenterExportSummary();
        summary.sourceEnv = exportSummary.sourceEnv;
        summary.release = exportSummary.release;
        summary.description = exportSummary.description;
        summary.summaryCounts = exportSummary.summaryCounts;
        summary.exportedRelease = exportSummary.exportedRelease;
        summary.exportedHelpAsset = exportSummary.exportedHelpAsset;
        summary.exportedHelpAssetFormat = exportSummary.exportedHelpAssetFormat;
        summary.exportedFiles = exportSummary.exportedFiles;
        summary.exportDiscrepancies = exportSummary.exportDiscrepancies;
        summary.importedRelease = (exportSummary.importedRelease != null) ? exportSummary.importedRelease : new ArrayList<>();
        summary.importedHelpAsset = exportSummary.importedHelpAsset;
        summary.importedHelpAssetFormat = exportSummary.importedHelpAssetFormat;
        summary.importedFiles = exportSummary.importedFiles;
        summary.importDiscrepancies = exportSummary.importDiscrepancies;
        summary.zipFilename = exportSummary.zipFilename;

        summary.exportInProgress = exportSummary.exportInProgress;
        summary.exportDate = exportSummary.exportDate;
        summary.exportDateTimeStr = exportSummary.exportDateTimeStr;
        summary.exportSummaryFilename = exportSummary.exportSummaryFilename;

        summary.importDate = new Date();
        summary.importInProgress = true;
        summary.importDateTimeStr = new SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss").format(summary.importDate);
        summary.importSummaryFilename = IMPORT_SUMMARY_FILENAME_BASE + summary.importDateTimeStr + JSON_EXTENSION;

        return summary;
    }

    static List<HelpCenterExportSummary> getHelpCenterImportExportSummaries(String summariesDirStr, JSONUtil jsonUtil, ILogger logger) throws IOException {
        List<HelpCenterExportSummary> list = new ArrayList<>();
        File summariesDir = new File(summariesDirStr);
        if (!summariesDir.exists()) {
            if (!summariesDir.mkdirs()) {
                throw new RuntimeException("Unable to create summaries directory for Help Center Import/Export.");
            }
        }

        String[] arr = summariesDir.list();
        if (arr != null) {
            List<String> summaryFileNames = Arrays.asList(arr);
            for (String fileName : summaryFileNames) {
                File summaryFile = new File(summariesDirStr + File.separator + fileName);
                String summaryJsonStr = FileUtils.readFileToString(summaryFile);
                try {
                    HelpCenterExportSummary summary = jsonUtil.deserialize(summaryJsonStr, HelpCenterExportSummary.class);
                    list.add(summary);
                }
                catch (JsonParseException jpex) {
                    logger.error(jpex);
                }
                catch (Exception ex) {
                    // Adding the "over broad" Exception because deserialization is encountering errors that are not caught by JsonParseException.
                    logger.error(ex);
                }
            }
        }
        return list;
    }

}
