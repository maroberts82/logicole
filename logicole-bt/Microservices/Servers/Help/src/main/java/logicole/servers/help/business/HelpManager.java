package logicole.servers.help.business;

import logicole.common.datamodels.help.HelpAsset;
import logicole.common.datamodels.help.HelpAssetFormat;
import logicole.common.datamodels.help.HelpContextMap;
import logicole.common.datamodels.help.HelpSearchCriteria;
import logicole.common.datamodels.help.Release;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.help.dao.*;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class HelpManager extends BaseManager {

    public static final String PUBLISHED = "Published";
    public static final String IN_DEVELOPMENT = "In Development";
    public static final String DELETED = "Deleted";

    public static final String ANY_VALUE = "Any";
    public static final String ASSET_TYPE_TOC = "TOC";

    public static final int PUB_OR_DEV = 1;
    public static final int PUB_ONLY = 2;

    public static final int MAX_UPLOAD_SIZE = 100000000;

    @Inject
    private ReleaseDao releaseDao;

    @Inject
    private HelpAssetDao helpAssetDao;

    @Inject
    private HelpAssetFormatDao helpAssetFormatDao;

    @Inject
    private HelpContextMapDao helpContextDao;

    private HelpConfigurationManager helpConfigurationManager;

    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = helpAssetDao;
        helpConfigurationManager = configurationManagerFactory.buildConfigurationManager();
    }

    @Override
    public CurrentUserBtRef getCurrentUser() {
        return this.requestData.getCurrentUserRef();
    }

    public int getCacheSizeLimit() {
        return helpConfigurationManager.getCacheSizeLimit();
    }

    public int getCullingAgeThresholdMin() {
        return helpConfigurationManager.getCullingAgeThresholdMin();
    }

    public List<Release> getReleaseList() {
        return releaseDao.getReleaseList();
    }

    public List<Release> updateReleaseList(List<Release> releaseList) {
        return releaseDao.updateReleaseList(releaseList);
    }


    public List<HelpAsset> getHelpAssetVersions(String assetId) {
        return helpAssetDao.getHelpAssetVersions(assetId);
    }

    public List<HelpAsset> getHelpAssetList(HelpSearchCriteria searchCriteria) {
        return helpAssetDao.getHelpAssetList(searchCriteria);
    }

    public HelpAsset saveHelpAsset(HelpAsset helpAsset) {
        return helpAssetDao.save(helpAsset);
    }

    public HelpAsset deleteHelpAsset(HelpAsset helpAsset) {
        return helpAssetDao.deleteHelpAsset(helpAsset);
    }

    public List<HelpAssetFormat> getHelpAssetFormatList(HelpSearchCriteria searchCriteria) {
        return helpAssetFormatDao.getHelpAssetFormatList(searchCriteria);
    }

    public HelpAssetFormat saveHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        return helpAssetFormatDao.save(helpAssetFormat);
    }

    public HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAsset) {
        return helpAssetFormatDao.deleteHelpAssetFormat(helpAsset);
    }




    public List<HelpContextMap> getAllHelpContextMaps() {
        return helpContextDao.getAllHelpContextMaps();
    }

    public List<HelpContextMap> getHelpContextMapList(String state, boolean exactState, int status) {
        String useState = state;
        if (!exactState) {
            useState = this.getBaseState(state);
        }
        List<HelpContextMap> list = helpContextDao.getHelpContextMapList(useState, status);
        list = this.getBestMapsForUser(list, state, status);
        return list;
    }

    public HelpContextMap updateHelpContextMap(HelpContextMap helpContextMap) {
        return helpContextDao.save(helpContextMap);
    }

    public HelpContextMap deleteHelpContextMap(HelpContextMap helpContextMap) {
        return helpContextDao.deleteHelpContextMap(helpContextMap);
    }

    private boolean mapAppliesToStatus(HelpContextMap map, int status) {
        if (status == PUB_ONLY) {
            return map.status.equals(PUBLISHED);
        } else if (status == PUB_OR_DEV) {
            return (map.status.equals(PUBLISHED) || map.status.equals(IN_DEVELOPMENT));
        } // else status == ANY_STATUS
        return true;
    }

    private String getBaseState(String state) {
        String[] segments = state.split("\\.");
        if (segments.length > 2) {
            return segments[0] + "." + segments[1];
        }
        return state;
    }

    private String getStateMinus1(String state) {
        String[] segments = state.split("\\.");
        StringBuilder sb = new StringBuilder(100);
        for (int i = 0; i < (segments.length - 2); i++) {
            sb.append(segments[i]).append(".");
        }
        sb.append("*");
        return sb.toString();
    }

    private List<HelpContextMap> getBestMapsForUser(List<HelpContextMap> mapList, String state, int status) {
        List<HelpContextMap> retList = new ArrayList<>();
        String[] segments = state.split("\\.");
        String s = state;

        for (int i = 0; i < segments.length; i++) {
            for (HelpContextMap map : mapList) {
                if (map.appliesToState.equals(s) && this.mapAppliesToStatus(map, status)) {
                    retList.add(map);
                }
            }
            s = this.getStateMinus1(s);
        }
        return retList;
    }

}
