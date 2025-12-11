package logicole.apis.product;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.product.*;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/product")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IProductMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getSiteCatalogRecordsforAbiCatalogRecords")
    List<SiteCatalogRecordRef> getSiteCatalogRecordRefsforAbiCatalogRecords(List<ABiCatalogRecordRef> aBiCatalogRecordRefs);

    @GET
    @Path("/getCustomerCatalog")
    List<SiteCatalogRecord> getCustomerCatalog(@QueryParam("siteId") String siteId, @QueryParam("customerId") String customerId);

    @GET
    @Path("/getCustomerCatalogByCommType")
    List<SiteCatalogRecord> getCustomerCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("customerId") String customerId, @QueryParam("commType") String commType);

    @GET
    @Path("/getEnterpriseProductIdentifier")
    @Produces(MediaType.TEXT_PLAIN)
    String getEnterpriseProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @GET
    @Path("/getEquipmentByPartialMatch")
    List<SiteCatalogRecord> getEquipmentByPartialMatch(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString);

    @GET
    @Path("/getEquipmentByItemId")
    List<SiteCatalogRecord> getEquipmentByItemId(@QueryParam("siteId") String siteId, @QueryParam("partialItemId") String partialItemId);

    @GET
    @Path("/getEquipmentItemIdList")
    List<ItemId> getEquipmentItemIdList(@QueryParam("siteId") String siteId, @QueryParam("partialItemId") String partialItemId);

    @GET
    @Path("/getMedicalSupplyProductSeqIdInfo")
    List<ProductSeqIdInfo> getMedicalSupplyProductSeqIdInfo();

    @POST
    @Path("/getMmcItems")
    MmcSearchResult getMmcItems(@QueryParam("customerId") String customerId,
                                @QueryParam("manufacturerName") String manufacturerName,
                                @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber,
                                @QueryParam("itemNumber") String itemNumber,
                                @QueryParam("ndc") String ndc,
                                @QueryParam("itemDescription") String itemDescription,
                                @QueryParam("pvon") String pvon,
                                @QueryParam("ecatItemId") Integer ecatItemId,
                                @QueryParam("genericSequenceNum") String genericSequenceNum,
                                @QueryParam("slProductCd") String slProductCd);

    @POST
    @Path("/getMmcItem")
    MmcItem getMmcItem(@QueryParam("customerId") String customerId,
                       @QueryParam("productSeqId") Integer productSeqId);

    @GET
    @Path("/getNdcList")
    List<String> getNdcList();

    @GET
    @Path("/getProductSeqIdList")
    List<Integer> getProductSeqIdList();

    @GET
    @Path("/getSiteCatalog")
    List<SiteCatalogRecord> getSiteCatalog(@QueryParam("siteId") String siteId);

    @GET
    @Path("/getSiteCatalogByBarcode")
    List<SiteCatalogRecord> getSiteCatalogByBarcode(@QueryParam("siteId") String siteId, @QueryParam("barcodes") String barcode);

    @GET
    @Path("/getSiteCatalogByCommType")
    List<SiteCatalogRecord> getSiteCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("commType") String commType);

    @GET
    @Path("/getSiteCatalogByEnterpriseId")
    List<SiteCatalogRecord> getSiteCatalogByEnterpriseId(@QueryParam("siteId") String siteId, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getSiteCatalogByProductId")
    List<SiteCatalogRecord> getSiteCatalogByProductId(@QueryParam("siteId") String siteId, @QueryParam("productSeqId") Integer productSeqId);

    @GET
    @Path("/getSiteCatalogItem")
    SiteCatalogRecord getSiteCatalogItem(@QueryParam("siteId") String siteId, @QueryParam("itemId") String itemId);

    @GET
    @Path("/getSiteCatalogRecord")
    SiteCatalogRecord getSiteCatalogRecord(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @GET
    @Path("/getSiteCount")
    @Produces(MediaType.TEXT_PLAIN)
    Integer getSiteCount(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getSupplierCatalog")
    List<SiteCatalogRecord> getSupplierCatalog(@QueryParam("siteId") String siteId, @QueryParam("supplierNm") String supplierNm);

    @GET
    @Path("/getSupplierCatalogByCommType")
    List<SiteCatalogRecord> getSupplierCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("supplierNm") String supplierNm, @QueryParam("commType") String commType);

    @GET
    @Path("/searchEquipment")
    List<SiteCatalogRecord> searchEquipment(@QueryParam("siteId") String siteId, @QueryParam("itemId") String itemId, @QueryParam("shortItemDesc") String shortItemDesc, @QueryParam("longItemDesc") String longItemDesc, @QueryParam("manufacturerNm") String manufacturerNm, @QueryParam("manufCatNum") String manufCatNum, @QueryParam("deviceText") String deviceText);

    @GET
    @Path("/textSearch")
    List<SiteCatalogRecord> textSearch(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString);

    @GET
    @Path("/textSearchCommType")
    List<SiteCatalogRecord> textSearchCommType(@QueryParam("siteId") String siteId, @QueryParam("commType") String commType, @QueryParam("searchString") String searchString);

    @PUT
    @Path("/updateEnterpriseProductIdentifier")
    @Produces(MediaType.TEXT_PLAIN)
    Integer updateEnterpriseProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @PUT
    @Path("/updateMmcProductIdentifier")
    @Produces(MediaType.TEXT_PLAIN)
    Integer updateMmcProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier, @QueryParam("mmcProductIdentifier") Integer mmcProductIdentifier);

    @PUT
    @Path("/updateProductSeqId")
    @Produces(MediaType.TEXT_PLAIN)
    Integer updateProductSeqId(@QueryParam("oldProductSeqId") Integer oldProductSeqId, @QueryParam("newProductSeqId") Integer newProductSeqId);

    @PUT
    @Path("/updateSiteCatalogRecordFromABi")
    @Produces(MediaType.TEXT_PLAIN)
    Integer updateSiteCatalogRecordFromABi(@QueryParam("oldEnterpriseProductIdentifier") String oldEnterpriseProductIdentifier,
                                           @QueryParam("newEnterpriseProductIdentifier") String newEnterpriseProductIdentifier);

    @GET
    @Path("/getDistinctManufacturerNames")
    List<String> getDistinctManufacturerNames();

    @GET
    @Path("/getRecordsWithoutEnterpriseProductIdentifier")
    List<SiteCatalogRecord> getRecordsWithoutEnterpriseProductIdentifier(@QueryParam("manufacturerNm") String manufacturerNm,
                                                                         @QueryParam("mmcExists") Boolean mmcExists) throws ApplicationException;

    @GET
    @Path("/updateEnterpriseProductIdentifierByMfrPartNumberMmcid")
    Integer updateEnterpriseProductIdentifierByMfrPartNumberMmcid(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                                  @QueryParam("manufacturer") String manufacturer,
                                                                  @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber,
                                                                  @QueryParam("mmcProductIdentifier") Integer mmcProductIdentifier);

    @GET
    @Path("/getByNDC")
    List<SiteCatalogRecord> getByNDC(@QueryParam("ndc") String ndc);

    @GET
    @Path("/getByManufacturerNameAndCatalogNumber")
    List<SiteCatalogRecord> getByManufacturerNameAndCatalogNumber(@QueryParam("manufacturerNm") String manufacturerNm,
                                                                  @QueryParam("manufCatNum") String manufCatNum);

    @GET
    @Path("/getByManufacturerCatalogNumber")
    List<SiteCatalogRecord> getByManufacturerCatalogNumber(@QueryParam("manufCatNum") String manufCatNum);

    @GET
    @Path("/getByEnterpriseProductIdentifier")
    List<SiteCatalogRecord> getByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getByProductSeqId")
    List<SiteCatalogRecord> getByProductSeqId(@QueryParam("productSeqId") Integer productSeqId);

    @POST
    @Path("/getByProductSeqIdList")
    List<SiteCatalogRecord> getByProductSeqIdList(List<Integer> productSeqIdList);

    @GET
    @Path("/getByEnterpriseItemIdentifier")
    List<SiteCatalogRecord> getByEnterpriseItemIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @POST
    @Path("/getDistinctEnterpriseProductIdentifiersByIds")
    List<String> getDistinctEnterpriseProductIdentifiersByIds(List<String> idList);

    @POST
    @Path("/updateEnterpriseProductIdentifiersByIds")
    Integer updateEnterpriseProductIdentifiersByIds(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                    SiteCatalogUpdate siteCatalogUpdate);

    @GET
    @Path("/getById")
    SiteCatalogRecord getById(@QueryParam("id") String id);

    @POST
    @Path("/removeEnterpriseProductIdentifiersByIds")
    AbiToProductUpdate removeEnterpriseProductIdentifiersByIds(List<String> idList);

    @GET
    @Path("/findByMeNaturalKey")
    SiteCatalogRecord findByMeNaturalKey(@QueryParam("siteDodaac") String siteDoDDAC,
                                         @QueryParam("itemId") String itemId,
                                         @QueryParam("packQty") int packQty,
                                         @QueryParam("sosTypeCode") String sosTypeCode);

    @POST
    @Path("/updateProductFromAbi")
    void updateProductFromAbi(ABiCatalogRecordUpdate record);

    @POST
    @Path("/updateProduct")
    void updateProduct(Product record);

    @GET
    @Path("/getTewlsRecord")
    SiteCatalogRecord getTewlsRecord(@QueryParam("tlammCatalogSeqId") Integer tlammCatalogSeqId);

    @POST
    @Path("/updateSiteCatalog")
    void updateSiteCatalog(SiteCatalogRecord record);

    @GET
    @Path("/updateEnterpriseProductId")
    Integer updateEnterpriseProductId(@QueryParam("oldEnterpriseProductIdentifier") String oldEnterpriseProductIdentifier,
                                      @QueryParam("newEnterpriseProductIdentifier") String newEnterpriseProductIdentifier);

    @GET
    @Path("/updateEpiFromMmcId")
    Integer updateEpiFromMmcId(@QueryParam("mmcProductIdentifier") Integer mmcProductIdentifier,
                               @QueryParam("oldEnterpriseProductIdentifier") String oldEnterpriseProductIdentifier,
                               @QueryParam("newEnterpriseProductIdentifier") String newEnterpriseProductIdentifier);

    @GET
    @Path("/getDmlssSupplier")
    DmlssSupplier getDmlssSupplier(@QueryParam("siteDodaac") String siteDoddac, @QueryParam("sosCd") String sosCd);

    @GET
    @Path("/getDistinctUnlinkedManufacturerNames")
    List<String> getDistinctUnlinkedManufacturerNames();

}
