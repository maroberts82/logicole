package logicole.common.datamodels.report;

import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.util.HashMap;
import java.util.Map;

public class ReportContainer {
    public String reportDir;
    public String reportName;
    public String reportType;
    public Map<String, Object> params = new HashMap<>();

    public ReportContainer() {
    }

    public ReportContainer(String reportDir, String reportName, String reportType, Map<String, Object> params, JRBeanCollectionDataSource jrBeanCollectionDataSource) {
        this.reportDir = reportDir;
        this.reportName = reportName;
        this.reportType = reportType;
        this.params = params;
    }
}
