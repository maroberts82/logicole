package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.ECommodityCodeUsageType;
import logicole.common.datamodels.finance.RefDataList;
import logicole.common.datamodels.finance.referencedata.AccountingClassificationRef;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.CostCenterRef;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/referenceData")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceReferenceDataMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getRefDataListByCollectionName")
    RefDataList getRefDataListByCollectionName(@QueryParam("name") String name);

    @GET
    @Path("/getRefDataListByModule")
    List<RefDataList> getRefDataListByModule(@QueryParam("module") String module);

    @POST
    @Path("/setDefaultManagedByOrgRef")
    void setDefaultManagedByOrgRef(OrganizationRef defaultManagedByOrgRef);

    @GET
    @Path("/getReferenceDataItemById")
    Object getReferenceDataItemById(@QueryParam("id") String id, @QueryParam("collectionName") String collectionName);

    @GET
    @Path("/getReferenceDataByField")
    Object getReferenceDataByField(@QueryParam("field") String field,
                                   @QueryParam("value") String value,
                                   @QueryParam("collectionName") String collectionName,
                                   @QueryParam("ignoreCase") boolean ignoreCase);

    @POST
    @Path("/createReferenceData")
    Object createReferenceData(@QueryParam("collectionName") String collectionName, Object referenceData);

    @POST
    @Path("/updateReferenceData")
    Object updateReferenceData(@QueryParam("collectionName") String collectionName, Object referenceData);

    @GET
    @Path("/deleteReferenceData")
    boolean deleteReferenceData(@QueryParam("collectionName") String collectionName, @QueryParam("id") String id);

    @GET
    @Path("/getRefDataDetail")
    List<Object> getRefDataDetail(@QueryParam("collectionName") String collectionName, @QueryParam("fundingSourceSubType") String fundingSourceSubType);

    @GET
    @Path("/getCommodityClassByName")
    List<CommodityCode> getCommodityCodesByName(@QueryParam("financialSystemId") String financialSystemId,
                                                @QueryParam("commodityClassName") String commodityClassName);

    @GET
    @Path("/getFullCommodityCodesBySystemAndUsage")
    List<CommodityCode> getFullCommodityCodesBySystemAndUsage(@QueryParam("financialSystemId") String id,
                                                              @QueryParam("usageType") ECommodityCodeUsageType commodityUsageType);

    @GET
    @Path("/getCommodityCodesBySystemAndUsage")
    List<CommodityCodeRef> getCommodityCodesBySystemAndUsage(@QueryParam("financialSystemId") String financialSystemId,
                                                             @QueryParam("commodityUsageType") ECommodityCodeUsageType commodityUsageType);

    @GET
    @Path("/getCommodityCodeById")
    CommodityCodeRef getCommodityCodeById(@QueryParam("commodityCodeId") String commodityCodeId);

    @GET
    @Path("/getCostCentersFromTemplate")
    List<CostCenterRef> getCostCentersFromTemplate(@QueryParam("finacialSystemId") String financialSystemId,
                                                   @QueryParam("fundIdentification") String fundIdentification,
                                                   @QueryParam("fiscalYear") String fiscalYear,
                                                   @QueryParam("acctClassCode") String acctClassCode);

    @GET
    @Path("/getAccountClassificationsFromTemplate")
    List<AccountingClassificationRef> getAccountingClassificationsFromTemplate(@QueryParam("financialSystemId") String financialSystemId,
                                                                               @QueryParam("fundIdentificationCode") String fundIdentificationCode,
                                                                               @QueryParam("fiscalYear") String fiscalYear);
}
