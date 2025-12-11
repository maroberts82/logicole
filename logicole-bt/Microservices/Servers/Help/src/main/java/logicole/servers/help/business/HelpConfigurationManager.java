package logicole.servers.help.business;

import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.help.dao.ConfigurationDao;

class HelpConfigurationManager extends BaseConfigurationManager {

    private static final String CACHE_SIZE_LIMIT = "cacheSizeLimit";
    private static final String CULLING_AGE_THRESHOLD_MIN = "cullingAgeThresholdMin";

    HelpConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    int getCacheSizeLimit() {
        String rawValue = getValue(CACHE_SIZE_LIMIT);
        return Integer.parseInt(rawValue);
    }

    int getCullingAgeThresholdMin() {
        String rawValue = getValue(CULLING_AGE_THRESHOLD_MIN);
        return Integer.parseInt(rawValue);
    }

}

