package logicole.servers.help.business;

import logicole.common.datamodels.help.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import org.apache.commons.io.FileUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.zip.ZipInputStream;

public class HelpUtilities {
    private static final String IO_EX_TXT = "IOException: ";

    public static PackageUploadSummary initiateUpload(String unmanagedFileRoot, HelpCenterRequest hcRequest, JSONUtil jsonUtil, ILogger logger) {
        PackageUploadHistory packageUploadHistory = HelpUtilities.getPackageUploadHistory(unmanagedFileRoot, jsonUtil, logger);
        PackageUploadSummary packageUploadSummary = null;
        for (PackageUploadSummary summary : packageUploadHistory.summaryList) {
            if (summary.uploadKey.equals(hcRequest.uploadKey)) {
                packageUploadSummary = summary;
            }
        }
        if (packageUploadSummary == null) {
            packageUploadSummary = new PackageUploadSummary();
            packageUploadSummary.uploadKey = hcRequest.uploadKey;
            packageUploadSummary.uploadType = hcRequest.uploadType;
            packageUploadSummary.ticket = hcRequest.ticket;
            packageUploadSummary.appArea = hcRequest.appArea;
            packageUploadSummary.filename = hcRequest.fileName;
            packageUploadHistory.summaryList.add(packageUploadSummary);
        }
        packageUploadSummary.status = PackageUploadSummary.INPROGRESS;
        packageUploadSummary.date = new Date();
        packageUploadSummary.dateTimeStr = new SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss").format(packageUploadSummary.date);

        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);
        return packageUploadSummary;
    }

    public static PackageUploadSummary getInprogressUploadSummary(PackageUploadHistory packageUploadHistory, String uploadKey) {
        PackageUploadSummary packageUploadSummary = null;

        for (PackageUploadSummary summary : packageUploadHistory.summaryList) {
            if (summary.uploadKey.equals(uploadKey)) {
                packageUploadSummary = summary;
            }
        }
        if ((packageUploadSummary == null) || !packageUploadSummary.status.equals(PackageUploadSummary.INPROGRESS)) {
            throw new ApplicationException("Did not find " + uploadKey + " in packageUploadHistory in-progress.");
        }
        return packageUploadSummary;
    }

    static public <T> T getJSONObj(JSONUtil jsonUtil, ILogger logger, String path, Class<T> clazz) {
        try {
            File file = new File(path);
            String jsonStr = FileUtils.readFileToString(file);
            return jsonUtil.deserialize(jsonStr, clazz);
        } catch (IOException ioex) {
            logger.error(ioex);
        }
        return null;
    }

    static void saveJSONFile(JSONUtil jsonUtil, ILogger logger, String path, Object obj) {
        try {
            File file = new File(path);
            String jsonStr = jsonUtil.serialize(obj);
            FileUtils.writeStringToFile(file, jsonStr);
        } catch (IOException ioex) {
            logger.error(ioex);
        }
    }

    static File writeFile(String unmanagedFileRoot, ZipInputStream zipIn, String fileName, HelpCenterExportSummary summary, ILogger logger) {
        return HelpUtilities.writeFile(unmanagedFileRoot, zipIn, fileName, summary, null, logger);
    }

    static File writeFile(String unmanagedFileRoot, ZipInputStream zipIn, String fileName, HelpCenterExportSummary summary, PackageFileData fileData, ILogger logger) {
        byte[] buffer = new byte[1024];
        File newFile = new File(ImportExportUtil.joinPathElements(unmanagedFileRoot, fileName));

        File fileDir = new File(newFile.getParent());
        if (!fileDir.exists() && !fileDir.mkdirs()) {
            logger.warn("Failed to create directory: " + fileDir.getAbsolutePath());
            if (summary != null) {
                summary.importDiscrepancies.add("Failed to create directory: " + fileDir.getAbsolutePath());
            }
        }

        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        try (FileOutputStream out = new FileOutputStream(newFile)) {
            int len;
            while ((len = zipIn.read(buffer)) > 0) {
                out.write(buffer, 0, len);
                out2.write(buffer, 0, len);
            }
            if (fileData != null) {
                fileData.fileHash = Arrays.hashCode(out2.toByteArray());
            }

        } catch (IOException ioex) {
            logger.warn(IO_EX_TXT + ioex.getMessage());
            if (summary != null) {
                summary.importDiscrepancies.add(IO_EX_TXT + ioex.getMessage());
            }
        }
        return newFile;
    }

    static String getEntryAsString(ZipInputStream zipIn) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = zipIn.read(buffer)) > 0) {
            baos.write(buffer, 0, len);
        }
        return baos.toString();
    }


    public static PackageUploadHistory getPackageUploadHistory(String unmanagedFileRoot, JSONUtil jsonUtil, ILogger logger) {
        String path = HelpUtilities.getPackageUploadHistoryPath(unmanagedFileRoot);
        PackageUploadHistory packageUploadHistory = HelpUtilities.getJSONObj(jsonUtil, logger, path, PackageUploadHistory.class);
        if (packageUploadHistory == null) {
            packageUploadHistory = new PackageUploadHistory();
        }
        return packageUploadHistory;
    }

    static String getPackageUploadDir(String unmanagedFileRoot) {
        return unmanagedFileRoot + "help" + File.separator + "pkg";
    }

    static String getPackageUploadHistoryPath(String unmanagedFileRoot) {
        return HelpUtilities.getPackageUploadDir(unmanagedFileRoot) + File.separator + "uploadHistory.json";
    }

    static void updatePackageUploadHistory(String unmanagedFileRoot, PackageUploadHistory packageUploadHistory, JSONUtil jsonUtil, ILogger logger) {
        String filePath = getPackageUploadHistoryPath(unmanagedFileRoot);
        HelpUtilities.saveJSONFile(jsonUtil, logger, filePath, packageUploadHistory);
    }


}
