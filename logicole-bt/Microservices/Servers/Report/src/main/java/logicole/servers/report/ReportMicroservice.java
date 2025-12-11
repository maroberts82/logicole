package logicole.servers.report;


import logicole.apis.report.IReportMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.report.ExportFileInfo;
import logicole.common.datamodels.report.ReportContainer;
import logicole.common.servers.servers.Microservice;
import logicole.servers.report.business.ReportManager;
import org.apache.commons.lang3.ArrayUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.ByteArrayOutputStream;


@ApplicationScoped
public class ReportMicroservice extends Microservice implements IReportMicroserviceApi {

    @Inject
    private ReportManager reportManager;

    public ReportMicroservice() {
        super("Report");
    }

	@PostConstruct
	@Override
	protected void postConstruct(){
		manager = reportManager;
	}

	@Override
    public ExportFileInfo generate(ReportContainer reportContainer) {
        return reportManager.generate(reportContainer);
    }

}
