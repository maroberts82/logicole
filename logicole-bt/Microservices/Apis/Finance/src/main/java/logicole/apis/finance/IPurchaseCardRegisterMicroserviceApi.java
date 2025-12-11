package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.finance.purchasecard.ReconciliationHistory;
import logicole.common.datamodels.finance.purchasecard.ReconciliationPeriod;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/purchaseCardRegister")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPurchaseCardRegisterMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createPurchaseCardRegister")
    PurchaseCardRegister createPurchaseCardRegister(PurchaseCardRegister purchaseCardRegister);

    @GET
    @Path("/getPurchaseCardRegisterById")
    PurchaseCardRegister getPurchaseCardRegisterById(@QueryParam("id") String id);

    @POST
    @Path("/getPurchaseCardRegisterByRef")
    List<PurchaseCardRegister> getPurchaseCardRegisterByRef(PurchaseCardRef purchaseCardRef);

    @GET
    @Path("/getCurrentReconciliationPeriod")
    public ReconciliationPeriod getCurrentReconciliationPeriod(@QueryParam("purchaseCardId") String purchaseCardId);

    @GET
    @Path("/getReconciliationPeriods")
    List<ReconciliationPeriod> getReconciliationPeriods(@QueryParam("purchaseCardId") String purchaseCardId);

    @GET
    @Path("/getUnreconciledRegister")
    List<PurchaseCardRegister> getUnreconciledRegister(@QueryParam("purchaseCardId") String purchaseCardId);

    @GET
    @Path("/payment")
    PurchaseCardRegister reconcile(@QueryParam("registerId") String registerId, @QueryParam("amount") String amount);

    @GET
    @Path("/voidReconciliationHistory")
    ReconciliationHistory voidReconciliationHistory(@QueryParam("reconciliationHistoryId") String reconciliationHistoryId);

    @GET
    @Path("/disputeRegister")
    PurchaseCardRegister disputeRegister(@QueryParam("registerId") String registerId, @QueryParam("amount") String amount);

    @GET
    @Path("/updateStatementTotal")
    ReconciliationPeriod updateStatementTotal(@QueryParam("reconciliationPeriodId") String reconciliationPeriodId,
                                                     @QueryParam("amount") String amount);

    @GET
    @Path("/getReconciliationHistories")
    List<ReconciliationHistory> getReconciliationHistories(@QueryParam("purchaseCardRegisterId") String purchaseCardRegisterId);

    @GET
    @Path("/getRegisterForPeriod")
    List<PurchaseCardRegister> getRegisterForPeriod(@QueryParam("purchaseCardId") String purchaseCardId,
                                                    @QueryParam("periodId") String periodId);
}
