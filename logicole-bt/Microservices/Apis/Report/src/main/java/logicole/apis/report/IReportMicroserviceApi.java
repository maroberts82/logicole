package logicole.apis.report;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.report.ExportFileInfo;
import logicole.common.datamodels.report.ReportContainer;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Map;


@Path("/report")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface IReportMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/generate")
    ExportFileInfo generate(ReportContainer reportContainer);
}
