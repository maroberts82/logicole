package logicole.servers.help.business;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.help.*;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.help.dao.*;
import org.apache.commons.io.FileUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@ApplicationScoped
public class HelpCenterExportManager extends BaseManager {

    @Inject
    private HelpAssetDao helpAssetDao;

    @Inject
    private HelpAssetFormatDao helpAssetFormatDao;

    @Inject
    private HelpContextMapDao helpContextDao;

    @Inject
    private HelpFileManagerDao helpFileManagerDao;

    @Inject
    private ReleaseDao releaseDao;

    @Inject
    private JSONUtil jsonUtil;

    public HelpCenterExportSummary exportHelpCenterContent(String unmanagedFileRoot, String sharedFileRoot, HelpCenterExportSummary userValues) {
        HelpCenterExportSummary summary = ImportExportUtil.getNewExportSummary(userValues);
        writeExportSummaryFile(sharedFileRoot, summary);

        List<HelpAsset> assetList;
        List<HelpAssetFormat> assetFormatList;
        List<HelpContextMap> mapList;

        HelpSearchCriteria criteria = new HelpSearchCriteria();
        assetList = this.helpAssetDao.getHelpAssetList(criteria);
        assetFormatList = this.helpAssetFormatDao.getHelpAssetFormatList(criteria);
        mapList = this.helpContextDao.getAllPubOrDevMaps();

        List<Release> releaseList = this.releaseDao.getReleaseList();
        List<FileManager> fileManagerList = this.helpFileManagerDao.findAllHelpFileManagers();
        List<HelpAsset> exportHelpAssetList = new ArrayList<>(assetList);
        List<HelpAssetFormat> exportHelpAssetFormatList = new ArrayList<>(assetFormatList);
        List<FileManager> exportFileManagerList = new ArrayList<>();
        HashMap<String, HelpAssetFormat> exportFileIdHash = new HashMap<>();

        // Build a content hash using content.id as the key.
        for (HelpAssetFormat helpAssetFormat : exportHelpAssetFormatList) {
            String id = helpAssetFormat._id.toString();
            if (!exportFileIdHash.containsKey(id)) {
                exportFileIdHash.put(id, helpAssetFormat);
            } else {
                summary.exportDiscrepancies.add("HelpAssetFormat id '" + id + "' appears in the export file hash list more than once.");
            }
        }

        // Only export FileManager records if they are associated with a HelpAssetFormat object marked for export.
        // Use a regex to pull the help content id from the file path then check it against the hashed content.
        // Sample path for content: /filemanager/public/help/content/HTML/5e1de4ee6052397ae351d896/index.html
        // The regex is extracting the content Id; in this example "5e1de4ee6052397ae351d896".
        Pattern pattern = Pattern.compile("[\\\\|/]([a-zA-Z0-9]{20,})[\\\\|/]");
        for (FileManager fileManager : fileManagerList) {
            Matcher matcher = pattern.matcher(fileManager.filePath);
            if (matcher.find()) {
                String id = matcher.group(1);
                if (exportFileIdHash.containsKey(id)) {
                    exportFileManagerList.add(fileManager);
                }
            } else {
                summary.exportDiscrepancies.add("No DB id found in file path '" + fileManager.filePath + "'.");
            }
        }

        // Create zip file
        createExportZip(unmanagedFileRoot, sharedFileRoot, summary, releaseList, exportHelpAssetList, exportHelpAssetFormatList, mapList, exportFileManagerList);

        for (Release release : releaseList) {
            summary.exportedRelease.add("id = '" + release.getId() + "', name = '" + release.name + "', dirName = '" + release.dirName + "', repoName = '" + release.repoName + "'");
        }
        for (HelpAsset helpAsset : exportHelpAssetList) {
            summary.exportedHelpAsset.add("id = '" + helpAsset.getId() + "', assetId = '" + helpAsset.assetId + "', '" + helpAsset.name + "', '" + helpAsset.release + "' " + helpAsset.status + "'");
        }
        for (HelpAssetFormat helpAssetFormat : exportHelpAssetFormatList) {
            summary.exportedHelpAssetFormat.add("id = '" + helpAssetFormat.getId() + "', assetId = '" + helpAssetFormat.assetId + "', '" + helpAssetFormat.formatType + "', '" + helpAssetFormat.release + "', '" + helpAssetFormat.status + "'");
        }

        // Add summary of the records and files exported.
        summary.summaryCounts.add("Context map count = " + mapList.size());
        summary.summaryCounts.add("Original HelpAsset record count = " + assetList.size());
        summary.summaryCounts.add("Count of HelpAsset records marked for export = " + exportHelpAssetList.size());
        summary.summaryCounts.add("Original HelpAssetFormat record count = " + assetFormatList.size());
        summary.summaryCounts.add("Count of HelpAssetFormat records marked for export = " + exportHelpAssetFormatList.size());
        summary.summaryCounts.add("Original FileManager count = " + fileManagerList.size());
        summary.summaryCounts.add("Count of FileManagers marked for export = " + exportFileManagerList.size());
        summary.exportInProgress = false;
        writeExportSummaryFile(sharedFileRoot, summary);

        return summary;
    }

