package logicole.gateway.services.abi.stagingrequest;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ABiSpreadsheetUtility extends BaseManager {

    public static final String NEWLINE_WITH_TWO_TABS = "\r\t\t";

    public String getXForTrue(boolean flag) {
        return (flag) ? "X" : "";
    }

    public String unquote(String field) {
        if (field.startsWith("\"")) {
            field = field.substring(1);
        }
        if (field.endsWith("\"")) {
            field = field.substring(0, field.length() - 1);
        }
        return field;
    }

    public String buildTabbedValueLine(String[] dataArray) {
        StringBuilder sb = new StringBuilder(100);

        for (String value : dataArray) {
            sb.append(value);
            sb.append("\t");
        }

        sb.delete(sb.length() - 1, sb.length());
        sb.append("\r\n");
        return sb.toString();
    }
}
