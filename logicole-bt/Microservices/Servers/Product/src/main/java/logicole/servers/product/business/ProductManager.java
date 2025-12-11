package logicole.servers.product.business;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.product.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.BaseManager;
import logicole.servers.product.dao.DmlssSupplierDao;
import logicole.servers.product.dao.ProductDao;
import logicole.servers.product.dao.SiteCatalogDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductManager extends BaseManager {

    @Inject
    private SiteCatalogDao siteCatalogDao;
    @Inject
    private ProductDao productDao;
    @Inject
    private ObjectMapper mapper;
    @Inject
    private OfferManager offerManager;
    @Inject
    private ListUtil listUtil;

    @Inject
    private DmlssSupplierDao dmlssSupplierDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = siteCatalogDao;
    }

    public List<SiteCatalogRecord> getCustomerCatalog(@NotNull String siteId, @NotNull String customerId) {
        return siteCatalogDao.getByCustomer(siteId, customerId);
    }

    public List<SiteCatalogRecord> getCustomerCatalogByCommType(@NotNull String siteId, @NotNull String customerId, @NotNull String commType) {
        return siteCatalogDao.getByCustomer(siteId, customerId, commType);
    }

    public String getEnterpriseProductIdentifier(@NotNull String enterpriseItemIdentifier) {
        SiteCatalogRecord siteCatalogRecord = siteCatalogDao.getByEnterpriseItemId(enterpriseItemIdentifier);
        if (siteCatalogRecord != null) {
            return siteCatalogDao.getByEnterpriseItemId(enterpriseItemIdentifier).enterpriseProductIdentifier;
        } else {
            return null;
        }
    }

    public List<SiteCatalogRecord> getEquipmentByPartialMatch(@NotNull String siteId, @NotNull String searchString) {
        return siteCatalogDao.getEquipmentByPartialMatch(siteId, searchString);
    }

    public List<SiteCatalogRecord> getEquipmentByItemId(@NotNull String siteId, @NotNull String partialItemId) {
        return siteCatalogDao.getEquipmentByItemId(siteId, partialItemId);
    }

    public List<ItemId> getEquipmentItemIdList(@NotNull String siteId, @NotNull String partialItemId) {
        return siteCatalogDao.getEquipmentItemIds(siteId, partialItemId);
    }

    public List<ProductSeqIdInfo> getMedicalSupplyProductSeqIdInfo() {
        return siteCatalogDao.getMedicalSupplyProductSeqIdInfo();
    }

    public List<String> getNdcList() {
        return siteCatalogDao.getNdcList();
    }

    public List<Integer> getProductSeqIdList() {
        return siteCatalogDao.getProductSeqIdList();
    }

    public List<SiteCatalogRecord> getSiteCatalog(@NotNull String siteId) {
        return siteCatalogDao.getBySite(siteId);
    }

    public List<SiteCatalogRecord> getSiteCatalogByBarcode(@NotNull String siteId, @NotNull String barcode) {
        return siteCatalogDao.getByBarcode(siteId, barcode);
    }

    public List<SiteCatalogRecord> getSiteCatalogByCommType(@NotNull String siteId, @NotNull String commType) {
        return siteCatalogDao.getBySite(siteId, commType);
    }

    public List<SiteCatalogRecordRef> getSiteCatalogRecordRefsforAbiCatalogRecords(List<ABiCatalogRecordRef> abiCatalogRecordRefs) {
        Map<String, ABiCatalogRecordRef> abiCatalogRecordMap = abiCatalogRecordRefs
                .stream()
                .filter(listUtil.distinctByKey(acr -> acr.enterpriseProductIdentifier))
                .collect(Collectors.toMap(r -> r.enterpriseProductIdentifier, Function.identity()));

        List<SiteCatalogRecordRef> siteCatalogRecords = siteCatalogDao.getByABiCatalogRecords(abiCatalogRecordRefs)
                .stream()
                .map(SiteCatalogRecord::getRef)
                .collect(Collectors.toList());

        siteCatalogRecords.forEach(r -> r.abiCatalogStagingRecordRef = abiCatalogRecordMap.get(r.enterpriseProductIdentifier));

        return siteCatalogRecords;
    }

    public List<SiteCatalogRecord> getSiteCatalogByEnterpriseId(@NotNull String siteId, @NotNull String enterpriseProductIdentifier) {
        List<SiteCatalogRecord> records = siteCatalogDao.getByEnterpriseProductId(siteId, enterpriseProductIdentifier);
        for (SiteCatalogRecord rec : records) {
            rec.displayedSosSerialOneSourceInfo = null;
            rec.displayedSosSerialOnePack = "";
            for (Source src : rec.sources) {
                if (NumberUtil.safeEquals(src.sosSerial, rec.logSosSerial)) {
                    Packaging packaging = src.packaging.stream()
                            .filter(pack -> src.ipPackSerial.equals(pack.ipPackSerial))
                            .findAny()
                            .orElse(null);
                    // if the packaging is not found then the record is invalid and we don't want to return it
                    if (packaging == null) {
                        records.remove(rec);
                    } else {
                        rec.displayedSosSerialOneSourceInfo = src;
                        rec.displayedSosSerialOnePack = packaging.ipPackCd + '/' + packaging.ipPackQty;
                        rec.supplierNm = src.supplierNm;
                        rec.sosTypeCd = src.sosTypeCd;
                        rec.burdenedPriceAmt = packaging.burdenedPriceAmt.getStringVal();
                    }
                }
            }
        }
        return records;
    }

    public List<SiteCatalogRecord> getSiteCatalogByProductId(@NotNull String siteId, @NotNull Integer productSeqId) {
        return siteCatalogDao.getByProductSeqId(siteId, productSeqId);
    }

    public SiteCatalogRecord getSiteCatalogItem(@NotNull String siteId, @NotNull String itemId) {
        return siteCatalogDao.getByItemId(siteId, itemId);
    }

    public SiteCatalogRecord getSiteCatalogRecord(@NotNull String enterpriseItemIdentifier) {
        return siteCatalogDao.getByEnterpriseItemId(enterpriseItemIdentifier);
    }

    public Integer getSiteCount(@NotNull String enterpriseProductIdentifier) {
        return siteCatalogDao.getSiteCountByEnterpriseProductId("ALL", enterpriseProductIdentifier);
    }

    public List<SiteCatalogRecord> getSupplierCatalog(@NotNull String siteId, @NotNull String supplierNm) {
        return siteCatalogDao.getBySupplier(siteId, supplierNm);
    }

    public List<SiteCatalogRecord> getSupplierCatalogByCommType(@NotNull String siteId, @NotNull String supplierNm, @NotNull String commType) {
        return siteCatalogDao.getBySupplier(siteId, supplierNm, commType);
    }

    public List<SiteCatalogRecord> searchEquipment(String siteId, String itemId, String shortItemDesc, String longItemDesc, String manufacturerNm, String manufCatNum, String deviceText) {
        return siteCatalogDao.searchEquipment(siteId, itemId, shortItemDesc, longItemDesc, manufacturerNm, manufCatNum, deviceText);
    }

    public List<SiteCatalogRecord> textSearch(String siteId, String searchString) {
        return siteCatalogDao.textSearch(siteId, searchString);
    }

    public List<SiteCatalogRecord> textSearchCommType(String siteId, String commType, String searchString) {
        return siteCatalogDao.textSearchCommType(siteId, commType, searchString);
    }

    public Integer updateEnterpriseProductIdentifier(String enterpriseItemIdentifier, String enterpriseProductIdentifier) {
        return siteCatalogDao.updateEnterpriseProductIdentifier(enterpriseItemIdentifier, enterpriseProductIdentifier);
    }

    public Integer updateMmcProductIdentifier(String enterpriseItemIdentifier, Integer mmcProductIdentifier) {
        return siteCatalogDao.updateMmcProductIdentifier(enterpriseItemIdentifier, mmcProductIdentifier);
    }

    public Integer updateProductSeqId(Integer oldProductSeqId, Integer newProductSeqId) {
        return siteCatalogDao.updateProductSeqId(oldProductSeqId, newProductSeqId);
    }

    public Integer updateSiteCatalogRecordFromABi(String oldEnterpriseProductIdentifier,
                                                  String newEnterpriseProductIdentifier) {
        return siteCatalogDao.updateSiteCatalogRecordFromABi(oldEnterpriseProductIdentifier,
                newEnterpriseProductIdentifier);
    }

    public Integer updateEnterpriseProductIdentifierByMfrPartNumberMmcid(String enterpriseProductIdentifier, String manufacturer, String manufacturerCatalogNumber, Integer mmcProductIdentifier) {
        return siteCatalogDao.updateEnterpriseProductIdentifierByMfrPartNumberMmcid(enterpriseProductIdentifier, manufacturer, manufacturerCatalogNumber, mmcProductIdentifier);
    }

    public List<String> getDistinctManufacturerNames() {
        return siteCatalogDao.getDistinctManufacturerNames();
    }

    public List<String> getDistinctUnlinkedManufacturerNames() {
        return siteCatalogDao.getDistinctUnlinkedManufacturerNames();
    }

    public List<SiteCatalogRecord> getRecordsWithoutEnterpriseProductIdentifier(String manufacturerNm,
                                                                                Boolean mmcExists) throws ApplicationException {
        return siteCatalogDao.getRecordsWithoutEnterpriseProductIdentifier(manufacturerNm, mmcExists);
    }

    public List<SiteCatalogRecord> getByNDC(String ndc) {
        return siteCatalogDao.getByNDC(ndc);
    }

    public List<SiteCatalogRecord> getByManufacturerNameAndCatalogNumber(String manufacturerNm, String manufCatNum) {
        return siteCatalogDao.getByManufacturerNameAndCatalogNumber(manufacturerNm, manufCatNum);
    }

    public List<SiteCatalogRecord> getByManufacturerCatalogNumber(String manufCatNum) {
        return siteCatalogDao.getByManufacturerCatalogNumber(manufCatNum);
    }

    public List<SiteCatalogRecord> getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return siteCatalogDao.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public List<SiteCatalogRecord> getByProductSeqId(Integer productSeqId) {
        return siteCatalogDao.getByProductSeqId(productSeqId);
    }

    public List<SiteCatalogRecord> getByProductSeqIdList(List<Integer> productSeqIdList) {
        return siteCatalogDao.getByProductSeqIdList(productSeqIdList);
    }

    public List<SiteCatalogRecord> getByEnterpriseItemIdentifier(String enterpriseItemIdentifier) {
        return siteCatalogDao.getByEnterpriseItemIdentifier(enterpriseItemIdentifier);
    }

    public List<String> getDistinctEnterpriseProductIdentifiersByIds(List<String> idList) {
        List<String> distinctEntProdIdList = new ArrayList<>();
        if ((idList != null) && (!idList.isEmpty())) {
            idList.forEach(id -> {
                SiteCatalogRecord siteCatalogRecord = siteCatalogDao.findById(id);
                String entProdId = siteCatalogRecord.enterpriseProductIdentifier;
                if (!distinctEntProdIdList.contains(entProdId)) {
                    distinctEntProdIdList.add(entProdId);
                }
            });
        }
        return distinctEntProdIdList;
    }

    public Integer updateEnterpriseProductIdentifiersByIds(String enterpriseProductIdentifier, SiteCatalogUpdate siteCatalogUpdate) {
        int updatedCount;
        List<String> idList = siteCatalogUpdate.idList;
        updatedCount = siteCatalogDao.updateEnterpriseProductIdentifiersByIds(enterpriseProductIdentifier, idList);
        if (updatedCount > 0) {
            updateOffer(idList, siteCatalogUpdate.abiCatalogRecord);
        }
        return updatedCount;
    }

    public void updateOffer(List<String> idList, AbiCatalogRecord abiCatalogRecord) {
        if ((idList != null) && (!idList.isEmpty())) {
            idList.forEach(id -> {
                SiteCatalogRecord siteCatalogRecord = siteCatalogDao.findById(id);
                SiteCatalogOfferSync siteCatalogOfferSync = new SiteCatalogOfferSync();
                siteCatalogOfferSync.siteCatalogRecord = siteCatalogRecord;
                siteCatalogOfferSync.abiCatalogRecord = abiCatalogRecord;

                offerManager.syncOffers(siteCatalogOfferSync);
            });
        }
    }

    public SiteCatalogRecord getById(String id) {
        return siteCatalogDao.getById(id);
    }

    public AbiToProductUpdate removeEnterpriseProductIdentifiersByIds(List<String> idList) {
        AbiToProductUpdate abiToProductUpdate = new AbiToProductUpdate();
        List<String> removeIdList = new ArrayList<>();
        List offerIds = new ArrayList();
        idList.forEach(id -> {
            SiteCatalogRecord siteCatalogRecord = this.getById(id);
            String entProdId = siteCatalogRecord.enterpriseProductIdentifier;
            String organizationIdentifier = siteCatalogRecord.siteDodaac;
            List<Offer> offerList = offerManager.findActiveEHROffersByEnterpriseProductIdentifier(organizationIdentifier, null, entProdId);
            if (offerList.isEmpty()) {
                removeIdList.add(id);
                List<Offer> nonEhrOfferList = offerManager.findByEnterpriseProductIdentifier(organizationIdentifier, null, entProdId);
                for (Offer offer : nonEhrOfferList) {
                    offerIds.add(offer.getObjectId());
                }
            } else {
                abiToProductUpdate.ehrEnabledSiteCatalog++;
            }
        });
        if (!removeIdList.isEmpty()) {
            abiToProductUpdate.siteCatalogUpdated = siteCatalogDao.removeEnterpriseProductIdentifiersByIds(removeIdList);
            // Since there is no product, the offer is no longer valide. mark for delete.
            offerManager.deleteOffersByIds(offerIds);
        }
        return abiToProductUpdate;
    }

    public SiteCatalogRecord findByMeNaturalKey(String siteDoDDAC, String itemId, int packQty, String sosTypeCode) {
        return siteCatalogDao.findByMeNaturalKey(siteDoDDAC, itemId, packQty, sosTypeCode);
    }

    public Product buildProduct(AbiCatalogBase abiCatalogBase) {
        return mapper.getObject(Product.class, abiCatalogBase);
    }

    public void updateProduct(ABiCatalogRecordUpdate aBiCatalogRecordUpdate) {
        AbiCatalogBase abiCatalogBase = aBiCatalogRecordUpdate.abiCatalogRecord;
        Product product = buildProduct(abiCatalogBase);
        updateProduct(product);

        Set<String> epiSet = aBiCatalogRecordUpdate.epiSet;
        for (String epi : epiSet) {
            Product product1 = productDao.getProductByEnterpriseProductIdentifier(epi);
            if (product1 != null) {
                productDao.delete(product1);
            }
        }
    }

    public void updateProduct(Product product) {
        String enterpriseProdId = product.enterpriseProductIdentifier;

        Product persisted = productDao.findByEnterpriseProductIdentifier(enterpriseProdId);

        if (persisted == null) {
            productDao.insert(product);
        } else {
            product.setId(persisted.getId());
            productDao.update(product);
        }
    }

    public SiteCatalogRecord getTewlsRecord(Integer tlammCatalogSeqId) {
        return siteCatalogDao.getTewlsRecord(tlammCatalogSeqId);
    }

    public void updateSiteCatalog(SiteCatalogRecord siteCatalogRecord) {
        siteCatalogDao.update(siteCatalogRecord);
    }

    public Integer updateEnterpriseProductId(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        Integer updated = 0;
        if (oldEnterpriseProductIdentifier != null && newEnterpriseProductIdentifier != null &&
                !oldEnterpriseProductIdentifier.equals(newEnterpriseProductIdentifier)) {
            updated = siteCatalogDao.updateEnterpriseProductId(oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
        }
        return updated;
    }

    public Integer updateEpiFromMmcId(Integer mmcProductIdentifier, String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        return siteCatalogDao.updateEpiFromMmcId(mmcProductIdentifier, oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
    }

    public DmlssSupplier getDmlssSupplier(String siteDoddac, String sosCd) {
        return dmlssSupplierDao.getDmlssSupplier(siteDoddac, sosCd);

    }
}
