package logicole.servers.product.business;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.equipment.EItemMasterSupplyItemDeltaType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.product.OfferSellerUpdateResponse;
import logicole.common.datamodels.product.Product;
import logicole.common.datamodels.product.SiteCatalogOfferSync;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.BaseManager;
import logicole.servers.product.dao.OfferDao;
import logicole.servers.product.dao.ProductDao;
import logicole.servers.product.dao.SiteCatalogDao;
import logicole.servers.product.datamodel.AggResultId;
import logicole.servers.product.datamodel.EpiAggResult;
import logicole.servers.product.datamodel.OfferAggResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@ApplicationScoped
public class OfferManager extends BaseManager {

    @Inject
    private OfferDao offerDao;
    @Inject
    private ProductDao productDao;
    @Inject
    private SiteCatalogDao siteCatalogDao;
    @Inject
    private ProductManager productManager;
    @Inject
    private ObjectMapper objectMapper;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = offerDao;
    }

    public String aggregateSearchOffer(String searchText, String criteria, String projection, Integer limit) {
        return offerDao.aggregateSearchOffer(searchText, criteria, projection, limit);
    }

    public List<Offer> generateOffersFromItem(@NotNull String enterpriseItemIdentifier) {
        return siteCatalogDao.generateOffersFromItem(enterpriseItemIdentifier);
    }

    public List<Offer> findByEnterpriseItemIdentifier(String siteOrgId, String customerId, String enterpriseItemIdentifier) {
        return offerDao.findByEnterpriseItemIdentifier(siteOrgId, customerId, enterpriseItemIdentifier);
    }

    public List<Offer> findBySiteItemIdentifier(String siteOrgId, String customerId, String siteItemIdentifier) {
        return offerDao.findBySiteItemIdentifier(siteOrgId, customerId, siteItemIdentifier);
    }

    public List<Offer> findActiveEHROffersBySiteItemIdentifier(String siteOrgId, String customerId, String siteItemIdentifier) {
        return offerDao.findActiveEHROffersBySiteItemIdentifier(siteOrgId, customerId, siteItemIdentifier);
    }


    public List<Offer> findByEnterpriseProductIdentifier(String siteOrgId, String customerId, String enterpriseProductIdentifier) {
        return offerDao.findByEnterpriseProductIdentifier(siteOrgId, customerId, enterpriseProductIdentifier);
    }

    public List<Offer> findActiveEHROffersByEnterpriseProductIdentifier(String siteOrgId, String customerId, String enterpriseProductIdentifier) {
        return offerDao.findActiveEHROffersByEnterpriseProductIdentifier(siteOrgId, customerId, enterpriseProductIdentifier);
    }

    public List<Offer> findByManufacturerCatalogNumber(String siteOrgId, String manufCatNum) {
        return offerDao.findByManufacturerCatalogNumber(siteOrgId, manufCatNum);
    }

    public List<Offer> findByManufacturerNameAndCatalogNumber(String siteOrgId, String manufacturerNm, String manufCatNum) {
        return offerDao.findByManufacturerNameAndCatalogNumber(siteOrgId, manufacturerNm, manufCatNum);
    }

    public List<Offer> findByMMCId(String siteOrgId, Integer mmcId) {
        return offerDao.findByMMCId(siteOrgId, mmcId);
    }

    public List<Offer> findByNDC(String siteOrgId, String ndc) {
        return offerDao.findByNDC(siteOrgId, ndc);
    }

    public List<Offer> findByProductSeqId(String siteOrgId, Integer productSeqId) {
        return offerDao.findByProductSeqId(siteOrgId, productSeqId);
    }

    public List<Offer> findBySiteItemId(String siteOrgId, String siteItemId) {
        return offerDao.findBySiteItemId(siteOrgId, siteItemId);
    }

    public List<Offer> findBySiteCustomer(String siteId, String customerId) {
        return offerDao.findBySiteCustomer(siteId, customerId);
    }

    public Offer findRecordById(String id) {
        return offerDao.findById(id);
    }

    public List<String> getDistinctSellerNamesFromOffers() {
        return offerDao.getDistinct("sellerName");
    }

    public List<Offer> getOfferByEnterpriseItemIdentifier(@NotNull String organizationIdentifier, @NotNull String enterpriseItemIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", enterpriseItemIdentifier: \"" + enterpriseItemIdentifier + "\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByEnterpriseItemIdentifierDefault(@NotNull String organizationIdentifier, @NotNull String enterpriseItemIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", enterpriseItemIdentifier: \"" + enterpriseItemIdentifier + "\", defaultIndicator: \"Y\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByEnterpriseProductIdentifierDefault(@NotNull String organizationIdentifier, @NotNull String enterpriseProductIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", \"product.enterpriseProductIdentifier\": \"" + enterpriseProductIdentifier + "\", defaultIndicator: \"Y\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByEnterpriseItemIdentifierSeller(@NotNull String organizationIdentifier, @NotNull String enterpriseItemIdentifier, @NotNull String sellerName) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", enterpriseItemIdentifier: \"" + enterpriseItemIdentifier + "\", sellerName: \"" + sellerName + "\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByEnterpriseProductIdentifier(@NotNull String organizationIdentifier, @NotNull String enterpriseProductIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", \"product.enterpriseProductIdentifier\": \"" + enterpriseProductIdentifier + "\"}");
        return offerDao.getOfferList(filter);
    }

    public Offer getOfferById(@NotNull String id) {
        return offerDao.findById(id);
    }

    public List<Offer> getOfferByOrganizationIdentifier(@NotNull String organizationIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\"}");
        return offerDao.getOfferList(filter);
    }

    private Offer getOfferByPackaging(@NotNull String organizationIdentifier, @NotNull String customerIdentifier, @NotNull Integer siteIpPackSerial) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", customerIdentifier: \"" + customerIdentifier + "\", siteIpPackSerial: " + siteIpPackSerial + "}");
        return offerDao.getOffer(filter);
    }

    public List<Offer> getOfferByPartialEnterpriseProductIdentifier(@NotNull String organizationIdentifier, String partialProductIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", \"product.enterpriseProductIdentifier\": {$regex: \"" + partialProductIdentifier + "\"}}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByPartialProductIdentifier(@NotNull String organizationIdentifier, String partialProductIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", productIdentifier: {$regex: \"" + partialProductIdentifier + "\"}}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByProductIdentifier(@NotNull String organizationIdentifier, @NotNull String productIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", productIdentifier: \"" + productIdentifier + "\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferByProductIdentifierDefault(@NotNull String organizationIdentifier, @NotNull String productIdentifier) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", productIdentifier: \"" + productIdentifier + "\", defaultIndicator: \"Y\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOfferBySellerName(@NotNull String organizationIdentifier, @NotNull String sellerName) {
        Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", sellerName: \"" + sellerName + "\"}");
        return offerDao.getOfferList(filter);
    }

    public List<Offer> getOffers(@NotNull String filter) {
        Document filterDocument = Document.parse(filter);
        return offerDao.getOfferList(filterDocument);
    }

    public Offer saveOffer(@NotNull Offer offer, Date ehrLastItemSyncDate) {
        return saveOfferWithValidation(offer, ehrLastItemSyncDate);
    }

    public String saveOfferDocument(@NotNull String offer) {
        return offerDao.saveDocument(offer);
    }

    public OfferSellerUpdateResponse updateSellersInOffers(String changeToSellerId, String changeToSellerName, String changeToSellerType, List<String> sellerNamesToUpdate) {
        OfferSellerUpdateResponse response = new OfferSellerUpdateResponse();
        response.success = true;
        response.numberOffersUpdated = 0;
        for (String sellerName : sellerNamesToUpdate) {
            Long result = offerDao.updateSellerIdAndName(sellerName, changeToSellerId, changeToSellerName, changeToSellerType);
            response.numberOffersUpdated += result.intValue();
        }
        return response;
    }

    public Integer syncOffers(SiteCatalogOfferSync siteCatalogOfferSync) {
        SiteCatalogRecord siteCatalogRecord = siteCatalogOfferSync.siteCatalogRecord;
        AbiCatalogRecord abiCatalogRecord = siteCatalogOfferSync.abiCatalogRecord;
        boolean ehrChange = false;
        Date currentDate = Date.from(Instant.now());
        int offersUpdated = 0;
        List<Offer> updatedOffers = generateOffersFromItem(siteCatalogRecord.enterpriseItemIdentifier);
        Product product = productManager.buildProduct(abiCatalogRecord);
        if ( product != null ){
            logger.info("syncOffer started.  siteCatalogRecord.enterpriseItemIdentifier = " + siteCatalogRecord.enterpriseItemIdentifier);

            for (Offer updatedOffer : updatedOffers) {
                // Set this value is update and read happen in different MongoDB.
                updatedOffer.enterpriseProductIdentifier = product.enterpriseProductIdentifier;
                // Get matching offer for comparision
                Offer offer = getOfferByPackaging(updatedOffer.organizationIdentifier, updatedOffer.customerIdentifier, updatedOffer.siteIpPackSerial);
                if (offer == null) {
                    // Add offer
                    updatedOffer.isEhrCatalogItem = false;
                    updatedOffer.isActive = true;
                    updatedOffer.siteAddedDate = currentDate;
                    updatedOffer.siteUpdatedDate = currentDate;
                    updatedOffer.product = product;
                    // if the new sitecatalog is already deleted in site.
                    if (siteCatalogRecord.deleteInd.equals("Y")) {
                        updatedOffer.isActive = false;
                    }

                    offerDao.insert(updatedOffer);
                } else {
                    // Update existing offer
                    offer.siteItemIdentifier = updatedOffer.siteItemIdentifier;

                    if (siteCatalogRecord.deleteInd.equals("Y")) {
                        if (offer.isActive) {
                            offer.isActive = false;
                        }
                        if (offer.isEhrCatalogItem) {
                            if (DateUtil.safeDateEquals(offer.ehrDeletedDate, DateUtil.getMinValue())) {
                                offer.ehrDeletedDate = currentDate;
                                ehrChange = true;
                            }
                        }
                    }
                    if (siteCatalogRecord.deleteInd.equals("N") && !offer.isActive) {
                        offer.isActive = true;
                        if (offer.isEhrCatalogItem) {
                            if (!DateUtil.safeDateEquals(offer.ehrDeletedDate, DateUtil.getMinValue())) {
                                offer.ehrDeletedDate = DateUtil.getMinValue();
                                ehrChange = true;
                            }
                        }
                    }
                    if (offer.enterpriseProductIdentifier != null && !offer.enterpriseProductIdentifier.equals(updatedOffer.enterpriseProductIdentifier)) {
                        offer.previousEnterpriseProductIdentifier = offer.enterpriseProductIdentifier;
                        offer.enterpriseProductIdentifier = updatedOffer.enterpriseProductIdentifier;
                        offer.product = product;
                        if (offer.isEhrCatalogItem) {
                            ehrChange = true;
                        }
                    }
                    offer.commodityClassName = updatedOffer.commodityClassName;
                    offer.customerName = updatedOffer.customerName;
                    offer.defaultIndicator = updatedOffer.defaultIndicator;
                    offer.defaultSource = updatedOffer.defaultSource;
                    offer.effectiveDate = updatedOffer.effectiveDate;
                    offer.gtin = updatedOffer.gtin;
                    offer.expirationDate = updatedOffer.expirationDate;
                    offer.maximumOrderQuantity = updatedOffer.maximumOrderQuantity;
                    offer.minimumOrderQuantity = updatedOffer.minimumOrderQuantity;
                    offer.multipleOrderQuantity = updatedOffer.multipleOrderQuantity;
                    offer.nsn = updatedOffer.nsn;
                    offer.packageUnit = updatedOffer.packageUnit;
                    offer.pricingAgreementIdentifier = updatedOffer.pricingAgreementIdentifier;
                    offer.pricingAgreementType = updatedOffer.pricingAgreementType;
                    offer.productIdentifier = updatedOffer.productIdentifier;
                    //ToDo: replace sellerIdentifier with sellerRef at some point in 3.0.0
                    //offer.sellerIdentifier = updatedOffer.sellerIdentifier;
                    offer.sellerName = updatedOffer.sellerName;
                    offer.sellerProductIdentifier = updatedOffer.sellerProductIdentifier;
                    offer.sellerProductIdentifierType = updatedOffer.sellerProductIdentifierType;
                    offer.sellerType = updatedOffer.sellerType;
                    offer.siteIpPackSerial = updatedOffer.siteIpPackSerial;

                    // Process packaging change
                    if (!Objects.equals(offer.packageQuantity, updatedOffer.packageQuantity)) {
                        // Get enterprise packaging matching or closest to site packaging to use as EHR packaging

                        PackagingDetail enterprisePackaging = productDao.getEnterprisePackagingFromProduct(product, updatedOffer.packageQuantity);
                        if (!Objects.equals(offer.ehrPackageQuantity, enterprisePackaging.packageQuantity)) {
                            offer.ehrPackageQuantity = enterprisePackaging.packageQuantity;
                            if (offer.isEhrCatalogItem) {
                                ehrChange = true;
                            }
                        }
                        if (!Objects.equals(offer.ehrPackageUnit, enterprisePackaging.packageUnit)) {
                            offer.ehrPackageUnit = enterprisePackaging.packageUnit;
                            if (offer.isEhrCatalogItem) {
                                ehrChange = true;
                            }
                        }
                    }
                    offer.packageQuantity = updatedOffer.packageQuantity;
                    if (!Objects.equals(offer.price, updatedOffer.price)) {
                        offer.price = updatedOffer.price;
                        if (offer.isEhrCatalogItem) {
                            ehrChange = true;
                        }
                    }
                    offer.ehrPrice = offer.price;
                    offer.siteUpdatedDate = currentDate;

                    if (ehrChange) offer.ehrModifiedDate = currentDate;

                    offerDao.update(offer);

                    logger.info("syncOffer updated. offer id  = " + offer.getId() + ", enterpriseItemIdentifier = " + offer.enterpriseItemIdentifier);
                }
                offersUpdated++;
            }
            logger.info("syncOffer started.  siteCatalogRecord.enterpriseItemIdentifier = " + siteCatalogRecord.enterpriseItemIdentifier + ",  updatedCount = " + offersUpdated);
        }
        return offersUpdated;
    }


    public void syncOffers(ABiCatalogRecordUpdate aBiCatalogRecordUpdate) {

        AbiCatalogRecord record = aBiCatalogRecordUpdate.abiCatalogRecord;
        Product product = productManager.buildProduct(record);
        // ehr offers
        offerDao.updateWhereEhrFieldChanges(product, record.enterpriseProductIdentifier);
        handleEpichanges(aBiCatalogRecordUpdate, true, product);
        List<Offer> updatedOffers = offerDao.getEhrEnabledOfferByEnterpriseProductIdentifier(record.enterpriseProductIdentifier);

        for (Offer updatedOffer : updatedOffers) {
            boolean ehrChange = false;
            PackagingDetail enterprisePackaging = productDao.getEnterprisePackagingFromProduct(product, updatedOffer.packageQuantity);
            if (!Objects.equals(updatedOffer.ehrPackageQuantity, enterprisePackaging.packageQuantity)) {
                updatedOffer.ehrPackageQuantity = enterprisePackaging.packageQuantity;
                ehrChange = true;
            }
            if (!Objects.equals(updatedOffer.ehrPackageUnit, enterprisePackaging.packageUnit)) {
                updatedOffer.ehrPackageUnit = enterprisePackaging.packageUnit;
                ehrChange = true;
            }

            if (ehrChange) {
                updatedOffer.ehrPrice = updatedOffer.price;
                updatedOffer.ehrModifiedDate = new Date();
                offerDao.update(updatedOffer);
            }
        }

        // non ehr offers
        offerDao.updateOfferProduct(product.enterpriseProductIdentifier, product);
        handleEpichanges(aBiCatalogRecordUpdate, false, product);
        this.removeDuplicates(record.enterpriseProductIdentifier);

    }

    void handleEpichanges(ABiCatalogRecordUpdate aBiCatalogRecordUpdate, Boolean isEhrCatalogItem, Product product) {
        AbiCatalogRecord record = aBiCatalogRecordUpdate.abiCatalogRecord;
        String updatedEpi = record.enterpriseProductIdentifier;

        Set<String> epiSet = aBiCatalogRecordUpdate.epiSet;

        for (String epi : epiSet) {
            offerDao.updateOfferProduct(epi, product);
            offerDao.updateEPI(epi, updatedEpi, isEhrCatalogItem);
        }


    }

    public List<Offer> textSearchOffer(String siteId, String searchString) {
        return offerDao.textSearchOffer(siteId, searchString);
    }

    public List<Offer> findEhrBySiteCustomer(String siteId, String customerId, Date sinceDate) {
        return offerDao.findEhrBySiteCustomer(siteId, customerId, sinceDate);
    }

    public List<Offer> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        return offerDao.findByEHRSearchCriteria(ehrSearchCriteria);
    }

    public List<Offer> addOffersToEHRCatalog(String[] offerIds) {
        List<Offer> offers = new ArrayList<>();

        for (String offerId : offerIds) {
            Offer offer = offerDao.findById(offerId);
            if (offer != null && !offer.isEhrCatalogItem) {
                offer = setOfferEhrEnabled(offer.getId(), true, null);
                offers.add(offer);
            }
        }

        return offers;
    }

    public Offer saveOfferWithValidation(Offer offer, Date ehrLastItemSyncDate) {

        int updatedCount = 0;
        int addedCount = 0;
        int deletedCount = 0;

        addedCount = offerDao.disableAddedIsEHRCatalogItemAfterLastSyncDate(offer, ehrLastItemSyncDate);
        deletedCount = offerDao.disableDeletedIsEHRCatalogItemAfterLastSyncDate(offer, ehrLastItemSyncDate);
        updatedCount = offerDao.validateEhrOffer(offer, ehrLastItemSyncDate);

        //EHR  true - update ehrpackageUnit.
        if (offer.isEhrCatalogItem) {
            boolean ehrChange = false;

            PackagingDetail enterprisePackaging = productDao.getEnterprisePackagingFromProduct(offer.product, offer.packageQuantity);

            if (!Objects.equals(offer.ehrPackageQuantity, enterprisePackaging.packageQuantity)) {
                offer.ehrPackageQuantity = enterprisePackaging.packageQuantity;
                ehrChange = true;
            }
            if (!Objects.equals(offer.ehrPackageUnit, enterprisePackaging.packageUnit)) {
                offer.ehrPackageUnit = enterprisePackaging.packageUnit;
                ehrChange = true;
            }
            if (ehrChange) {
                offer.ehrPrice = offer.price;
            }
        }

        Date added;
        Date deleted;
        if (offer.isEhrCatalogItem) {
            if ((updatedCount == 0 || addedCount > 0) && deletedCount == 0) {
                added = new Date();
            } else {
                added = null;
            }
            deleted = null;
        } else {
            added = null;
            if (addedCount > 0 || deletedCount > 0) {
                deleted = null;
            } else {
                deleted = new Date();
            }

        }

        if (offer.isEhrCatalogItem == false && (DateUtil.safeDateCompare(offer.ehrAddedDate, ehrLastItemSyncDate) > 0)) {
            deleted = null;
        } else if (offer.isEhrCatalogItem && (DateUtil.safeDateCompare(offer.ehrDeletedDate, ehrLastItemSyncDate) > 0)) {
            added = null;
            deleted = null;
        }

        offer.ehrAddedDate = added;
        offer.ehrDeletedDate = deleted;
        offer.ehrModifiedDate = new Date();

        return offerDao.save(offer);

    }

    public Offer setOfferEhrEnabled(String id, boolean isEhrCatalogItem, Date ehrLastItemSyncDate) {
        Offer offer = offerDao.findById(id);
        offer.isEhrCatalogItem = isEhrCatalogItem;
        return saveOfferWithValidation(offer, ehrLastItemSyncDate);
    }

    public Boolean enterpriseProductIdentifierisEhrCatalogItem(String enterpriseProductIdentifier) {
        return (offerDao.getRecordCountByEnterpriseProductIdentifierEHREnabled(enterpriseProductIdentifier) > 0);
    }

    public void removeDuplicates(String enterpriseProductId) {

        List<Document> docs = offerDao.getEpiDuplicates(enterpriseProductId);
        List<EpiAggResult> aggResults = objectMapper.getList(EpiAggResult[].class, docs);

//        List<EpiAggResult> aggResults objectMapper.
        List<ObjectId> ids = new ArrayList<>();

        for (EpiAggResult result : aggResults) {
            AggResultId agg = result._id;
            List<Offer> offers = offerDao.getOffersByNaturalKey(agg.epi, agg.custId,
                    agg.orgId, agg.packageQuantity, agg.packageUnit, agg.sellerType);

            if (offers.size() > 0) {
                ids.addAll(getIdsToDelete(offers));
            }
        }

        if (ids.size() > 0) {
            // offerDao.updateOfferEhrEnabled(ids, false, null );
            offerDao.deleteByIds(ids);
        }
    }

    Collection<? extends ObjectId> getIdsToDelete(List<Offer> offers) {
        List ids = new ArrayList();
        boolean ehrFound = false;

        // skip the ehr enabled offer
        for (Offer offer : offers) {
            if (ehrFound) {
                ids.add(offer.getObjectId());
            } else {
                if (offer.isEhrCatalogItem) {
                    ehrFound = true;
                } else {
                    ids.add(offer.getObjectId());
                }
            }
        }

        // if there was not an ehr (skipped) then remove one to keep a single duplicate.
        if (!ehrFound) {
            ids.remove(0);
        }
        return ids;
    }

    public List<Document> getEpiDuplicates(String enterpriseProductId) {
        return offerDao.getEpiDuplicates(enterpriseProductId);
    }

    public long getEHREnabledenterpriseProductIdentifierCount(List<String> enterpriseProductIdentifiers) {
        List<Document> aggregation = offerDao.getRecordCountByEnterpriseProductIdentifiersEHREnabled(enterpriseProductIdentifiers);

        List<OfferAggResult> aggResults = objectMapper.getList(OfferAggResult[].class, aggregation);

        return aggResults.size() > 0 ? aggResults.get(0).count : 0;
    }

    public void deleteOffersByIds(List<ObjectId> ids) {
        offerDao.deleteByIds(ids);
    }

    public EItemMasterSupplyItemDeltaType getProductEHRDeltaType(Date lastCatRequestDate, String enterpriseProductIdentifier) {
        return offerDao.getProductEHRDeltaType(lastCatRequestDate,enterpriseProductIdentifier);
    }
}