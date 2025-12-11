package logicole.gateway.services.finance;

import io.swagger.annotations.Api;
import logicole.common.datamodels.assemblage.AssemblageFinanceData;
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
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.organization.Organization;
import logicole.common.general.exception.FundingNodeValidationException;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"financeAdmin"})
@ApplicationScoped
@Path("/financeAdmin")
public class FinanceAdminRestApi extends ExternalRestApi<FinanceAdminService> {

    @GET
    @Path("/getCurrentFiscalYear")
    public String getCurrentFiscalYear() {
        return service.getCurrentFiscalYear();
    }

    @GET
    @Path("/getFinancialSystemFieldConfigListByType")
    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigListByType(
            @QueryParam("financialSystemId") String financialSystemId,
            @QueryParam("fieldType") String fieldType) {
        return service.getFinancialSystemFieldConfigListByType(financialSystemId, fieldType);

    }

    @GET
    @Path("/getFinancialSystemFieldConfigList")
    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigList(
            @QueryParam("financialSystemId") String financialSystemId) {
        return service.getFinancialSystemFieldConfigList(financialSystemId);

    }

    @GET
    @Path("/getFinancialSystemById")
    public FinancialSystem getFinancialSystemById(
            @QueryParam("financialSystem") String financialSystemId) {
        return service.getFinancialSystemById(financialSystemId);
    }

    @GET
    @Path("/getFinancialSystemByNodeId")
    public FinancialSystem getFinancialSystemByNodeId(
            @QueryParam("nodeId") String nodeId) {
        return service.getFinancialSystemByNodeId(nodeId);
    }

    @GET
    @Path("/getAvailableSiteNodes")
    public List<Organization> getAvailableSiteNodes() {
        return service.getAvailableSiteNodes();
    }

    @GET
    @Path("/getSubAllocationHoldersBySiteFundCode")
    public List<String> getSubAllocationHoldersBySiteFundCode(
            @QueryParam("siteNodeId") String siteNodeId,
            @QueryParam("mainAccountCode") String mainAccountCode,
            @QueryParam("fiscalYear") String fiscalYear,
            @QueryParam("duration") Integer duration,
            @QueryParam("fundCode") String fundCode) {
        return service.getSubAllocationHoldersBySiteFundCode(siteNodeId, mainAccountCode, fiscalYear, duration, fundCode);
    }

    @GET
    @Path("/getFundCodesByFinancialSystem")
    public List<FundCode> getFundCodesByFinancialSystem(@QueryParam("financialSystemId") String financialSystemId) {
        return service.getFundCodesByFinancialSystem(financialSystemId);
    }

    @GET
    @Path("/getFunctionalAreasByFinancialSystem")
    public List<FunctionalArea> getFunctionalAreasByFinancialSystem(
            @QueryParam("financialSystemId") String financialSystemId) {
        return service.getFunctionalAreasByFinancialSystem(financialSystemId);
    }

    @GET
    @Path("/getFundCodesBySiteMac")
    public List<String> getFundCodesBySiteMac(@QueryParam("siteNodeId") String siteNodeId,
                                              @QueryParam("mainAccountCode") String mainAccountCode,
                                              @QueryParam("fiscalYear") String fiscalYear,
                                              @QueryParam("duration") Integer duration) {
        return service.getFundCodesBySiteMac(siteNodeId, mainAccountCode, fiscalYear, duration);
    }

    @GET
    @Path("/getMainAccountCodesBySite")
    public List<String> getMainAccountCodesBySite(@QueryParam("siteNodeId") String siteNodeId) {
        return service.getMainAccountCodesBySite(siteNodeId);
    }

    @GET
    @Path("/getCommodityCodesByFinancialSystem")
    public List<FundingCategory> getCommodityCodesByFinancialSystem(@QueryParam("financialSystem") String financialSystem) {
        return service.getCommodityCodesByFinancialSystem(financialSystem);
    }

