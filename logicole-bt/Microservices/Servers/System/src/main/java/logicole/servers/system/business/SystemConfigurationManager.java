package logicole.servers.system.business;

import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.system.dao.ConfigurationDao;

public class SystemConfigurationManager extends BaseConfigurationManager {

    private static final String ADMIN_EMAIL_ADDRESS = "adminEmailAddress";
    private static final String EMAIL_HOST  = "emailHost";
    private static final String EMAIL_PORT = "emailPort";
    private static final String EMAIL_PROTOCOL  = "emailProtocol";
    private static final String EQUIPMENT_EMAIL_ENABLED  = "equipmentEmailEnabled";

    public SystemConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    public String getAdminEmailAddress() {
        return getValue(ADMIN_EMAIL_ADDRESS);
    }

    public String getEmailHost() {
        return getValue(EMAIL_HOST);
    }

    public String getEmailPort() {
        return getValue(EMAIL_PORT);
    }

    public String getEmailProtocol() {
        return getValue(EMAIL_PROTOCOL);
    }

    public boolean getEquipmentEmailEnabled() {
        String value = getValue(EQUIPMENT_EMAIL_ENABLED);
        return Boolean.getBoolean(value);
    }

}
