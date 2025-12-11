package logicole.servers.report.business;

import java.util.Collection;

import javax.enterprise.context.ApplicationScoped;

import logicole.common.servers.business.BaseManager;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.data.JRBeanArrayDataSource;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@ApplicationScoped
public class InventoryReportManager extends BaseManager  implements IReportBaseManager {

	@Override
	public JRDataSource convertRawDataToReportData(String reportName,  Object rawDataSource) {
		JRDataSource dataSource = null;
		if ( rawDataSource instanceof Collection<?>)
			dataSource = new JRBeanCollectionDataSource((Collection<?>)rawDataSource);
		/*else 
		if ( rawDataSource instanceof Object[] )
			dataSource = new JRBeanArrayDataSource(( Object[]) rawDataSource); */

		return dataSource;
	}

}
