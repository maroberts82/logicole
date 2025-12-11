package logicole.servers.abi.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.ABiConfigurationSettings;
import logicole.common.datamodels.abi.ConfigurationRecord;
import logicole.common.datamodels.abi.staging.Utility;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.UtilityDao;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ABiConfigurationManager extends BaseManager {
    // TODO put these in the config collection?
    private static final String GHX_AUTOMOVE_IS_ENABLED = "GhxAutomoveIsEnabled";
    private static final String GHX_AUTOMOVE_IS_ENABLED_DEFAULT = "false";

    private static final String SCRIPTPRO_AUTOMOVE_IS_ENABLED = "ScriptProAutomoveIsEnabled";
    private static final String SCRIPTPRO_AUTOMOVE_IS_ENABLED_DEFAULT = "false";

    private static final String DELTA_REQUEST_RETENTION = "DeltaRequestRetention";
    private static final String DELTA_REQUEST_RETENTION_DEFAULT = "365";

    private static final String STAGING_REQUEST_RETENTION = "StagingRequestRetention";
    private static final String STAGING_REQUEST_RETENTION_DEFAULT = "365";

    @Inject
    private UtilityDao utilityDao;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private ConfigurationManagerFactory configurationDataManager;

    private ABiConfigurationDataManager abiConfigurationManager;


    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  utilityDao;
        abiConfigurationManager = configurationDataManager.buildConfigurationManager();
    }

    public ABiConfigurationSettings getABiConfigurationSettings() {
        ABiConfigurationSettings settings = new ABiConfigurationSettings();

        Utility ghxAutomoveSetting = getSetting(GHX_AUTOMOVE_IS_ENABLED,
                GHX_AUTOMOVE_IS_ENABLED_DEFAULT, "Specifies whether GHX Delta Records should be " +
                        "automatically be moved to staging if possible.");
        settings.GhxAutomoveIsEnabled = objectMapper.getObject(ConfigurationRecord.class, ghxAutomoveSetting);

        Utility scriptproAutomoveSetting = getSetting(SCRIPTPRO_AUTOMOVE_IS_ENABLED,
                SCRIPTPRO_AUTOMOVE_IS_ENABLED_DEFAULT, "Specifies whether ScriptPro Delta Records should be " +
                        "automatically be moved to staging if possible.");
        settings.ScriptProAutomoveIsEnabled = objectMapper.getObject(ConfigurationRecord.class, scriptproAutomoveSetting);

        Utility deltaRequestRetentionSetting = getSetting(DELTA_REQUEST_RETENTION,
                DELTA_REQUEST_RETENTION_DEFAULT, "Specifies the minimum number of days to retain ABi Delta requests and " +
                        "the corresponding log files. This value can be between 30 and 365 days.");
        settings.DeltaRequestRetention = objectMapper.getObject(ConfigurationRecord.class, deltaRequestRetentionSetting);

        Utility stagingRequestRetentionSetting = getSetting(STAGING_REQUEST_RETENTION,
                STAGING_REQUEST_RETENTION_DEFAULT, "Specifies the minimum number of days to retain ABi Staging requests and " +
                        "the corresponding log files. This value can be between 30 and 365 days.");
        settings.StagingRequestRetention = objectMapper.getObject(ConfigurationRecord.class, stagingRequestRetentionSetting);

        return settings;
    }

    public boolean updateABiConfigurationSettings(ABiConfigurationSettings settings) {
        boolean isUpdated = false;
        if (settings != null) {
            if (updateSetting(GHX_AUTOMOVE_IS_ENABLED, settings.GhxAutomoveIsEnabled)) {
                isUpdated = true;
            }
            if (updateSetting(SCRIPTPRO_AUTOMOVE_IS_ENABLED, settings.ScriptProAutomoveIsEnabled)) {
                isUpdated = true;
            }
            if (updateSetting(DELTA_REQUEST_RETENTION, settings.DeltaRequestRetention)) {
                isUpdated = true;
            }
            if (updateSetting(STAGING_REQUEST_RETENTION, settings.StagingRequestRetention)) {
                isUpdated = true;
            }
        }
        return isUpdated;
    }

    private Utility getSetting(String settingKey, String defaultValue, String notes) {
        Utility setting = utilityDao.getConfigurationRecord(settingKey);
        if (setting == null) {
            setting = new Utility(settingKey, defaultValue, defaultValue, notes);
            utilityDao.insert(setting);
        }
        return setting;
    }

    private boolean updateSetting(String settingKey, ConfigurationRecord configRecord) {
        Utility setting = utilityDao.getConfigurationRecord(settingKey);
        boolean isUpdated = false;

        if (setting == null) {
            setting = new Utility();
            setting.rowType = "configuration";
            setting.key = settingKey;
            setting.defaultValue = configRecord.defaultValue;
        }
        if (stringChanged(configRecord.notes, setting.notes)) {
            setting.notes = configRecord.notes;
            isUpdated = true;
        }
        if (stringChanged(configRecord.value, setting.value)) {
            setting.value = configRecord.value;
            isUpdated = true;
        }
        if (stringChanged(configRecord.defaultValue, setting.defaultValue)) {
            setting.value = configRecord.defaultValue;
            isUpdated = true;
        }
        if (isUpdated) {
            utilityDao.update(setting);
        }
        return isUpdated;
    }

    private boolean stringChanged(String leftVal, String rightVal) {
        return !StringUtils.equals(leftVal, rightVal);
    }

    public List<Configuration> getAllConfigurations() {
        return abiConfigurationManager.getAllConfigurations();
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        return abiConfigurationManager
                .addUpdateConfiguration(configuration);
    }

    public Configuration getConfiguration(String id) {
        return abiConfigurationManager.getConfiguration(id);
    }

    public Configuration getConfigurationByName(String name) {
        return abiConfigurationManager.getConfigurationByName(name);
    }

    public String getUnmanagedPath() {
        return abiConfigurationManager.getConfigurationByName("fileManagerUnmanagedPath").value;
    }

    public String getGhxExtractUploadRelativePath() {
        return abiConfigurationManager.getConfigurationByName("etlGhxExtractUploadRelativePath").value;
    }

    public String getScriptProExtractUploadRelativePath() {
        return abiConfigurationManager.getConfigurationByName("etlScriptProExtractUploadRelativePath").value;
    }

    public String getItemResearchUploadRelativePath() {
        return abiConfigurationManager.getConfigurationByName("etlItemResearchExtractUploadRelativePath").value;
    }

    public String getAbiTempDirectory() {
        return abiConfigurationManager.getConfigurationByName("abiTempDirectory").value;
    }

    public List<String> getDocumentTypes() {
        Configuration config = getConfigurationByName("documentType");
        List<String> documentTypes = new ArrayList<>();
        if(config != null){
            documentTypes = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.Yes);
        }
        return documentTypes;
    }

}
