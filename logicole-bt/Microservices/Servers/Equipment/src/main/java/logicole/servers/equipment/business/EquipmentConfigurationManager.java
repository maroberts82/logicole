package logicole.servers.equipment.business;

import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.equipment.dao.ConfigurationDao;

import java.util.List;

class EquipmentConfigurationManager extends BaseConfigurationManager {

    private static final String EQUIPMENT_RECORD_UPLOADS_MAX_FILE_SIZE = "equipmentRecordUploadsMaxFilesize";
    private static final String DOC_TYPE = "documentType";

    EquipmentConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    Integer getEquipmentRecordUploadsMaxFileSize() {
        String rawValue = getValue(EQUIPMENT_RECORD_UPLOADS_MAX_FILE_SIZE);
        return Integer.valueOf(rawValue);
    }

    public List<String> getDocumentTypes() {
        String rawValue = getValue(DOC_TYPE);
        return StringUtil.convertCsvToList(rawValue, StringUtil.EIncludeEmpty.Yes);
    }
}