    @GET
    @Path("/getCommodityByFinancialSystemType")
    public List<CommodityCode> getCommodityByFinancialSystemType(@QueryParam("financialSystemId") String financialSystemId,
                                                                 @QueryParam("commodityType") String commodityType) {
        return service.getCommodityByFinancialSystemType(financialSystemId, commodityType);
    }

    @GET
    @Path("/getCommodityCodeRefsByTransportation")
    public List<CommodityCodeRef> getCommodityCodeRefsByTransportation(@QueryParam("financialSystemId") String financialSystemId) {
        return service.getCommodityCodeRefsByTransportation(financialSystemId);
    }

    @POST
    @Path("/clearFundingSourceContinuation")
    public FundingSourceContinuation clearFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation) {
        return service.clearFundingSourceContinuation(fundingSourceContinuation);
    }

    @POST
    @Path("/createFundingSourceContinuation")
    public FundingSourceContinuation createFundingSourceContinuation(
            @QueryParam("type") String type,
            FundingSourceContinuation fundingSourceContinuation) {
        return service.createFundingSourceContinuation(type, fundingSourceContinuation);
    }

    @POST
    @Path("/extendFundingSourceContinuation")
    public FundingSourceContinuation extendFundingSourceContinuation(
            @QueryParam("type") String type,
            @QueryParam("priorId") String priorFundingSourceContinuationId,
            FundingSourceContinuation fundingSourceContinuation) {
        return service.extendFundingSourceContinuation(type, priorFundingSourceContinuationId, fundingSourceContinuation);
    }

    @GET
    @Path("/getActiveFundingSourceContinuation")
    public FundingSourceContinuation getActiveFundingSourceContinuation() {
        return service.getActiveFundingSourceContinuation();
    }

    @GET
    @Path("/getFundingSourceContinuations")
    public List<FundingSourceContinuation> getFundingSourceContinuations() {
        return service.getFundingSourceContinuations();
    }

    @POST
    @Path("/updateFundingSourceContinuation")
    public FundingSourceContinuation updateFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation) {
        return service.updateFundingSourceContinuation(fundingSourceContinuation);
    }

    @GET
    @Path("/getMainAccountTypesBySiteMac")
    public List<String> getMainAccountTypesBySiteMac(@QueryParam("siteNodeId") String siteNodeId,
                                                     @QueryParam("mainAccountCode") String mainAccountCode) {
        return service.getMainAccountTypesBySiteMac(siteNodeId, mainAccountCode);
    }

    @GET
    @Path("/getDurationsBySiteMac")
    public List<Integer> getDurationsBySiteMac(@QueryParam("siteNodeId") String siteNodeId,
                                               @QueryParam("mainAccountCode") String mainAccountCode) {
        return service.getDurationsBySiteMac(siteNodeId, mainAccountCode);
    }

    @POST
    @Path("/createFundingSource")
    public FundingSource createFundingSource(FundingSourceWrapper wrapper) {
        return service.createFundingSource(wrapper);
    }

    @POST
    @Path("/updateFundingSource")
    public FundingSource updateFundingSource(FundingSourceWrapper wrapper) {
        return service.updateFundingSource(wrapper);
    }

    @GET
    @Path("/getNewFundingSource")
    public FundingSourceWrapper getNewFundingSource(@QueryParam("siteNodeId") String siteNodeId,
                                             @QueryParam("type") String type,
                                             @QueryParam("subType") String subType) {
        EFundingSourceType fundingSourceType = EFundingSourceType.valueOf(type);
        return service.getNewFundingSource(siteNodeId, fundingSourceType, EFundingSourceSubType.fromDisplayText(subType));
    }

    @GET
    @Path("/getFundingSourceById")
    public FundingSourceWrapper getFundingSourceById(@QueryParam("id") String id) {
        return service.getFundingSourceById(id);
    }

    @GET
    @Path("/getAllFundingSourceFiscalYears")
    public List<String> getAllFundingSourceFiscalYears() {
        return service.getAllFundingSourceFiscalYears();
    }

    @GET
    @Path("/getAllFundingSources")
    public List<FundingSource> getAllFundingSources(@QueryParam("fiscalYear") String fiscalYear) {
        return service.getAllFundingSources(fiscalYear);
    }

    @GET
    @Path(("/getFundingNodesByFundingSource"))
    public List<FundingNode> getFundingNodesByFundingSource(@QueryParam("id") String id) {
        return service.getFundingNodesByFundingSource(id);
    }

    @GET
    @Path("/getFundingNodeById")
    public ProcessingBalance getFundingNodeById(@QueryParam("id") String id) {
        return service.getFundingNodeById(id);
    }

    @GET
    @Path("/getFundingNodeChildren")
    public List<ProcessingBalance> getFundingNodeChildren(@QueryParam("id") String id) {
        return service.getFundingNodeChildren(id);
    }

    @GET
    @Path("/getParentProcessingBalance")
    public ProcessingBalance getParentProcessingBalance(@QueryParam("childId") String childId) {
        return service.getParentProcessingBalance(childId);
    }

    @GET
    @Path("/getAllowCreateFundingNodeConfigs")
    public List<FundingNodeConfig> getAllowCreateFundingNodeConfigs() {
        return service.getAllowCreateFundingNodeConfigs();
    }

    @GET
    @Path("/getFundingNodeConfigByType")
    public FundingNodeConfig getFundingNodeConfigByType(@QueryParam("financialSystemId") String financialSystemId,
                                                        @QueryParam("type") String type,
                                                        @QueryParam("subType") String subType) {
        EFundingSourceType fundingSourceType = EFundingSourceType.valueOf(type.toUpperCase());
        return service.getFundingNodeConfigByType(financialSystemId, fundingSourceType, EFundingSourceSubType.fromDisplayText(subType));
    }

    @GET
    @Path("/getSubTypesByFinancialSystems")
    public List<String> getSubTypesByFinancialSystems() {
        return service.getSubTypesByFinancialSystems();
    }

    @GET
    @Path("/getAllFundingNodeFiscalYears")
    public List<String> getAllFundingNodeFiscalYears() {
        return service.getAllFundingNodeFiscalYears();
    }

    @GET
    @Path("/getAllFundingNodes")
    public List<FundingNode> getAllFundingNodes(@QueryParam("fiscalYear") String fiscalYear) {
        return service.getAllFundingNodes(fiscalYear);
    }

    @POST
    @Path("/updateFundingNode")
    public ProcessingBalance updateFundingNode(FundingNode node) throws FundingNodeValidationException {
        return service.updateFundingNode(node);
    }

    @POST
    @Path("/createFundingNodeChild")
    public ProcessingBalance createFundingNodeChild(@QueryParam("id") String id, FundingNodeChild node)
            throws FundingNodeValidationException {
        return service.createFundingNodeChild(id, node);
    }

    @GET
    @Path("/getNewParentNode")
    public ProcessingBalance getNewParentNode(@QueryParam("fundingSourceId") String fundingSourceId) {
        return service.getNewParentNode(fundingSourceId);
    }

    @POST
    @Path("/updateFundingNodeChild")
    public ProcessingBalance updateFundingNodeChild(@QueryParam("id") String id, FundingNodeChild node)
            throws FundingNodeValidationException {
        return service.updateFundingNodeChild(id, node);
    }

    @GET
    @Path("/getFundingNodesByBuyer")
    public List<ProcessingBalance> getFundingNodesByBuyer(@QueryParam("id") String id) {
        return service.getFundingNodesByBuyer(id);
    }

    @POST
    @Path(("/addChildToFundingNode"))
    public FundingNode addChildToFundingNode(@QueryParam("id") String id, FundingNodeChild node) {
        return service.addChildToFundingNode(id, node);
    }

    @DELETE
    @Path(("/removeBuyerFromFund"))
    public FundingNode removeBuyerFromFund(@QueryParam("fundParentId") String fundParentId, @QueryParam("buyerId") String buyerId) {
        return service.removeBuyerFromFund(fundParentId, buyerId);
    }

    @POST
    @Path(("/updateBuyer"))
    public FundingNode updateBuyer(@QueryParam("id") String id, AuthorizedOrg buyer) {
        return service.updateBuyer(id, buyer);
    }

    @GET
    @Path("/getAuthorizedNodes")
    public List<AuthorizedNode> getAuthorizedNodes(@QueryParam("organizationNodeId") String organizationNodeId) {
        return service.getAuthorizedNodes(organizationNodeId);
    }

    @POST
    @Path("/getAuthorizedNodes")
    public List<AuthorizedNode> getAuthorizedNodes(@QueryParam("organizationNodeId") String organizationNodeId,
                                            @QueryParam("financialSystemId") String financialSystemId,
                                            CommodityCodeRef commodityCodeRef) {
        return service.getAuthorizedNodes(organizationNodeId, financialSystemId, commodityCodeRef);
    }

    @GET
    @Path("/getDefaultAuthorizedNode")
    public AuthorizedNode getDefaultAuthorizedNode(@QueryParam("organizationNodeId") String organizationNodeId) {
        return service.getDefaultAuthorizedNode(organizationNodeId);
    }

    @GET
    @Path("/setDefaultFund")
    public FundingNode setDefaultFund(@QueryParam("orgId") String orgId, @QueryParam("fundingChildId") String fundingChildId, @QueryParam("resetFlag") String resetFlag) {
        return service.setDefaultFund(orgId, fundingChildId, resetFlag);
    }

    @GET
    @Path("/getFundingOrgsForCurrentNodeId")
    public List<FundingNode> getFundingOrgsForCurrentNodeId(@QueryParam("parentNodeId") String parentNodeId) {
        return service.getFundingOrgsForCurrentNodeId(parentNodeId);
    }

    @POST
    @Path("/retireFund")
    public ProcessingBalance retireFund(FundingNode node) {
        return service.retireFund(node);
    }

    @POST
    @Path("/unretireFund")
    public ProcessingBalance unretireFund(FundingNode node) {
        return service.unretireFund(node);
    }

    @POST
    @Path("checkFundingSourceIsDuplicate")
    public boolean checkFundingSourceIsDuplicate(FundingSource fundingSource) {
        return service.checkFundingSourceIsDuplicate(fundingSource);
    }

    @GET
    @Path(("/retireFundingSource"))
    public FundingSource retireFundingSource(@QueryParam("id") String id) {
        return service.retireFundingSource(id);
    }

    @GET
    @Path(("/unRetireFundingSource"))
    public FundingSource unRetireFundingSource(@QueryParam("id") String id) {
        return service.unRetireFundingSource(id);
    }

    @GET
    @Path(("/expireFundingSource"))
    public FundingSource expireFundingSource(@QueryParam("id") String id) {
        return service.expireFundingSource(id);
    }

    @GET
    @Path("/getMemorandumFunds")
    public List<FundingNodeDTO> getMemorandumFunds(@QueryParam("organizationNodeId") String organizationNodeId) {
        return service.getMemorandumFunds(organizationNodeId);
    }

    @GET
    @Path("/getFundingNodesByOrgId")
    public List<FundingNode> getFundingNodesByOrgId(@QueryParam("orgId") String orgId) {
        return service.getFundingNodesByOrgId(orgId);
    }

    @GET
    @Path("/getAssemblageFinanceData")
    public List<AssemblageFinanceData> getAssemblageFinanceData(@QueryParam("buyerOrganizationId") String buyerOrganizationId,
                                                                @QueryParam("isLog") boolean isLog) {
        return service.getAssemblageFinanceData(buyerOrganizationId, isLog);
    }

    @GET
    @Path("/getBalancesByChildId")
    public List<FundingNodeBalance> getBalancesByChildId(@QueryParam("fundingNodeChildIds") List<String> fundingNodeChildIds) {
        return service.getBalancesByChildId(fundingNodeChildIds);
    }
}
