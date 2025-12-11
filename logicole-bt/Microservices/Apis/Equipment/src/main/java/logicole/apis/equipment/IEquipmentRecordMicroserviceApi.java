package logicole.apis.equipment;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.SiteEquipment;
import logicole.common.datamodels.abi.DmlssLink;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentSynchronizationSearchResult;
import logicole.common.datamodels.ehr.equipment.EquipmentCatalogItem;
import logicole.common.datamodels.ehr.equipment.EEquipmentCatalogType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.equipment.record.*;
import logicole.common.datamodels.search.request.DmlesSearchRequest;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Path("/record")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEquipmentRecordMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/buildEquipmentSearchRequest")
    DmlesSearchRequest buildEquipmentSearchRequest(SearchInputEquipmentRecord searchInputEquipmentRecord);

    @GET
    @Path("/getDmlssEquipmentRecord")
    EquipmentRecord getDmlssEquipmentRecord(@QueryParam("dodaac") String dodaac, @QueryParam("meId") int meId);

    @POST
    @Path("/getDmlssEquipRecordDashboardStats")
    EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats(List<String> siteDodaacs);

    @GET
    @Path("/searchDmlssEquipmentRecords")
    EhrEquipmentSynchronizationSearchResult searchDmlssEquipmentRecords(
            @QueryParam("siteOrgId") String siteOrgId,
            @QueryParam("customerOrgId") String customerOrgId,
            @QueryParam("enterpriseProductId") String enterpriseProductIdentifierFilter,
            @QueryParam("descriptionFilter") String descriptionFilter,
            @QueryParam("manufacturerFilter") String manufacturerFilter,
            @QueryParam("modelNumberFilter") String modelNumberFilter);

    @GET
    @Path("/getDmlssEquipmentByEntProdId")
    List<EquipmentRecord> getDmlssEquipmentByEntProdId(@QueryParam("id") String enterpriseProductIdentifier);

    @GET
    @Path("/findById")
    EquipmentRecord findById(@QueryParam("id") String id);

    @POST
    @Path("/addRecords")
    List<EquipmentRecord> addRecords(List<EquipmentRecord> recordsToAdd);

    @POST
    @Path("/updateRecord")
    EquipmentRecord updateRecord(EquipmentRecord recordToUpdate);

    @POST
    @Path("/getEquipmentCatalogItems")
    List<EquipmentCatalogItem> getEquipmentCatalogItems(EhrSiteCustomer customer,
                                                        @QueryParam("catType") EEquipmentCatalogType type);

    @POST
    @Path("/getEquipmentMasterSupplyCatalogDelta")
    List<EquipmentCatalogItem> getEquipmentMasterSupplyCatalogDelta(EhrSiteCustomer customers,
                                                                    @QueryParam("catType") EEquipmentCatalogType catType);

    @POST
    @Path("/processEquipmentRecordEvent")
    AbiCountAdjustment processEquipmentRecordEvent(EquipmentRecordResponseWrapper wrapper);

    @GET
    @Path("/getSiteEquipmentRecordByMeId")
    Long getSiteEquipmentRecordByMeId(@QueryParam("siteDoDAAC") String siteDoDAAC, @QueryParam("meId") String meId);

    @GET
    @Path("/getSiteEquipmentRecordByItemId")
    Long getSiteEquipmentRecordByItemId(@QueryParam("siteDoDAAC") String siteDoDAAC, @QueryParam("itemId") String itemId);

    @GET
    @Path("/getSiteEquipmentRecordAfterDate")
    Long getSiteEquipmentRecordAfterDate(@QueryParam("siteDoDAAC") String siteDoDAAC, @QueryParam("modifiedDate") Date modifiedDate);

    @GET
    @Path("/syncEquipmentRecordCounts")
    Map<String, Integer> syncEquipmentRecordCounts();

    @GET
    @Path("/getEquipmentRecordsForSiteCustomer")
    List<EquipmentRecord> getEquipmentRecordsForSiteCustomer(@QueryParam("siteId") String siteId,
                                                             @QueryParam("customerId") String customerId);

    @POST
    @Path("/getEhrEquipmentRecords")
    List<EquipmentRecord> getEhrEquipmentRecords(EhrSearchCriteria ehrSearchCriteria);

    @GET
    @Path("/setEquipmentEhrEnabled")
    EquipmentRecord setEquipmentEhrEnabled(@QueryParam("id") String id, @QueryParam("isEhrEnabled") boolean isEhrEnabled);

    @GET
    @Path("/getSiteEquipmentByEcriGuid")
    List<SiteEquipment> getSiteEquipmentByEcriGuid(@QueryParam("ecriGuid") String ecriGuid);

    @POST
    @Path("/updateAbiCatalogRefs")
    void updateAbiCatalogRefs(ABiCatalogRecordRef aBiCatalogRecordRef);

    @GET
    @Path("/getECRIEquipItems")
    List<DmlssLink> getECRIEquipItems(@QueryParam("dodaac") String dodaac);
}