    private void createExportZip(String unmanagedFileRoot,
                                 String sharedFileRoot,
                                 HelpCenterExportSummary summary,
                                 List<Release> releaseList,
                                 List<HelpAsset> exportHelpAssetList,
                                 List<HelpAssetFormat> exportHelpAssetFormatList,
                                 List<HelpContextMap> mapList,
                                 List<FileManager> exportFileManagerList) {
        // Make sure the zip folder exists.
        checkZipDir(sharedFileRoot);
        String zipFileName = ImportExportUtil.getZipFilePath(sharedFileRoot, summary);
        File f = new File(zipFileName);
        try (FileOutputStream fileIn = new FileOutputStream(f);
             ZipOutputStream exportZipOut = new ZipOutputStream(fileIn)) {
            // Add Release records to the zip file.
            this.exportDBRecords(releaseList, ImportExportUtil.RELEASE_RECORDS_ENTRY, exportZipOut, summary);

            // Add HelpAsset records to the zip file.
            this.exportDBRecords(exportHelpAssetList, ImportExportUtil.HELP_ASSET_RECORDS_ENTRY, exportZipOut, summary);

            // Add HelpAssetFormat records to the zip file.
            this.exportDBRecords(exportHelpAssetFormatList, ImportExportUtil.HELP_ASSET_FORMAT_RECORDS_ENTRY, exportZipOut, summary);

            // Add HelpContextMap records to the zip file.
            this.exportDBRecords(mapList, ImportExportUtil.CONTEXT_MAP_RECORDS_ENTRY, exportZipOut, summary);

            // Add FileManager records to the zip file.
            this.exportDBRecords(exportFileManagerList, ImportExportUtil.FILE_MANAGER_RECORDS_ENTRY, exportZipOut, summary);

            // Add the files marked for export to the zip file.
            for (FileManager fileManager : exportFileManagerList) {
                this.addFileToZip(unmanagedFileRoot, fileManager, exportZipOut, summary);
            }
        } catch (IOException ex) {
            logger.error(ex);
        }
    }

    private void exportDBRecords(List<?> objectList, String listName, ZipOutputStream exportZipOut, HelpCenterExportSummary summary) {
        try {
            String records = jsonUtil.serialize(objectList);
            byte[] bytes = records.getBytes();
            ZipEntry entry = new ZipEntry(listName);
            exportZipOut.putNextEntry(entry);
            exportZipOut.write(bytes, 0, bytes.length);
        } catch (IOException ex) {
            summary.exportDiscrepancies.add("Exception adding entry to export zip file for serialized FileManager records: " + ex.getMessage());
        } finally {
            try {
                exportZipOut.closeEntry();
            } catch (IOException ex) {
                summary.exportDiscrepancies.add("Exception closing entry for serialized FileManager records: " + ex.getMessage());
            }
        }
    }

    private void addFileToZip(String unmanagedFileRoot, FileManager fileManager, ZipOutputStream exportZipOut, HelpCenterExportSummary summary) {
        String filePathStr = fileManager.filePath;
        // Remove the leading / or \ from the file path because it can
        // cause an issue when reading the .zip file on some systems.
        String char1 = filePathStr.substring(0,1);
        if (char1.equals("\\") || char1.equals("/")) {
        // This regex isn't working for Windows path delimiters.  Tried both "^[\\|/]" and "^[\\\\|/]"Not sure why.
        //if (filePathStr.matches("^[\\|/]")) {
            String oldFilePath = filePathStr;
            filePathStr = filePathStr.substring(1);
            logger.debug("exportHelpCenterContent converted file path from " + oldFilePath + " TO " + filePathStr);
        }
        String fullPath = ImportExportUtil.joinPathElements(unmanagedFileRoot, filePathStr);
        Path filePath = Paths.get(fullPath);
        File file = filePath.toFile();
        if (file.exists()) {
            try {
                ZipEntry e = new ZipEntry(filePathStr);
                exportZipOut.putNextEntry(e);

                byte[] bytes = FileUtils.readFileToByteArray(file);
                exportZipOut.write(bytes, 0, bytes.length);
                summary.exportedFiles.add(filePathStr);
            } catch (IOException ex) {
                summary.exportDiscrepancies.add("Exception adding entry to export zip file: " + ex.getMessage());
            } finally {
                try {
                    exportZipOut.closeEntry();
                } catch (IOException ex) {
                    summary.exportDiscrepancies.add("Exception closing entry when adding files to .zip: " + ex.getMessage());
                }
            }
        } else {
            summary.exportDiscrepancies.add("File not found: " + fileManager.filePath);
        }
    }

    private void checkZipDir(String sharedFileRoot) {
        String zipDirStr = ImportExportUtil.getExportedZipFileDir(sharedFileRoot);
        File zipDir = new File(zipDirStr);
        if (!zipDir.exists() && zipDir.mkdirs()) {
            logger.info("Created directory '" + zipDirStr + "'");
        }

    }

    private void writeExportSummaryFile(String sharedFileRoot, HelpCenterExportSummary summary) {
        try {
            String filePath = ImportExportUtil.getExportSummaryFilePath(sharedFileRoot, summary);
            File summaryFile = new File(filePath);
            String jsonStr = jsonUtil.serialize(summary);
            FileUtils.writeStringToFile(summaryFile, jsonStr);
        } catch (IOException ioex) {
            logger.error(ioex);
        }
    }
}
