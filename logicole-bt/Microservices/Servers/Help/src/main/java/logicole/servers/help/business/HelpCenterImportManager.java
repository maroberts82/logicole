package logicole.servers.help.business;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.help.*;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.help.dao.*;
import org.apache.commons.io.FileUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@ApplicationScoped
public class HelpCenterImportManager extends BaseManager {
    private static final String SUCCESS = "{\"Success\": true}";

    private static final String IMPORT_TXT = "importHelpCenterContent, ";
    private static final String IO_EX_TXT = "IOException: ";

    @Inject
    JSONUtil jsonUtil;

    @Inject
    HelpAssetDao helpAssetDao;

    @Inject
    HelpAssetFormatDao helpAssetFormatDao;

    @Inject
    HelpContextMapDao helpContextMapDao;

    @Inject
    HelpFileManagerDao helpFileManagerDao;

    @Inject
    ReleaseDao releaseDao;

    public HelpCenterExportSummary getHelpCenterImportedSummary(String unmanagedFileRoot) {
        String summariesDirStr = ImportExportUtil.getImportedSummaryDir(unmanagedFileRoot);
        List<HelpCenterExportSummary> list = new ArrayList<>();
        try {
            list = ImportExportUtil.getHelpCenterImportExportSummaries(summariesDirStr, jsonUtil, logger);
        }
        catch (IOException ioex) {
            logger.error(ioex);
        }

        HelpCenterExportSummary currentSummary = null;
        for (HelpCenterExportSummary summary : list) {
            if ((currentSummary == null) || (summary.importDate.getTime() > currentSummary.importDate.getTime())) {
                currentSummary = summary;
            }
        }
        return currentSummary;
    }

    public List<HelpCenterExportSummary> getHelpCenterImportOptions(String sharedFileRoot) {
        List<HelpCenterExportSummary> options = new ArrayList<>();
        String summariesDirStr = ImportExportUtil.getExportedSummaryDir(sharedFileRoot);
        try {
            options = ImportExportUtil.getHelpCenterImportExportSummaries(summariesDirStr, jsonUtil, logger);
        }
        catch (IOException ioex) {
            logger.error(ioex);
        }
        return options;
    }

    public List<HelpCenterExportSummary> deleteExportedHelpCenterContent(String sharedFileRoot, HelpCenterExportSummary summary) {
        File summaryFile = new File(ImportExportUtil.getExportSummaryFilePath(sharedFileRoot, summary));
        File zipFile = new File(ImportExportUtil.getZipFilePath(sharedFileRoot, summary));
        FileUtils.deleteQuietly(summaryFile);
        FileUtils.deleteQuietly(zipFile);
        return getHelpCenterImportOptions(sharedFileRoot);
    }

