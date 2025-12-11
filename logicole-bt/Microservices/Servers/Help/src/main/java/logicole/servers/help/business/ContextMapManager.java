package logicole.servers.help.business;

import logicole.common.datamodels.help.*;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.help.dao.*;
import org.apache.commons.io.FileUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class ContextMapManager extends BaseManager {

    @Inject
    JSONUtil jsonUtil;

    @Inject
    HelpContextMapDao helpContextMapDao;

    public void loadContextMaps(String unmanagedFileRoot, HelpCenterRequest hcRequest) {
        this.logger.info("Processing uploaded context map JSON file " + hcRequest.fileName);
        PackageUploadHistory packageUploadHistory = HelpUtilities.getPackageUploadHistory(unmanagedFileRoot, jsonUtil, logger);
        PackageUploadSummary packageUploadSummary = HelpUtilities.getInprogressUploadSummary(packageUploadHistory, hcRequest.uploadKey);

        List<HelpContextMap> contextMapList = new ArrayList<>();

        try {
            String jsonFilePath = HelpUtilities.getPackageUploadDir(unmanagedFileRoot) + File.separator + hcRequest.fileName;
            File file = new File(jsonFilePath);
            String jsonStr = FileUtils.readFileToString(file);
            contextMapList = jsonUtil.deserializeList(jsonStr, HelpContextMap[].class);
        } catch (IOException ioex) {
            logger.error(ioex);
        }


        for (HelpContextMap helpContextMap : contextMapList) {
            HelpContextMap map = this.processContextMap(helpContextMap, hcRequest.ticket);
            if (map != null) {
                packageUploadSummary.contextMaps.add("map for " + map.appliesToState + ", assetId count = " + map.assetIds.size());
            }
        }

        packageUploadSummary.status = PackageUploadSummary.COMPLETE;
        HelpUtilities.updatePackageUploadHistory(unmanagedFileRoot, packageUploadHistory, jsonUtil, logger);
    }

    private HelpContextMap processContextMap(HelpContextMap uploadedContextMap,
                                             String ticket) {

        // Check to see if we can reuse an existing HelpAsset record or if we need to create a new version.
        HelpContextMap existingContextMapVer;
        HelpContextMap devContextMapVer = null;
        HelpContextMap pubContextMapVer = null;

        List<HelpContextMap> existingRecords = helpContextMapDao.getHelpContextMapList(uploadedContextMap.appliesToState, 0);

        for (HelpContextMap existingContextMap : existingRecords) {
            if (existingContextMap.appliesToState.equals(uploadedContextMap.appliesToState)) {
                switch (existingContextMap.status) {
                    case HelpManager.IN_DEVELOPMENT:
                        if (devContextMapVer != null) {
                            logger.warn("Multiple development versions of context map found for state '" + uploadedContextMap.appliesToState + "'.");
                        }
                        devContextMapVer = existingContextMap;
                        break;
                    case HelpManager.PUBLISHED:
                        if (pubContextMapVer != null) {
                            logger.warn("Multiple published versions of context map found for state '" + uploadedContextMap.appliesToState + "'.");
                        }
                        pubContextMapVer = existingContextMap;
                        break;
                    default:
                }
            }
        }

        existingContextMapVer = (StringUtil.isEmptyOrNull(ticket)) ? devContextMapVer : pubContextMapVer;
        String tgtStatus = (StringUtil.isEmptyOrNull(ticket)) ? HelpManager.IN_DEVELOPMENT : HelpManager.PUBLISHED;

        if (existingContextMapVer != null) {
            helpContextMapDao.deleteHelpContextMap(existingContextMapVer);
        }
        if (!StringUtil.isEmptyOrNull(ticket)) {
            uploadedContextMap.ticket = ticket;
        }
        uploadedContextMap.status = tgtStatus;
        uploadedContextMap._id = null;
        return helpContextMapDao.insert(uploadedContextMap);
    }
}
