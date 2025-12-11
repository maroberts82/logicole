package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.AssemblageFinanceData;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeBalance;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeDTO;
import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.output.AuthorizedNode;
import logicole.common.datamodels.finance.referencedata.BudgetLineItem;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundingCategory;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceAdminMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCurrentFiscalYear")
    String getCurrentFiscalYear();

    @GET
    @Path("/getFinancialSystemFieldConfigListByType")
    List<FundingSourceFieldConfig> getFinancialSystemFieldConfigListByType(
            @QueryParam("financialSystemId") String financialSystemId,
            @QueryParam("fieldType") String fieldType);

    @GET
    @Path("/getFinancialSystemFieldConfigList")
    List<FundingSourceFieldConfig> getFinancialSystemFieldConfigList(
            @QueryParam("financialSystemId") String financialSystemId);

    @GET
    @Path("/getFinancialSystemById")
    FinancialSystem getFinancialSystemById(@QueryParam("financialSystemId") String financialSystemId);

    @GET
    @Path("/getSubAllocationHoldersBySiteFundCode")
    List<String> getSubAllocationHoldersBySiteFundCode(
            @QueryParam("orgId") String orgId,
            @QueryParam("financialSystemId") String financialSystemId,
            @QueryParam("mainAccountCode") String mainAccountCode,
            @QueryParam("fiscalYear") String fiscalYear,
            @QueryParam("duration") Integer duration,
            @QueryParam("fundCode") String fundCode);

    @GET
    @Path("/getFunctionalAreasByFinancialSystem")
    List<FunctionalArea> getFunctionalAreasByFinancialSystem(@QueryParam("financialSystemId") String financialSystemId);

    @GET
    @Path("/getFundCodesByFinancialSystem")
    List<FundCode> getFundCodesByFinancialSystem(@QueryParam("financialSystem") String financialSystem);

    @GET
    @Path("/getFundCodesBySiteMac")
    List<String> getFundCodesBySiteMac(@QueryParam("orgId") String orgId,
                                       @QueryParam("financialSystemId") String financialSystemId,
                                       @QueryParam("mainAccountCode") String mainAccountCode,
                                       @QueryParam("fiscalYear") String fiscalYear,
                                       @QueryParam("duration") Integer duration);

    @GET
    @Path("/getMainAccountCodesBySite")
    List<String> getMainAccountCodesBySite(@QueryParam("orgId") String orgId,
                                           @QueryParam("financialSystemId") String financialSystemId);

    @GET
    @Path("/getCommodityCodesByFinancialSystem")
    List<FundingCategory> getCommodityCodesByFinancialSystem(@QueryParam("financialSystem") String financialSystem);

    @GET
    @Path("/getCommodityByFinancialSystemType")
    List<CommodityCode> getCommodityByFinancialSystemType(@QueryParam("financialSystemId") String financialSystemId,
                                                          @QueryParam("commodityType") String commodityType);

    @GET
    @Path("/getCommodityCodeRefsByTransportation")
    List<CommodityCodeRef> getCommodityCodeRefsByTransportation(@QueryParam("financialSystemId") String financialSystemId);

    @POST
    @Path("/clearFundingSourceContinuation")
    FundingSourceContinuation clearFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation);

    @POST
    @Path("/createFundingSourceContinuation")
    FundingSourceContinuation createFundingSourceContinuation(@QueryParam("type") String type,
                                                              FundingSourceContinuation fundingSourceContinuation);

    @POST
    @Path("/extendFundingSourceContinuation")
    FundingSourceContinuation extendFundingSourceContinuation(@QueryParam("type") String type,
                                                              @QueryParam("priorId") String priorFundingSourceContinuationId,
                                                              FundingSourceContinuation fundingSourceContinuation);

    @GET
    @Path("/getActiveFundingSourceContinuation")
    FundingSourceContinuation getActiveFundingSourceContinuation();

    @GET
    @Path("/getFundingSourceContinuations")
    List<FundingSourceContinuation> getFundingSourceContinuations();

    @POST
    @Path("/updateFundingSourceContinuation")
    FundingSourceContinuation updateFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation);

    @GET
    @Path("/getMainAccountTypesBySiteMac")
    List<String> getMainAccountTypesBySiteMac(@QueryParam("orgId") String orgId,
                                              @QueryParam("financialSystemId") String financialSystemId,
                                              @QueryParam("mainAccountCode") String mainAccountCode);

    @GET
    @Path("/getDurationsBySiteMac")
    List<Integer> getDurationsBySiteMac(@QueryParam("orgId") String orgId,
                                        @QueryParam("financialSystemId") String financialSystemId,
                                        @QueryParam("mainAccountCode") String mainAccountCode);

    @POST
    @Path("/createFundingSource")
    FundingSource createFundingSource(FundingSourceWrapper wrapper);

    @POST
    @Path("/updateFundingSource")
    FundingSource updateFundingSource(FundingSourceWrapper fundingSource);

    @GET
    @Path("/getNewFundingSource")
    FundingSourceWrapper getNewFundingSource(@QueryParam("financialSystemId") String financialSystemId,
                                      @QueryParam("type") EFundingSourceType type,
                                      @QueryParam("subType") EFundingSourceSubType subType);

    @GET
    @Path("/getFundingSourceById")
    FundingSourceWrapper getFundingSourceById(@QueryParam("id") String id);

    @GET
    @Path("/getAllFundingSourceFiscalYears")
    List<String> getAllFundingSourceFiscalYears(@QueryParam("owingOrgId") List<String> owingOrgIds);

    @GET
    @Path("/getAllFundingSources")
    List<FundingSource> getAllFundingSources(@QueryParam("fiscalYear") String fiscalYear);

    @GET
    @Path("/getFundingNodesByFundingSource")
    List<FundingNode> getFundingNodesByFundingSource(@QueryParam("id") String id);

    @GET
    @Path("/getFundingNodeById")
    ProcessingBalance getFundingNodeById(@QueryParam("id") String id);

    @GET
    @Path("/getFundingNodeChildren")
    List<ProcessingBalance> getFundingNodeChildren(@QueryParam("id") String id);

    @GET
    @Path("/getParentProcessingBalance")
    ProcessingBalance getParentProcessingBalance(@QueryParam("childId") String childId);

    @GET
    @Path("/getAllowCreateFundingNodeConfigs")
    List<FundingNodeConfig> getAllowCreateFundingNodeConfigs(
            @QueryParam("financialSystem") String financialSystem);

    @GET
    @Path("/getFundingNodeConfigByType")
    FundingNodeConfig getFundingNodeConfigByType(
            @QueryParam("financialSystem") String financialSystem,
            @QueryParam("type") EFundingSourceType type,
            @QueryParam("subType") EFundingSourceSubType subType);

    @GET
    @Path("/getSubTypesByFinancialSystems")
    List<String> getSubTypesByFinancialSystems(@QueryParam("financialSystems") List<String> financialSystems);

    @GET
    @Path("/getAllFundingNodeFiscalYears")
    List<String> getAllFundingNodeFiscalYears(@QueryParam("nodeIds") List<String> nodes);

    @GET
    @Path("/getAllFundingNodes")
    List<FundingNode> getAllFundingNodes(@QueryParam("fiscalYear") String fiscalYear);

    @POST
    @Path(("/updateFundingNode"))
    ProcessingBalance updateFundingNode(FundingNode node);

    @POST
    @Path(("/createFundingNodeChild"))
    ProcessingBalance createFundingNodeChild(@QueryParam("id") String id, FundingNodeChild child);

    @POST
    @Path(("/updateFundingNodeChild"))
    ProcessingBalance updateFundingNodeChild(@QueryParam("id") String id, FundingNodeChild child);

    @POST
    @Path(("/addChildToFundingNode"))
    FundingNode addChildToFundingNode(@QueryParam("id") String id, FundingNodeChild child);

    @GET
    @Path("/getFundingNodesByBuyer")
    List<ProcessingBalance> getFundingNodesByBuyer(@QueryParam("id") String id);

    @DELETE
    @Path("/removeBuyerFromFund")
    FundingNode removeBuyerFromFund(@QueryParam("fundParentId") String fundParentId,
                                    @QueryParam("buyerOrgId") String buyerOrgId);

    @POST
    @Path("/updateBuyer")
    FundingNode updateBuyer(@QueryParam("id") String id, AuthorizedOrg buyer);

    @GET
    @Path("/getAuthorizedNodes")
    List<AuthorizedNode> getAuthorizedNodes(@QueryParam("organizationNodeId") String organizationNodeId);

    @POST
    @Path("/getAuthorizedNodes")
    List<AuthorizedNode> getAuthorizedNodes(@QueryParam("organizationNodeId") String organizationNodeId,
                                            @QueryParam("financialSystemId") String financialSystemId,
                                            CommodityCodeRef commodityCodeRef);

    @GET
    @Path("/getDefaultAuthorizedNode")
    AuthorizedNode getDefaultAuthorizedNode(@QueryParam("organizationNodeId") String organizationNodeId);

    @GET
    @Path("/setDefaultFund")
    FundingNode setDefaultFund(@QueryParam("orgId") String orgId,
                               @QueryParam("fundingChildId") String fundingChildId,
                               @QueryParam("resetFlag") String resetFlag);

    @GET
    @Path("/getNewChildFundingNodes")
    List<FundingNode> getNewChildFundingNodes(@QueryParam("parentNodeId") String parentNodeId,
                                              @QueryParam("count") int size);

    @GET
    @Path("/getExistingProjectOrgs")
    List<String> getExistingProjectOrgs(@QueryParam("parentNodeId") String parentNodeId);

    @GET
    @Path("/getNewParentNode")
    ProcessingBalance getNewParentNode(@QueryParam("fundingSourceId") String fundingSourceId);

    @POST
    @Path("/retireFund")
    ProcessingBalance retireFund(FundingNode node);

    @POST
    @Path("/unretireFund")
    ProcessingBalance unretireFund(FundingNode node);

    @POST
    @Path("checkFundingSourceIsDuplicate")
    boolean checkFundingSourceIsDuplicate(FundingSource fundingSource);

    @GET
    @Path(("/retireFundingSource"))
    FundingSource retireFundingSource(@QueryParam("id") String id);

    @GET
    @Path(("/unRetireFundingSource"))
    FundingSource unRetireFundingSource(@QueryParam("id") String id);

    @GET
    @Path(("/expireFundingSource"))
    FundingSource expireFundingSource(@QueryParam("id") String id);

    @GET
    @Path(("/getBusinessEventHistory"))
    List<BusinessEventHistory> getBusinessEventHistory(@QueryParam("searchString") String searchString);

    @GET
    @Path("/getBudgetLineItemByCode")
    BudgetLineItem getBudgetLineItemByCode(@QueryParam("code") String var1);

    @GET
    @Path("/getBudgetLineItemById")
    BudgetLineItem getBudgetLineItemById(@QueryParam("budgetLineItemId") String budgetLineItemId);
    @GET
    @Path("/getMemorandumFunds")
    List<FundingNodeDTO> getMemorandumFunds(@QueryParam("organizationNodeId") String organizationNodeId);

    @GET
    @Path("/getFundingNodesByOrgAndCostCenter")
    List<FundingNode> getFundingNodesByOrgAndCostCenter(@QueryParam("orgId") String orgId, @QueryParam("costCenter") String costCenter);

    @GET
    @Path("/getFundingNodesByOrgId")
    List<FundingNode> getFundingNodesByOrgId(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getFundingNodeOnly")
    FundingNode getFundingNodeOnly(@QueryParam("orgId") String id);

    @GET
    @Path("/getAssemblageFinanceData")
    List<AssemblageFinanceData> getAssemblageFinanceData(@QueryParam("organizationId") String organizationId,
                                                         @QueryParam("isLog") boolean isLog);

     @GET
    @Path("/getBalancesByChildId")
    List<FundingNodeBalance> getBalancesByChildId(@QueryParam("fundingNodeChildId") List<String> fundingNodeChildId);
}
