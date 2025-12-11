package logicole.servers.help.business;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.help.*;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.help.dao.*;
import org.apache.commons.io.FileUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@ApplicationScoped
public class ContentPackageManager extends BaseManager {
    private static final String IO_EX_TXT = "IOException: ";
    private static final String SUCCESS = "{\"Success\": true}";

    private static final Map<String, String> filenameHash = new HashMap<>();
    private static final Map<String, String> formatKeyMap = new HashMap<>();
    static {
        // Anything mapped to empty string is recognized, but not supported on Help Center.
        formatKeyMap.put("SXS",           "SXS");
        formatKeyMap.put("WF",            "WF");
        formatKeyMap.put("PDF",           "PDF");
        formatKeyMap.put("HTML",          "HTML");
        formatKeyMap.put("TNGGUIDE",      "HTML");
        formatKeyMap.put("XW",            "XW");
        formatKeyMap.put("TABLE",         "TABLE");
        formatKeyMap.put("FAQ",           "FAQ");
        formatKeyMap.put("IMG",           "IMG");
        formatKeyMap.put("TOC",           "TOC");
        formatKeyMap.put("VIDEOJSON",     "VIDEO");
        formatKeyMap.put("VIDEOFull",     "");
        formatKeyMap.put("PEJSON",        "PE");
        formatKeyMap.put("PEFull",        "");
        formatKeyMap.put("ELEARNINGJSON", "JKO");
        formatKeyMap.put("ELEARNINGFull", "");

        filenameHash.put("SXS.JSON",           "sxs.json");
        filenameHash.put("WF.XML",             "wf.xml");
        filenameHash.put("WF.JSON",            "wf.json");
        filenameHash.put("PDF.PDF",            "index.pdf");
        filenameHash.put("HTML.HTML",          "index.html");
        filenameHash.put("TNGGUIDE.HTML",      "index.html");
        filenameHash.put("XW.JSON",            "xw.json");
        filenameHash.put("TABLE.JSON",         "tbl.json");
        filenameHash.put("FAQ.JSON",           "faq.json");
        filenameHash.put("IMG.JSON",           "img.json");
        filenameHash.put("TOC.JSON",           "toc.json");
        filenameHash.put("VIDEOJSON.JSON",     "video.json");
        filenameHash.put("PEJSON.JSON",        "pe.json");
        filenameHash.put("ELEARNINGJSON.JSON", "jko.json");
    }

    @Inject
    JSONUtil jsonUtil;

    @Inject
    HelpAssetDao helpAssetDao;

    @Inject
    HelpAssetFormatDao helpAssetFormatDao;

    @Inject
    ReleaseDao releaseDao;

    @Inject
    HelpFileManagerDao helpFileManagerDao;

    public String clearUploadHistory(String unmanagedFileRoot, String key) {
        File uploadHistory = new File(HelpUtilities.getPackageUploadHistoryPath(unmanagedFileRoot));
        FileUtils.deleteQuietly(uploadHistory);
        return SUCCESS;
    }

