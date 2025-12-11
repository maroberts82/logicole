package logicole.servers.organization.business;

import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.organization.dao.ConfigurationDao;

public class OrganizationConfigurationManager extends BaseConfigurationManager {

    private static final String IS_FULL_RE_SYNC_ON = "isFullSyncOn";
    private static final String PROPERTY = "property";
    private static final String MAX_NODE_IMPORT_ATTACHMENT_SIZE_IN_BYTES = "maxNodeImportAttachmentSizeInBytes";

    OrganizationConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    public boolean isFullSyncOn() {
        String rawValue = getValue(IS_FULL_RE_SYNC_ON);
        return Boolean.parseBoolean(rawValue);
    }

    public Integer getMaxNodeImportAttachmentSize() {
        String rawValue = getValue(MAX_NODE_IMPORT_ATTACHMENT_SIZE_IN_BYTES);
        return Integer.valueOf(rawValue);
    }
}

