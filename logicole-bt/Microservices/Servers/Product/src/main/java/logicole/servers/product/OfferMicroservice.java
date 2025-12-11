package logicole.servers.product;

import logicole.apis.product.IOfferMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.ehr.equipment.EItemMasterSupplyItemDeltaType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.product.OfferSellerUpdateResponse;
import logicole.common.datamodels.product.SiteCatalogOfferSync;
import logicole.common.servers.servers.Microservice;
import logicole.servers.product.business.OfferManager;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class OfferMicroservice extends Microservice implements IOfferMicroserviceApi {
    @Inject
    private OfferManager offerManager;

    public OfferMicroservice() {
        super("Product Offer");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = offerManager;
    }

    @Override
    public String aggregateSearchOffer(@QueryParam("searchText") String searchText, @QueryParam("criteria") String criteria, @QueryParam("projection") String projection, @QueryParam("limit") Integer limit) {
        return offerManager.aggregateSearchOffer(searchText, criteria, projection, limit);
    }

    @Override
    public List<String> getDistinctSellerNamesFromOffers() {
        return offerManager.getDistinctSellerNamesFromOffers();
    }

    @Override
    public List<Offer> getOfferByEnterpriseItemIdentifier(String organizationIdentifier, String enterpriseItemIdentifier) {
        return offerManager.getOfferByEnterpriseItemIdentifier(organizationIdentifier, enterpriseItemIdentifier);
    }

    @Override
    public List<Offer> getOfferByEnterpriseItemIdentifierDefault(String organizationIdentifier, String enterpriseItemIdentifier) {
        return offerManager.getOfferByEnterpriseItemIdentifierDefault(organizationIdentifier, enterpriseItemIdentifier);
    }

    @Override
    public List<Offer> getOfferByEnterpriseItemIdentifierSeller(String organizationIdentifier, String enterpriseItemIdentifier, String sellerName) {
        return offerManager.getOfferByEnterpriseItemIdentifierSeller(organizationIdentifier, enterpriseItemIdentifier, sellerName);
    }

    @Override
    public List<Offer> getOfferByEnterpriseProductIdentifier(String organizationIdentifier, String enterpriseProductIdentifier) {
        return offerManager.getOfferByEnterpriseProductIdentifier(organizationIdentifier, enterpriseProductIdentifier);
    }

    @Override
    public List<Offer> getOfferByEnterpriseProductIdentifierDefault(String organizationIdentifier, String enterpriseProductIdentifier) {
        return offerManager.getOfferByEnterpriseProductIdentifierDefault(organizationIdentifier, enterpriseProductIdentifier);
    }

    @Override
    public Offer getOfferById(String id) {
        return offerManager.getOfferById(id);
    }

    @Override
    public List<Offer> getOfferByOrganizationIdentifier(String organizationIdentifier) {
        return offerManager.getOfferByOrganizationIdentifier(organizationIdentifier);
    }

    @Override
    public List<Offer> getOfferByPartialEnterpriseProductIdentifier(String organizationIdentifier, String partialProductIdentifier) {
        return offerManager.getOfferByPartialEnterpriseProductIdentifier(organizationIdentifier, partialProductIdentifier);
    }

    @Override
    public List<Offer> getOfferByPartialProductIdentifier(String organizationIdentifier, String partialProductIdentifier) {
        return offerManager.getOfferByPartialProductIdentifier(organizationIdentifier, partialProductIdentifier);
    }

    @Override
    public List<Offer> getOfferByProductIdentifier(String organizationIdentifier, String productIdentifier) {
        return offerManager.getOfferByProductIdentifier(organizationIdentifier, productIdentifier);
    }

    @Override
    public List<Offer> getOfferByProductIdentifierDefault(String organizationIdentifier, String productIdentifier) {
        return offerManager.getOfferByProductIdentifierDefault(organizationIdentifier, productIdentifier);
    }

    @Override
    public List<Offer> getOfferBySellerName(String organizationIdentifier, String sellerName) {
        return offerManager.getOfferBySellerName(organizationIdentifier, sellerName);
    }

    @Override
    public List<Offer> getOffers(String filter) {
        return offerManager.getOffers(filter);
    }

    @Override
    public Offer saveOffer(Offer offer, Date ehrLastItemSyncDate) {
        return offerManager.saveOffer(offer, ehrLastItemSyncDate);
    }

    @Override
    public String saveOfferDocument(@QueryParam("offer") String offer) {
        return offerManager.saveOfferDocument(offer);
    }

    @Override
    public Integer syncOffers(SiteCatalogOfferSync siteCatalogOfferSync) {
        return offerManager.syncOffers(siteCatalogOfferSync);
    }

    @Override
    public List<Offer> textSearchOffer(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString) {
        return offerManager.textSearchOffer(siteId, searchString);
    }

    @Override
    public OfferSellerUpdateResponse updateSellersInOffers(String changeToSellerId, String changeToSellerName, String changeToSellerType, List<String> sellerNamesToUpdate) {
        return offerManager.updateSellersInOffers(changeToSellerId, changeToSellerName, changeToSellerType, sellerNamesToUpdate);
    }

    @Override
    public List<Offer> findByEnterpriseProductIdentifier(String siteOrgId,
                                                         String customerId,
                                                         String enterpriseProductIdentifier) {
        return offerManager.findByEnterpriseProductIdentifier(siteOrgId, customerId, enterpriseProductIdentifier);
    }

    @Override
    public List<Offer> findActiveEHROffersByEnterpriseProductIdentifier(String siteOrgId,
                                                                        String customerId,
                                                                        String enterpriseProductIdentifier) {
        return offerManager.findActiveEHROffersByEnterpriseProductIdentifier(siteOrgId, customerId, enterpriseProductIdentifier);
    }

    @Override
    public List<Offer> findByEnterpriseItemIdentifier(String siteOrgId,
                                                      String customerId,
                                                      String enterpriseItemIdentifier) {
        return offerManager.findByEnterpriseItemIdentifier(siteOrgId, customerId, enterpriseItemIdentifier);
    }

    @Override
    public List<Offer> findBySiteItemIdentifier(String siteOrgId,
                                                String customerId,
                                                String siteItemIdentifier) {
        return offerManager.findBySiteItemIdentifier(siteOrgId, customerId, siteItemIdentifier);
    }

    @Override
    public List<Offer> findActiveEHROffersBySiteItemIdentifier(String siteOrgId,
                                                String customerId,
                                                String siteItemIdentifier) {
        return offerManager.findActiveEHROffersBySiteItemIdentifier(siteOrgId, customerId, siteItemIdentifier);
    }

    @Override
    public List<Offer> findByNDC(String siteOrgId, String ndc) {
        return offerManager.findByNDC(siteOrgId, ndc);
    }

    @Override
    public List<Offer> findByManufacturerNameAndCatalogNumber(String siteOrgId, String manufacturerNm, String manufCatNum) {
        return offerManager.findByManufacturerNameAndCatalogNumber(siteOrgId, manufacturerNm, manufCatNum);
    }

    @Override
    public List<Offer> findByManufacturerCatalogNumber(String siteOrgId, String manufCatNum) {
        return offerManager.findByManufacturerCatalogNumber(siteOrgId, manufCatNum);
    }

    @Override
    public List<Offer> findByMMCId(String siteOrgId, Integer mmcId) {
        return offerManager.findByMMCId(siteOrgId, mmcId);
    }

    @Override
    public List<Offer> findBySiteItemId(String siteOrgId, String siteItemId) {
        return offerManager.findBySiteItemId(siteOrgId, siteItemId);
    }

    @Override
    public List<Offer> findByProductSeqId(String siteOrgId, Integer productSeqId) {
        return offerManager.findByProductSeqId(siteOrgId, productSeqId);
    }

    @Override
    public Offer findRecordById(String id) {
        return offerManager.findRecordById(id);
    }

    @Override
    public List<Offer> findEhrBySiteCustomer(String siteId, String customerId, Date sinceDate) {
        return offerManager.findEhrBySiteCustomer(siteId, customerId, sinceDate);
    }

    @Override
    public List<Offer> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        return offerManager.findByEHRSearchCriteria(ehrSearchCriteria);
    }

    @Override
    public List<Offer> addOffersToEHRCatalog(String[] offerIds) {
        return offerManager.addOffersToEHRCatalog(offerIds);
    }

    @Override
    public void updateOfferProductData(ABiCatalogRecordUpdate record) {
        offerManager.syncOffers(record);
    }

   @Override
   public Offer setItemEhrEnabled(String id, boolean isEhrCatalogItem, Date ehrLastItemSyncDate) {
       return offerManager.setOfferEhrEnabled(id, isEhrCatalogItem, ehrLastItemSyncDate);
   }

    @Override
    public Boolean enterpriseProductIdentifierIsEHREnabled(String enterpriseProductIdentifier) {
        return offerManager.enterpriseProductIdentifierisEhrCatalogItem(enterpriseProductIdentifier);
    }

    @Override
    public List<Document> getEpiDuplicates(String enterpriseProductId) {
        return offerManager.getEpiDuplicates(enterpriseProductId);
    }

    @Override
    public long getEHREnabledenterpriseProductIdentifierCount(List<String> enterpriseProductIdentifiers) {
        return offerManager.getEHREnabledenterpriseProductIdentifierCount(enterpriseProductIdentifiers);
    }
    @Override
    public EItemMasterSupplyItemDeltaType getProductEHRDeltaType(Date lastCatRequestDate, String enterpriseProductIdentifier) {
        return offerManager.getProductEHRDeltaType(lastCatRequestDate,enterpriseProductIdentifier);
    }
}
