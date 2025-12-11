package logicole.servers.report.business;

import net.sf.jasperreports.engine.JRDataSource;

public interface IReportBaseManager {
	public JRDataSource convertRawDataToReportData(String reportName, Object rawDataSource);
}
