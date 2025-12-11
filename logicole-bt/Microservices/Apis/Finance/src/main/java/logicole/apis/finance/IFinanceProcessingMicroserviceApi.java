package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.output.request.OutputDataRequest;
import logicole.common.datamodels.finance.request.RequestGroupProcessing;
import logicole.common.datamodels.finance.response.CommonFinanceResponse;
import logicole.common.datamodels.finance.response.ResponseGroup;
import logicole.common.general.exception.FinanceUpdateException;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/processing")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceProcessingMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/processRequestGroup")
    CommonFinanceResponse processRequestGroup(RequestGroupProcessing requestGroupProcessing) throws FinanceUpdateException;

    @POST
    @Path("/checkForNegativeFundsNotification")
    List<FundingNodeRef> checkForNegativeFundsNotification(List<ResponseGroup> responseGroups);

    @GET
    @Path("/getAllFinanceDecisionData")
    List<FinanceDecision> getAllFinanceDecisionData();

    @POST
    @Path("/insertOutputDataRequest")
    void insertOutputDataRequest(OutputDataRequest outputDataRequest);

}