    public String clearHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, String key) {
        PackageUploadHistory packageUploadHistory = HelpUtilities.getPackageUploadHistory(unmanagedFileRoot, jsonUtil, logger);
        PackageUploadSummary packageUploadSummary = HelpUtilities.getInprogressUploadSummary(packageUploadHistory, key);

        deleteAllHelpFilesAndRecords(unmanagedFileRoot, null);

        packageUploadSummary.status = PackageUploadSummary.COMPLETE;
        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);

        return SUCCESS;
    }

    public HelpCenterExportSummary importHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, HelpCenterExportSummary summary) {
        logger.info(IMPORT_TXT + "starting import process.");
        summary = ImportExportUtil.getNewImportSummary(summary);

        String zipFilePath = ImportExportUtil.getZipFilePath(sharedFileRoot, summary);

        try (FileInputStream fileIn = new FileInputStream(zipFilePath);
             ZipInputStream zipIn = new ZipInputStream(fileIn)) {

            releaseDao.forceDeleteAllReleases();
            deleteAllHelpFilesAndRecords(unmanagedFileRoot, summary);
            if (releaseDao.getRecordCount() > 0) {
                logger.warn(IMPORT_TXT + "Records remain in Release collection when all should have been deleted.");
            }
            if (helpAssetDao.getRecordCount() > 0) {
                logger.warn(IMPORT_TXT + "Records remain in HelpAsset collection when all should have been deleted.");
            }
            if (helpAssetFormatDao.getRecordCount() > 0) {
                logger.warn(IMPORT_TXT + "Records remain in HelpAssetFormat collection when all should have been deleted.");
            }

            writeImportSummaryFile(unmanagedFileRoot, summary);

            ZipEntry entry;
            while ((entry = zipIn.getNextEntry()) != null) {
                String entryName = entry.getName();

                switch (entryName) {
                    case ImportExportUtil.RELEASE_RECORDS_ENTRY:
                        this.insertReleaseRecords(zipIn, summary);
                        break;
                    case ImportExportUtil.HELP_ASSET_RECORDS_ENTRY:
                        this.insertHelpAssetRecords(zipIn, summary);
                        break;
                    case ImportExportUtil.HELP_ASSET_FORMAT_RECORDS_ENTRY:
                        this.insertHelpAssetFormatRecords(zipIn, summary);
                        break;
                    case ImportExportUtil.CONTEXT_MAP_RECORDS_ENTRY:
                        this.insertContextMapRecords(zipIn);
                        break;
                    case ImportExportUtil.FILE_MANAGER_RECORDS_ENTRY:
                        this.insertFileManagerRecords(zipIn);
                        break;
                    default:
                        try {
                            HelpUtilities.writeFile(unmanagedFileRoot, zipIn, entryName, summary, logger);
                            summary.importedFiles.add(entryName);
                        }
                        catch (Exception ex) {
                            logger.error(ex);
                        }
                }

                zipIn.closeEntry();
            }
        } catch (IOException ioex) {
            logger.warn(IO_EX_TXT + ioex.getMessage());
            summary.importDiscrepancies.add(IO_EX_TXT + ioex.getMessage());
        }
        summary.importInProgress = false;
        writeImportSummaryFile(unmanagedFileRoot, summary);
        logger.info(IMPORT_TXT+ "process complete");
        return summary;
    }

    private void deleteAllHelpFilesAndRecords(String unmanagedFileRoot, HelpCenterExportSummary summary) {
        helpAssetDao.forceDeleteAllHelpContent();
        helpAssetFormatDao.forceDeleteAllHelpAssetFormat();
        helpContextMapDao.forceDeleteAllHelpContextMaps();
        helpFileManagerDao.forceDeleteAllHelpFileManagers();
        deleteAllHelpFiles(unmanagedFileRoot, summary);
    }

    private void deleteAllHelpFiles(String unmanagedFileRoot, HelpCenterExportSummary summary) {
        try {
            File baseHelpFileDir = new File(ImportExportUtil.getHelFilesBasePath(unmanagedFileRoot));
            FileUtils.deleteDirectory(baseHelpFileDir);
        }
        catch(IOException ioex) {
            // Trap this exception and continue.  The presence of old files should not impact importing the new data.
            logger.warn(IMPORT_TXT + "Caught exception while attempting to delete help files: " + ioex.getMessage());
            if (summary != null) {
                summary.importDiscrepancies.add("Caught exception while attempting to delete help files: " + ioex.getMessage());
            }
        }
    }

    private void insertReleaseRecords(ZipInputStream zipIn, HelpCenterExportSummary summary) throws IOException {
        String data = HelpUtilities.getEntryAsString(zipIn);
        List<Release> releaseList = jsonUtil.deserializeList(data, Release[].class);

        logger.info("ImportHelpCenterContent, number of release records to import = " + releaseList.size());
        for (Release release : releaseList) {
            try {
                releaseDao.insert(release, false);
            }
            catch (RuntimeException rex) {
                logger.warn(IMPORT_TXT + "exception inserting release " + release.getId() + ", " + release.name + ", " + release.dirName + ", " + release.repoName);
                logger.error(rex);
            }
            summary.importedRelease.add("id = '" + release.getId() + "', release = '" + release.name + "', '" + release.dirName +  "', '" + release.repoName + "'");
        }
        logger.info(IMPORT_TXT + releaseList.size() + " Release records imported.");
    }

    private void insertHelpAssetRecords(ZipInputStream zipIn, HelpCenterExportSummary summary) throws IOException {
        String data = HelpUtilities.getEntryAsString(zipIn);
        List<HelpAsset> helpAssetList = jsonUtil.deserializeList(data, HelpAsset[].class);

        logger.info("ImportHelpCenterContent, number of HelpAsset records to import = " + helpAssetList.size());
        for (HelpAsset helpAsset : helpAssetList) {
            try {
                helpAssetDao.insert(helpAsset, false);
            }
            catch (RuntimeException rex) {
                logger.warn(IMPORT_TXT + "exception inserting " + helpAsset.getId() + ", " + helpAsset.name + ", " + helpAsset.status);
                logger.error(rex);
            }
            summary.importedHelpAsset.add("id = '" + helpAsset.getId() + "', assetId = '" + helpAsset.assetId + "', '" + helpAsset.name + "'");
        }
        logger.info(IMPORT_TXT + helpAssetList.size() + " HelpAsset records imported.");
    }

    private void insertHelpAssetFormatRecords(ZipInputStream zipIn, HelpCenterExportSummary summary) throws IOException {
        String data = HelpUtilities.getEntryAsString(zipIn);
        List<HelpAssetFormat> helpAssetFormatList = jsonUtil.deserializeList(data, HelpAssetFormat[].class);

        logger.info("ImportHelpCenterContent, number of HelpAssetFormat records to import = " + helpAssetFormatList.size());
        for (HelpAssetFormat helpAssetFormat : helpAssetFormatList) {
            try {
                helpAssetFormatDao.insert(helpAssetFormat, false);
            }
            catch (RuntimeException rex) {
                logger.warn(IMPORT_TXT + "exception inserting " + helpAssetFormat.assetId + ", " + helpAssetFormat.release + ", " + helpAssetFormat.status);
                logger.error(rex);
            }
            summary.importedHelpAssetFormat.add("id = '" + helpAssetFormat.getId() + "', assetId = '" + helpAssetFormat.assetId + "', '" + helpAssetFormat.release + "'");
        }
        logger.info(IMPORT_TXT + helpAssetFormatList.size() + " HelpAssetFormat records imported.");
    }

    private void insertContextMapRecords(ZipInputStream zipIn) throws IOException  {
        String data = HelpUtilities.getEntryAsString(zipIn);
        List<HelpContextMap> contextLMapList = jsonUtil.deserializeList(data, HelpContextMap[].class);
        int count = 0;
        logger.info("ImportHelpCenterContent, number of context map records to import = " + contextLMapList.size());
        for (HelpContextMap contextMap : contextLMapList) {
            try {
                helpContextMapDao.insert(contextMap, false);
                count++;
            }
            catch (RuntimeException rex) {
                logger.warn(IMPORT_TXT + "exception inserting " + contextMap.getId() + ", " + contextMap.appliesToState + ", " + contextMap.status);
                logger.error(rex);
            }
        }
        logger.info(IMPORT_TXT + count + " context map records imported.");
    }

    private void insertFileManagerRecords(ZipInputStream zipIn) throws IOException  {
        String data = HelpUtilities.getEntryAsString(zipIn);
        List<FileManager> fileManagerList = jsonUtil.deserializeList(data, FileManager[].class);
        int count = 0;
        logger.info("ImportHelpCenterContent, number of context map records to import = " + fileManagerList.size());

        for (FileManager fileManager : fileManagerList) {
            fileManager.isManaged = false;
            try {
                helpFileManagerDao.insert(fileManager, false);
                count++;
            }
            catch (RuntimeException rex) {
                logger.warn(IMPORT_TXT + "exception inserting " + fileManager.getId() + ", " + fileManager.filePath);
                logger.error(rex);
            }
        }
        logger.info(IMPORT_TXT + count + " fileManager records imported.");
    }

    private void writeImportSummaryFile(String unmanagedFileRoot, HelpCenterExportSummary summary) {
        try {
            String filePath = ImportExportUtil.getImportSummaryFilePath(unmanagedFileRoot, summary);
            File summaryFile = new File(filePath);
            String jsonStr = jsonUtil.serialize(summary);
            FileUtils.writeStringToFile(summaryFile, jsonStr);
        } catch (IOException ioex) {
            logger.error(ioex);
        }
    }

}
