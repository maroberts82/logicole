package logicole.servers.product;

import io.swagger.annotations.ApiOperation;
import logicole.apis.product.IProductMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.product.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.product.business.MmcManager;
import logicole.servers.product.business.ProductManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class ProductMicroservice extends Microservice implements IProductMicroserviceApi {
    @Inject
    private ProductManager productManager;
    @Inject
    private MmcManager mmcManager;

    public ProductMicroservice() {
        super("Product");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = productManager;
    }

    @Override
    public List<SiteCatalogRecordRef> getSiteCatalogRecordRefsforAbiCatalogRecords(List<ABiCatalogRecordRef> aBiCatalogRecordRefs) {
        return productManager.getSiteCatalogRecordRefsforAbiCatalogRecords(aBiCatalogRecordRefs);
    }

    @Override
    public List<SiteCatalogRecord> getCustomerCatalog(@QueryParam("siteId") String siteId, @QueryParam("customerId") String customerId) {
        return productManager.getCustomerCatalog(siteId, customerId);
    }

    @Override
    public List<SiteCatalogRecord> getCustomerCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("customerId") String customerId, @QueryParam("commType") String commType) {
        return productManager.getCustomerCatalogByCommType(siteId, customerId, commType);
    }

    @Override
    @ApiOperation(value = "Gets enterpriseProductIdentifier for given enterpriseItemIdentifier")
    public String getEnterpriseProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier) {
        return productManager.getEnterpriseProductIdentifier(enterpriseItemIdentifier);
    }

    @Override
    public List<SiteCatalogRecord> getEquipmentByPartialMatch(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString) {
        return productManager.getEquipmentByPartialMatch(siteId, searchString);
    }

    @Override
    @ApiOperation(value = "Get equipment Site SlepCatalog Records for a given partial OrderItem ID.")
    public List<SiteCatalogRecord> getEquipmentByItemId(@QueryParam("siteId") String siteId, @QueryParam("partialItemId") String partialItemId) {
        return productManager.getEquipmentByItemId(siteId, partialItemId);
    }

    @Override
    @ApiOperation(value = "Get a list of OrderItem IDs for equipment matching a given partial OrderItem ID.")
    public List<ItemId> getEquipmentItemIdList(@QueryParam("siteId") String siteId, @QueryParam("partialItemId") String partialItemId) {
        return productManager.getEquipmentItemIdList(siteId, partialItemId);
    }

    @Override
    @ApiOperation(value = "Gets a list of Medical Supply Product Seq Info objects..")
    public List<ProductSeqIdInfo> getMedicalSupplyProductSeqIdInfo() {
        return productManager.getMedicalSupplyProductSeqIdInfo();
    }

    @Override
    public MmcSearchResult getMmcItems(@QueryParam("customerId") String customerId,
                                       @QueryParam("manufacturerName") String manufacturerName,
                                       @QueryParam("manufacturerCatalogNumber") String manufacturerCatalogNumber,
                                       @QueryParam("itemNumber") String itemNumber,
                                       @QueryParam("ndc") String ndc,
                                       @QueryParam("itemDescription") String itemDescription,
                                       @QueryParam("pvon") String pvon,
                                       @QueryParam("ecatItemId") Integer ecatItemId,
                                       @QueryParam("genericSequenceNum") String genericSequenceNum,
                                       @QueryParam("slProductCd") String slProductCd) {
        return mmcManager.getMmcItems(customerId, manufacturerName, manufacturerCatalogNumber, itemNumber, ndc, itemDescription, pvon, ecatItemId, genericSequenceNum, slProductCd);
    }

    @Override
    public MmcItem getMmcItem(@QueryParam("customerId") String customerId, @QueryParam("productSeqId") Integer productSeqId) {
        return mmcManager.getMmcItem(customerId, productSeqId);
    }

    @Override
    @ApiOperation(value = "Get a distinct list of the NDCs contained in the Site SlepCatalog.")
    public List<String> getNdcList() {
        return productManager.getNdcList();
    }

    @Override
    @ApiOperation(value = "Get a Distinct List of the ProductSeqIds contained in the Site SlepCatalog.")
    public List<Integer> getProductSeqIdList() {
        return productManager.getProductSeqIdList();
    }

    @Override
    public List<SiteCatalogRecord> getSiteCatalog(@QueryParam("siteId") String siteId) {
        return productManager.getSiteCatalog(siteId);
    }

    @Override
    public List<SiteCatalogRecord> getSiteCatalogByBarcode(@QueryParam("siteId") String siteId, @QueryParam("barcodes") String barcode) {
        return productManager.getSiteCatalogByBarcode(siteId, barcode);
    }

    @Override
    public List<SiteCatalogRecord> getSiteCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("commType") String commType) {
        return productManager.getSiteCatalogByCommType(siteId, commType);
    }

    @Override
    public List<SiteCatalogRecord> getSiteCatalogByEnterpriseId(@QueryParam("siteId") String siteId, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return productManager.getSiteCatalogByEnterpriseId(siteId, enterpriseProductIdentifier);
    }

    @Override
    public List<SiteCatalogRecord> getSiteCatalogByProductId(@QueryParam("siteId") String siteId, @QueryParam("productSeqId") Integer productSeqId) {
        return productManager.getSiteCatalogByProductId(siteId, productSeqId);
    }

    @Override
    public SiteCatalogRecord getSiteCatalogItem(@QueryParam("siteId") String siteId, @QueryParam("itemId") String itemId) {
        return productManager.getSiteCatalogItem(siteId, itemId);
    }

    @Override
    public SiteCatalogRecord getSiteCatalogRecord(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier) {
        return productManager.getSiteCatalogRecord(enterpriseItemIdentifier);
    }

    @Override
    @ApiOperation(value = "Gets count of sites using the given enterprise product")
    public Integer getSiteCount(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return productManager.getSiteCount(enterpriseProductIdentifier);
    }

    @Override
    public List<SiteCatalogRecord> getSupplierCatalog(@QueryParam("siteId") String siteId, @QueryParam("supplierNm") String supplierNm) {
        return productManager.getSupplierCatalog(siteId, supplierNm);
    }

    @Override
    public List<SiteCatalogRecord> getSupplierCatalogByCommType(@QueryParam("siteId") String siteId, @QueryParam("supplierNm") String supplierNm, @QueryParam("commType") String commType) {
        return productManager.getSupplierCatalogByCommType(siteId, supplierNm, commType);
    }

    @Override
    @ApiOperation(value = "Get equipment Site SlepCatalog Records for a given criteria.")
    public List<SiteCatalogRecord> searchEquipment(@QueryParam("siteId") String siteId, @QueryParam("itemId") String itemId, @QueryParam("shortItemDesc") String shortItemDesc, @QueryParam("longItemDesc") String longItemDesc, @QueryParam("manufacturerNm") String manufacturerNm, @QueryParam("manufCatNum") String manufCatNum, @QueryParam("deviceText") String deviceText) {
        return productManager.searchEquipment(siteId, itemId, shortItemDesc, longItemDesc, manufacturerNm, manufCatNum, deviceText);
    }

    @Override
    @ApiOperation(value = "Perform a keyword search within the given criteria.")
    public List<SiteCatalogRecord> textSearch(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString) {
        return productManager.textSearch(siteId, searchString);
    }

    @Override
    @ApiOperation(value = "Perform a keyword search for the given criteria.")
    public List<SiteCatalogRecord> textSearchCommType(@QueryParam("siteId") String siteId, @QueryParam("commType") String commType, @QueryParam("searchString") String searchString) {
        return productManager.textSearchCommType(siteId, commType, searchString);
    }

    @Override
    @ApiOperation(value = "Updates the enterpriseProductIdentifier in the Site SlepCatalog.")
    public Integer updateEnterpriseProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return productManager.updateEnterpriseProductIdentifier(enterpriseItemIdentifier, enterpriseProductIdentifier);
    }

    @Override
    @ApiOperation(value = "Updates the productSeqId for a single record in the Site SlepCatalog.")
    public Integer updateMmcProductIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier, @QueryParam("mmcProductIdentifier") Integer mmcProductIdentifier) {
        return productManager.updateMmcProductIdentifier(enterpriseItemIdentifier, mmcProductIdentifier);
    }

    @Override
    @ApiOperation(value = "Updates the productSeqId for all matching records in the Site SlepCatalog.")
    public Integer updateProductSeqId(@QueryParam("oldProductSeqId") Integer oldProductSeqId, @QueryParam("newProductSeqId") Integer newProductSeqId) {
        return productManager.updateProductSeqId(oldProductSeqId, newProductSeqId);
    }

    @Override
    @ApiOperation(value = "Updates the EnterpriseProductIdentifier and the ProductSeqId in the Site SlepCatalog from the ABi Values.")
    public Integer updateSiteCatalogRecordFromABi(@QueryParam("oldEnterpriseProductIdentifier") String oldEnterpriseProductIdentifier,
                                                  @QueryParam("newEnterpriseProductIdentifier") String newEnterpriseProductIdentifier) {
        return productManager.updateSiteCatalogRecordFromABi(oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
    }

    public Integer updateEnterpriseProductIdentifierByMfrPartNumberMmcid(String enterpriseProductIdentifier, String manufacturer, String manufacturerCatalogNumber, Integer mmcProductIdentifier) {
        return productManager.updateEnterpriseProductIdentifierByMfrPartNumberMmcid(enterpriseProductIdentifier, manufacturer, manufacturerCatalogNumber, mmcProductIdentifier);
    }

    public List<String> getDistinctManufacturerNames() {
        return productManager.getDistinctManufacturerNames();
    }

    public List<String> getDistinctUnlinkedManufacturerNames() {
        return productManager.getDistinctUnlinkedManufacturerNames();
    }

    public List<SiteCatalogRecord> getRecordsWithoutEnterpriseProductIdentifier(@QueryParam("manufacturerNm") String manufacturerNm,
                                                                                @QueryParam("mmcExists") Boolean mmcExists) {
        return productManager.getRecordsWithoutEnterpriseProductIdentifier(manufacturerNm, mmcExists);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by ndc.")
    public List<SiteCatalogRecord> getByNDC(@QueryParam("ndc") String ndc) {
        return productManager.getByNDC(ndc);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by manufacturer name and manufacturer catalog number.")
    public List<SiteCatalogRecord> getByManufacturerNameAndCatalogNumber(@QueryParam("manufacturerNm") String manufacturerNm,
                                                                         @QueryParam("manufCatNum") String manufCatNum) {
        return productManager.getByManufacturerNameAndCatalogNumber(manufacturerNm, manufCatNum);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by manufacturer catalog number.")
    public List<SiteCatalogRecord> getByManufacturerCatalogNumber(@QueryParam("manufCatNum") String manufCatNum) {
        return productManager.getByManufacturerCatalogNumber(manufCatNum);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by the enterpriseProductIdentifier.")
    public List<SiteCatalogRecord> getByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return productManager.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by the productSeqId.")
    public List<SiteCatalogRecord> getByProductSeqId(@QueryParam("productSeqId") Integer productSeqId) {
        return productManager.getByProductSeqId(productSeqId);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by the productSeqId.")
    public List<SiteCatalogRecord> getByProductSeqIdList(List<Integer> productSeqIdList) {
        return productManager.getByProductSeqIdList(productSeqIdList);
    }

    @Override
    @ApiOperation(value = "Gets a list of Site Catalog Records querying by enterpriseItemIdentifier.")
    public List<SiteCatalogRecord> getByEnterpriseItemIdentifier(@QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier) {
        return productManager.getByEnterpriseItemIdentifier(enterpriseItemIdentifier);
    }

    @Override
    @ApiOperation(value = "Gets a list of Enterprise Product Identifiers querying by the _id.")
    public List<String> getDistinctEnterpriseProductIdentifiersByIds(List<String> idList) {
        return productManager.getDistinctEnterpriseProductIdentifiersByIds(idList);
    }

    @Override
    @ApiOperation(value = "Updates an Enterprise Product Identifier querying by the enterpriseProductIdentifier and _id.")
    public Integer updateEnterpriseProductIdentifiersByIds(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                           SiteCatalogUpdate siteCatalogUpdate) {
        return productManager.updateEnterpriseProductIdentifiersByIds(enterpriseProductIdentifier, siteCatalogUpdate);
    }

    @Override
    @ApiOperation(value = "Gets a Site Catalog Record by it's ID.")
    public SiteCatalogRecord getById(@QueryParam("id") String id) {
        return productManager.getById(id);
    }

    @Override
    @ApiOperation(value = "Removes Enterprise Product Identifier on records identified by idList.")
    public AbiToProductUpdate removeEnterpriseProductIdentifiersByIds(List<String> idList) {
        return productManager.removeEnterpriseProductIdentifiersByIds(idList);
    }

    @Override
    public SiteCatalogRecord findByMeNaturalKey(String siteDoDDAC, String itemId, int packQty, String sosTypeCode) {
        return productManager.findByMeNaturalKey(siteDoDDAC, itemId, packQty, sosTypeCode);
    }

    @Override
    public void updateProductFromAbi(ABiCatalogRecordUpdate record) {
        productManager.updateProduct(record);
    }

    @Override
    public void updateProduct(Product record) {
        productManager.updateProduct(record);
    }

    @Override
    public SiteCatalogRecord getTewlsRecord(@QueryParam("tlammCatalogSeqId") Integer tlammCatalogSeqId) {
        return productManager.getTewlsRecord(tlammCatalogSeqId);
    }

    @Override
    public void updateSiteCatalog(SiteCatalogRecord siteCatalogRecord) {
        productManager.updateSiteCatalog(siteCatalogRecord);
    }

    @Override
    public Integer updateEnterpriseProductId(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        return productManager.updateEnterpriseProductId(oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
    }

    @Override
    public Integer updateEpiFromMmcId(Integer mmcProductIdentifier, String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        return productManager.updateEpiFromMmcId(mmcProductIdentifier, oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
    }

    @Override
    public DmlssSupplier getDmlssSupplier(String siteDoddac, String sosCd) {
        return productManager.getDmlssSupplier(siteDoddac,sosCd);
    }

}
