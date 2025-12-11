package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.validation.FinanceValidation;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/validation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceValidationMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findGroupById")
    FinanceValidationGroup findGroupById(@QueryParam("id") String id);

    @GET
    @Path("/findAllFinanceValidationGroups")
    List<FinanceValidationGroup> findAllFinanceValidationGroups();

    @GET
    @Path("/findAllFinanceValidation")
    List<FinanceValidation> findAllFinanceValidation();

    @POST
    @Path("/addFinanceValidationToGroup")
    FinanceValidationGroup addFinanceValidationToGroup(
            @QueryParam("groupId") String groupId, String validationId);

    @POST
    @Path("/removeFinanceValidationToGroup")
    FinanceValidationGroup removeFinanceValidationToGroup(
            @QueryParam("groupId") String groupId, String validationId);

    @POST
    @Path("/createGroup")
    FinanceValidationGroup createGroup(FinanceValidationGroup group);

    @POST
    @Path("/createValidation")
    FinanceValidation createValidation(FinanceValidation item);

    @POST
    @Path("/validateRequest")
    List<String> validateRequest(CommonFinanceRequest request);

    @POST
    @Path("/validateFundingSource")
    List<String> validateFundingSource(FundingSource fundingSource);

    @POST
    @Path("/validateAllFundingNodeTargets")
    FinanceValidationResponse validateAllFundingNodeTargets(FundingNode fundingNode);
}
