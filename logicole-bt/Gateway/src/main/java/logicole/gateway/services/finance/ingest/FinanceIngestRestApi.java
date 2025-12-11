package logicole.gateway.services.finance.ingest;

import io.swagger.annotations.Api;
import logicole.common.datamodels.communications.finance.gfebs.GfebsIngestWrapper;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.POST;
import javax.ws.rs.Path;

@Api(tags = {"financeIngest"})
@ApplicationScoped
@Path("/financeIngest")
public class FinanceIngestRestApi extends ExternalRestApi<FinanceIngestService> {

    @POST
    @Path("/ingestGfebsWbs")
    public void ingestGfebsWbs(GfebsIngestWrapper gfebsIngestWrapper) {
        service.ingest(gfebsIngestWrapper);
    }


}