    public void loadContentPackage(String unmanagedFileRoot, HelpCenterRequest hcRequest) {
        this.logger.info("Processing uploaded help content zip file " + hcRequest.fileName);

        PackageUploadHistory packageUploadHistory = HelpUtilities.getPackageUploadHistory(unmanagedFileRoot, jsonUtil, logger);
        PackageUploadSummary packageUploadSummary = HelpUtilities.getInprogressUploadSummary(packageUploadHistory, hcRequest.uploadKey);

        String uploadDir = HelpUtilities.getPackageUploadDir(unmanagedFileRoot);
        String zipFilePath = uploadDir + File.separator + hcRequest.fileName;
        ContentPackage pkgManifest = getManifest(zipFilePath);
        List<String> zipFileNames = new ArrayList<>();
        if (pkgManifest != null) {
            // Determine if content is split across multiple .zip files
            Pattern pattern = Pattern.compile("(.+)_(\\d+).zip");
            Matcher matcher = pattern.matcher(hcRequest.fileName);
            if (matcher.find()) {
                // Get all uploaded files with the same baseName.
                String baseName = matcher.group(1);
                File directory = new File(uploadDir);
                FilenameFilter textFilter = (dir, name) -> name.startsWith(baseName);
                File[] files = directory.listFiles(textFilter);
                if (files != null) {
                    for (File file : files) {
                        zipFileNames.add(file.getName());
                    }
                }
            } else {
                zipFileNames.add(hcRequest.fileName);
            }
        }
        else {
            this.logger.info("No manifest found in " +hcRequest.fileName);
            packageUploadSummary.comment = "No manifest found in .zip file";
        }

        if (zipFileNames.size() > 0) {
            loadContentPackage(unmanagedFileRoot, hcRequest, uploadDir, zipFileNames, pkgManifest, packageUploadHistory, packageUploadSummary);
        }

        packageUploadSummary.status = PackageUploadSummary.COMPLETE;
        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);
    }

    private void loadContentPackage(String unmanagedFileRoot,
                                    HelpCenterRequest hcRequest,
                                    String path,
                                    List<String> zipFileNames,
                                    ContentPackage pkgManifest,
                                    PackageUploadHistory packageUploadHistory,
                                    PackageUploadSummary packageUploadSummary) {

        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);

        List<Release> releases = releaseDao.getReleaseList();
        Map<String, String> fileLocationMap = new HashMap<>();
        for (ContentPackageEntry contentEntry : pkgManifest.contentList) {
            this.processContentEntry(fileLocationMap, contentEntry, packageUploadSummary, releases, hcRequest);
        }

        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);

        this.unpackFiles(unmanagedFileRoot, path, zipFileNames, hcRequest.nodeRefId, packageUploadHistory, packageUploadSummary, fileLocationMap);
    }

    private void unpackFiles(String unmanagedFileRoot, String uploadDir, List<String> zipFileNames, String nodeRefId, PackageUploadHistory packageUploadHistory, PackageUploadSummary packageUploadSummary, Map<String, String> fileLocationMap) {
        for (String zipFileName : zipFileNames) {
            this.unpackZipFile(unmanagedFileRoot, uploadDir, zipFileName, nodeRefId, packageUploadHistory, packageUploadSummary, fileLocationMap);
        }
    }

    private void unpackZipFile(String unmanagedFileRoot, String uploadDir, String zipFileName, String nodeRefId, PackageUploadHistory packageUploadHistory, PackageUploadSummary packageUploadSummary, Map<String, String> fileLocationMap) {
        String zipFilePath = uploadDir + File.separator + zipFileName;
        this.logger.info("Unpacking help content zip file " + zipFileName);

        try (FileInputStream fileIn = new FileInputStream(zipFilePath);
             ZipInputStream zipIn = new ZipInputStream(fileIn)) {

            ZipEntry entry;
            while ((entry = zipIn.getNextEntry()) != null) {
                String entryName = entry.getName();
                String serverPath = fileLocationMap.getOrDefault(entryName, null);
                if (!StringUtil.isEmptyOrNull(serverPath)) {
                    File file = HelpUtilities.writeFile(unmanagedFileRoot, zipIn, serverPath, null, logger);
                    FileManager fileMgr = new FileManager();
                    fileMgr.fileHash = 1;
                    fileMgr.filePath = File.separator + serverPath;
                    fileMgr.isManaged = false;
                    fileMgr.nodeId = nodeRefId;
                    fileMgr.uploadDateTime = new Date();
                    fileMgr.uploadedBy = this.getCurrentUser().pkiDn;
                    fileMgr.uploadedFileName = file.getName();

                    long actualSize = Files.size(Paths.get(file.getAbsolutePath()));
                    fileMgr.fileSize = (long) Math.ceil((double) actualSize / 1024);

                    helpFileManagerDao.insert(fileMgr);

                    packageUploadSummary.files.add(serverPath);
                    HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);
                }
            }
        }
        catch(IOException ioex) {
            logger.error(IO_EX_TXT + ioex.getMessage());
            packageUploadSummary.exceptions.add(ioex.getMessage());
            packageUploadSummary.status = "Error";
            HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);
        }
    }

    private ContentPackage getManifest(String zipFilePath) {
        try (FileInputStream fileIn = new FileInputStream(zipFilePath);
             ZipInputStream zipIn = new ZipInputStream(fileIn)) {

            ZipEntry entry;
            while ((entry = zipIn.getNextEntry()) != null) {
                if (entry.getName().equals("hcManifest")) {
                    String data = HelpUtilities.getEntryAsString(zipIn);
                    return jsonUtil.deserialize(data, ContentPackage.class);
                }
            }
        }
        catch(IOException ioex) {
            logger.warn(IO_EX_TXT + ioex.getMessage());
        }
        return null;
    }

    private void processContentEntry(Map<String, String> fileLocationMap,
                                     ContentPackageEntry contentEntry,
                                     PackageUploadSummary packageUploadSummary, List<Release> releases,
                                     HelpCenterRequest hcRequest) {
        HelpAsset helpAsset = createHelpAssetRecord(contentEntry.metaData, releases, packageUploadSummary, hcRequest.ticket, hcRequest.appArea);
        if (helpAsset != null) {
            packageUploadSummary.helpContentHash.put(helpAsset.assetId, helpAsset.name);
            hashFileLocations(helpAsset, fileLocationMap, contentEntry, releases, hcRequest.ticket);
        }
    }

    private HelpAsset createHelpAssetRecord(HelpAsset uploadedData,
                                            List<Release> releases,
                                            PackageUploadSummary packageUploadSummary,
                                            String ticket,
                                            String appArea) {
        // Check to see if we can reuse an existing HelpAsset record or if we need to create a new version.
        HelpAsset tgtHelpAsset;
        HelpAsset existingHelpAssetVer;
        HelpAsset devHelpAssetVer = null;
        HelpAsset pubHelpAssetVer = null;

        Release release = ContentPackageManager.getRelease(releases, uploadedData.release);
        if (release == null) {
            String msg = "No release found for '" + uploadedData.release + "'.  Asset '" + uploadedData.assetId + "' not imported.";
            packageUploadSummary.exceptions.add(msg);
            logger.warn(msg);
            return null;
        }
        // Make sure we use the proper release name, not the uploaded repository branch name.
        uploadedData.release = release.name;

        List<HelpAsset> existingRecords = helpAssetDao.getHelpAssetVersions(uploadedData.assetId);

        for (HelpAsset helpAsset : existingRecords) {
            if (helpAsset.release.equals(uploadedData.release)) {
                switch (helpAsset.status) {
                    case HelpManager.IN_DEVELOPMENT:
                        if (devHelpAssetVer != null) {
                            logger.warn("Multiple development versions of content found for assetID '" + uploadedData.assetId + "'.");
                        }
                        devHelpAssetVer = helpAsset;
                        break;
                    case HelpManager.PUBLISHED:
                        if (pubHelpAssetVer != null) {
                            logger.warn("Multiple published versions of content found for assetID '" + uploadedData.assetId + "'.");
                        }
                        pubHelpAssetVer = helpAsset;
                        break;
                    default:
                }
            }
        }

        existingHelpAssetVer = (StringUtil.isEmptyOrNull(ticket)) ? devHelpAssetVer : pubHelpAssetVer;
        boolean appAreaChanged = this.isAppAreaChanged(existingHelpAssetVer, appArea);
        String tgtStatus = (StringUtil.isEmptyOrNull(ticket)) ? HelpManager.IN_DEVELOPMENT : HelpManager.PUBLISHED;

        if ((existingHelpAssetVer != null) &&
             existingHelpAssetVer.name.equals(uploadedData.name) &&
             !appAreaChanged &&
             existingHelpAssetVer.status.equals(tgtStatus)) {

            // The underlying asset hasn't really changed.
            // Just keep the existing record.
            tgtHelpAsset = existingHelpAssetVer;
        }
        else {
            HelpAsset copyFromHelpAssetVer = (pubHelpAssetVer != null) ? pubHelpAssetVer : devHelpAssetVer;
            if (copyFromHelpAssetVer != null) {
                copyProperties(copyFromHelpAssetVer, uploadedData);
            }
            if (!StringUtil.isEmptyOrNull(appArea)) {
                uploadedData.appArea = appArea;
            }
            if (!StringUtil.isEmptyOrNull(ticket)) {
                uploadedData.ticket = ticket;
            }
            uploadedData.status = tgtStatus;
            if (existingHelpAssetVer != null) {
                helpAssetDao.deleteHelpAsset(existingHelpAssetVer);
            }
            tgtHelpAsset = helpAssetDao.insert(uploadedData);
        }
        return tgtHelpAsset;
    }

    private boolean isAppAreaChanged(HelpAsset existingHelpAsset, String appArea) {
        return (existingHelpAsset != null) &&
                !StringUtil.isEmptyOrNull(existingHelpAsset.appArea) &&
                !StringUtil.isEmptyOrNull(appArea);

    }

    private HelpAssetFormat createHelpAssetFormatRecord(HelpAsset helpAsset, String formatType, String ticket) {
        List<HelpAssetFormat> existingRecords = helpAssetFormatDao.getHelpAssetFormats(helpAsset.assetId, helpAsset.release, formatType);

        HelpAssetFormat existingHelpAssetFormat;
        HelpAssetFormat existingPubVer = null;
        HelpAssetFormat existingDevVer = null;

        for (HelpAssetFormat helpAssetFormat : existingRecords) {
            switch (helpAssetFormat.status) {
                case HelpManager.IN_DEVELOPMENT:
                    if (existingDevVer != null) {
                        logger.warn("Multiple development versions of content found for assetID '" + helpAsset.assetId + "'.");
                    }
                    existingDevVer = helpAssetFormat;
                    break;
                case HelpManager.PUBLISHED:
                    if (existingPubVer != null) {
                        logger.warn("Multiple published versions of content found for assetID '" + helpAsset.assetId + "'.");
                    }
                    existingPubVer = helpAssetFormat;
                    break;
                default:
            }
        }

        existingHelpAssetFormat = (StringUtil.isEmptyOrNull(ticket)) ? existingDevVer : existingPubVer;
        if (existingHelpAssetFormat != null) {
            helpAssetFormatDao.deleteHelpAssetFormat(existingHelpAssetFormat);
        }

        HelpAssetFormat tgtHelpAssetFormat = new HelpAssetFormat();
        tgtHelpAssetFormat.assetId = helpAsset.assetId;
        tgtHelpAssetFormat.release = helpAsset.release;
        tgtHelpAssetFormat.formatType = formatType;
        tgtHelpAssetFormat.show = true;
        tgtHelpAssetFormat.lastModifiedBy = "Upload";
        tgtHelpAssetFormat.ticket = (StringUtil.isEmptyOrNull(ticket)) ? null : ticket;
        tgtHelpAssetFormat.status = (StringUtil.isEmptyOrNull(ticket)) ? HelpManager.IN_DEVELOPMENT : HelpManager.PUBLISHED;
        tgtHelpAssetFormat = helpAssetFormatDao.insert(tgtHelpAssetFormat);
        return tgtHelpAssetFormat;
    }

    private void copyProperties(HelpAsset srcHelpAsset, HelpAsset tgtHelpAsset) {
        tgtHelpAsset.appliesToOrgIds = srcHelpAsset.appliesToOrgIds;
        tgtHelpAsset.appliesToRoleIds = srcHelpAsset.appliesToRoleIds;
        tgtHelpAsset.appArea = srcHelpAsset.appArea;
        tgtHelpAsset.description = srcHelpAsset.description;
    }

    private void hashFileLocations(HelpAsset helpAsset, Map<String, String> fileLocationMap, ContentPackageEntry contentEntry, List<Release> releases, String ticket) {
        for (String fileTypeKey : contentEntry.files.keySet()) {
            String displayFormatType = ContentPackageManager.formatKeyMap.get(fileTypeKey);

            if (!StringUtil.isEmptyOrNull(displayFormatType)) {
                HelpAssetFormat helpAssetFormat = createHelpAssetFormatRecord(helpAsset, displayFormatType, ticket);
                Release release = ContentPackageManager.getRelease(releases, helpAsset.release);
                if (release == null) {
                    logger.warn("Unexpected condition.  No release found for '"  + helpAsset.release + "'");
                }

                List<PackageFileData> fileList = contentEntry.files.get(fileTypeKey);
                for (PackageFileData fileData : fileList) {
                    String serverPath = ContentPackageManager.getServeFilePath(helpAsset, helpAssetFormat, release, fileTypeKey, displayFormatType, fileData, logger);
                    if (!StringUtil.isEmptyOrNull(serverPath)) {
                        fileLocationMap.put(fileData.filePath, serverPath);
                    }
                }
            }
            else {
                logger.warn("Unrecognized local key '" + fileTypeKey + "'");
            }
        }
    }
    static private Release getRelease(List<Release> releases, String rel) {
        if (rel.equals("master")) {
            // Content on the master branch is consider the baseline version,
            // so the path does not contain directory with the release name.
            rel = "";
        }
        for (Release release : releases) {
            if (release.name.equals(rel) || release.dirName.equals(rel) || release.repoName.equals(rel)) {
                return release;
            }
        }
        return null;
    }

    static private String getServeFilePath(HelpAsset helpAsset, HelpAssetFormat helpAssetFormat, Release release, String fileTypeKey, String displayFormatType, PackageFileData fileData, ILogger logger) {
        boolean isImageFile = ContentPackageManager.isImageFile(fileData.ext);
        String fileName = ContentPackageManager.getFileName(fileTypeKey, fileData, isImageFile);

        if (!StringUtil.isEmptyOrNull(fileName)) {
            String path = "help" + File.separator;
            path += (!StringUtil.isEmptyOrNull(release.dirName)) ? release.dirName + File.separator : "";
            path += ((helpAsset.assetId.length() >= 4) ? helpAsset.assetId.substring(0, 2) + File.separator + helpAsset.assetId.substring(2, 4) : helpAsset.assetId) + File.separator;
            path += displayFormatType + File.separator + helpAssetFormat.getId() + File.separator;
            path += (isImageFile) ? "images" + File.separator : "";
            return path + fileName;
        }
        else if (fileName == null) {
            logger.warn("Unsupported file name key, file type combination: '" + fileTypeKey + "+" + fileData.ext + "'");
        }
        return "";
    }


    static boolean isImageFile(String ext) {
        String extension = (ext != null) ? ext.toUpperCase() : "";
        return (extension .equals("PNG") || extension .equals("JPG") || extension .equals("JPEG") || extension .equals("GIF"));
    }

    static String getFileName(String key, PackageFileData fileData, boolean isImageFile) {
        if (isImageFile) {
            return fileData.filename;
        }
        String hashKey = key + "." + ((fileData.ext != null) ? fileData.ext.toUpperCase() : "");
        return ContentPackageManager.filenameHash.get(hashKey);
    }
}
