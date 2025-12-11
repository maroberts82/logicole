package logicole.servers.abi.business.staging.business;

import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FieldArrayUtility extends BaseManager {
    @Inject
    ABiStagingUtility spreadsheetUtility;

    public String getStringValue(String[] fields, int fieldIndex) {
        if (fields.length > fieldIndex) {
            String field = fields[fieldIndex];
            if (field.equalsIgnoreCase("null")) {
                return null;
            } else {
                field = spreadsheetUtility.unquote(field).trim();
                if (StringUtil.isEmptyOrNull(field)) {
                    field = null;
                }
                return field;
            }
        } else {
            return null;
        }
    }

    public Double getDoubleValue(String[] fields, int fieldIndex) {
        if (fields.length > fieldIndex) {
            String field = fields[fieldIndex];
            if (StringUtil.isEmptyOrNull(field)) {
                return null;
            } else {
                return Double.parseDouble(field);
            }
        } else {
            return null;
        }
    }

    public static Integer getIntegerValue(String[] fields, int fieldIndex) {
        if (fields.length > fieldIndex) {
            String field = fields[fieldIndex];
            if (StringUtil.isEmptyOrNull(field)) {
                return null;
            } else {
                return Integer.parseInt(field);
            }
        } else {
            return null;
        }
    }

    public boolean allFieldsAreEmptyOrNull(String[] fields) {
        boolean allFieldsAreNull = true;
        for (String field : fields) {
            if (!StringUtil.isEmptyOrNull(field)) {
                allFieldsAreNull = false;
                break;
            }
        }
        return allFieldsAreNull;
    }
}
