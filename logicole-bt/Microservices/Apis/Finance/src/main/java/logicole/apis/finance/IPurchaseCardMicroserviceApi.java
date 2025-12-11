package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/purchaseCard")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPurchaseCardMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createPurchaseCard")
    PurchaseCard createPurchaseCard(PurchaseCard purchaseCard);

    @POST
    @Path("/updatePurchaseCard")
    PurchaseCard updatePurchaseCard(PurchaseCard purchaseCard);

    @GET
    @Path("/getPurchaseCardById")
    PurchaseCard getPurchaseCardById(@QueryParam("id") String id);

    @POST
    @Path("/getPurchaseCardByRef")
    List<PurchaseCard> getPurchaseCardsByRef(UserProfileRef userProfileRef);

    @GET
    @Path("/getPurchaseCardsBySearchText")
    List<PurchaseCard> getPurchaseCardsBySearchText(@QueryParam("searchText") String searchText, @QueryParam("userProfileId") String userProfileId);

    @GET
    @Path("/getActivePurchaseCards")
    List<PurchaseCardRef> getActivePurchaseCardsByFundingNode(@QueryParam("fundingNodeId") String fundingNodeId);

    @POST
    @Path("/getPurchaseCardsByOrg")
    List<PurchaseCard> getPurchaseCardsByOrg(OrganizationRef organizationRef);

    @GET
    @Path("/delete")
    void delete(@QueryParam("id") String id);

    @GET
    @Path("/getConfigurationValue")
    String getConfigurationValue(@QueryParam("configurationName") String configurationName);

    @POST
    @Path("/verifyApprovingOfficialHasValidCardCount")
    boolean verifyApprovingOfficialHasValidCardCount(List<String> approvingOfficialProfileIds, @QueryParam("_id") String purchaseCardId);

    @GET
    @Path("/getActiveCardsForApprovingOfficial")
    List<PurchaseCard> getActiveCardsForApprovingOfficial(@QueryParam("pkiDn") String profileId);
}
