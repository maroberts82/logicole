package logicole.apis.product;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.ehr.equipment.EItemMasterSupplyItemDeltaType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.product.OfferSellerUpdateResponse;
import logicole.common.datamodels.product.SiteCatalogOfferSync;
import org.bson.Document;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/offer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOfferMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/aggregateSearchOffer")
    String aggregateSearchOffer(@QueryParam("searchText") String searchText, @QueryParam("criteria") String criteria, @QueryParam("projection") String projection, @QueryParam("limit") Integer limit);

    @GET
    @Path("/getDistinctSellerNamesFromOffers")
    List<String> getDistinctSellerNamesFromOffers();

    @GET
    @Path("/getOfferByEnterpriseItemIdentifier")
    List<Offer> getOfferByEnterpriseItemIdentifier( @QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @GET
    @Path("/getOfferByEnterpriseItemIdentifierDefault")
    List<Offer> getOfferByEnterpriseItemIdentifierDefault( @QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @GET
    @Path("/getOfferByEnterpriseItemIdentifierSeller")
    List<Offer> getOfferByEnterpriseItemIdentifierSeller( @QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier, @QueryParam("sellerName") String sellerName);

    @GET
    @Path("/getOfferByEnterpriseProductIdentifier")
    List<Offer> getOfferByEnterpriseProductIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getOfferByEnterpriseProductIdentifierDefault")
    List<Offer> getOfferByEnterpriseProductIdentifierDefault( @QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getOfferById")
    Offer getOfferById(@QueryParam("id") String id);

    @GET
    @Path("/getOfferByOrganizationIdentifier")
    List<Offer> getOfferByOrganizationIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier);

    @GET
    @Path("/getOfferByPartialEnterpriseProductIdentifier")
    List<Offer> getOfferByPartialEnterpriseProductIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("partialProductIdentifier") String partialProductIdentifier);

    @GET
    @Path("/getOfferByPartialProductIdentifier")
    List<Offer> getOfferByPartialProductIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("partialProductIdentifier") String partialProductIdentifier);

    @GET
    @Path("/getOfferByProductIdentifier")
    List<Offer> getOfferByProductIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("productIdentifier") String productIdentifier);

    @GET
    @Path("/getOfferByProductIdentifierDefault")
    List<Offer> getOfferByProductIdentifierDefault( @QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("productIdentifier") String productIdentifier);

    @GET
    @Path("/getOfferBySellerName")
    List<Offer> getOfferBySellerName(@QueryParam("organizationIdentifier") String organizationIdentifier, @QueryParam("sellerName") String sellerName);

    @GET
    @Path("/getOffers")
    List<Offer> getOffers(@QueryParam("filter") String filter);

    @PUT
    @Path("/saveOffer")
    Offer saveOffer(Offer offer, @QueryParam("ehrLastItemSyncDate") Date ehrLastItemSyncDate);

    @PUT
    @Path("/saveOfferDocument")
    String saveOfferDocument(String offer);

    @PUT
    @Path("/syncOffers")
    Integer syncOffers(SiteCatalogOfferSync siteCatalogOfferSync);

    @GET
    @Path("/textSearchOffer")
    List<Offer> textSearchOffer(@QueryParam("siteId") String siteId, @QueryParam("searchString") String searchString);

    @PUT
    @Path("/updateSellersInOffers")
    OfferSellerUpdateResponse updateSellersInOffers(@QueryParam("changeToSellerId") String changeToSellerId, @QueryParam("changeToSellerName") String changeToSellerName, @QueryParam("changeToSellerType") String changeToSellerType, List<String> sellerNamesToUpdate);

    @GET
    @Path("/findByEnterpriseProductIdentifier")
    List<Offer> findByEnterpriseProductIdentifier(@QueryParam("siteOrgId") String siteOrgId,
                                                  @QueryParam("customerId") String customerId,
                                                  @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);


    @GET
    @Path("/findActiveEHROffersByEnterpriseProductIdentifier")
    List<Offer> findActiveEHROffersByEnterpriseProductIdentifier(@QueryParam("siteOrgId") String siteOrgId,
                                                                 @QueryParam("customerId") String customerId,
                                                                 @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/findByEnterpriseItemIdentifier")
    List<Offer> findByEnterpriseItemIdentifier(@QueryParam("siteOrgId") String siteOrgId,
                                               @QueryParam("customerId") String customerId,
                                               @QueryParam("enterpriseItemIdentifier") String enterpriseItemIdentifier);

    @GET
    @Path("/findBySiteItemIdentifier")
    List<Offer> findBySiteItemIdentifier(@QueryParam("siteOrgId") String siteOrgId,
                                         @QueryParam("customerId") String customerId,
                                         @QueryParam("siteItemIdentifier") String siteItemIdentifier);

    @GET
    @Path("/findActiveEHROffersBySiteItemIdentifier")
    List<Offer> findActiveEHROffersBySiteItemIdentifier(@QueryParam("siteOrgId") String siteOrgId,
                                         @QueryParam("customerId") String customerId,
                                         @QueryParam("siteItemIdentifier") String siteItemIdentifier);

    @GET
    @Path("/findByNDC")
    List<Offer> findByNDC(@QueryParam("siteOrgId") String siteOrgId,
                                      @QueryParam("ndc") String ndc);

    @GET
    @Path("/findByManufacturerNameAndCatalogNumber")
    List<Offer> findByManufacturerNameAndCatalogNumber(@QueryParam("siteOrgId") String siteOrgId,
                                                                   @QueryParam("manufacturerNm") String manufacturerNm,
                                                                   @QueryParam("manufCatNum") String manufCatNum);

    @GET
    @Path("/findByManufacturerCatalogNumber")
    List<Offer> findByManufacturerCatalogNumber(@QueryParam("siteOrgId") String siteOrgId,
                                                            @QueryParam("manufCatNum") String manufCatNum);

    @GET
    @Path("/findByMMCId")
    List<Offer> findByMMCId(@QueryParam("siteOrgId") String siteOrgId,
                            @QueryParam("mmcId") Integer mmcId);

    @GET
    @Path("/findBySiteItemId")
    List<Offer> findBySiteItemId(@QueryParam("siteOrgId") String siteOrgId,
                                 @QueryParam("siteItemId") String siteItemId);

    @GET
    @Path("/findByProductSeqId")
    List<Offer> findByProductSeqId(@QueryParam("siteOrgId") String siteOrgId,
                                               @QueryParam("productSeqId") Integer productSeqId);

    @GET
    @Path("/findRecordById")
    Offer findRecordById(@QueryParam("id") String id);

    @GET
    @Path("/findEhrBySiteCustomer")
    List<Offer> findEhrBySiteCustomer(@QueryParam("siteId") String siteId,
                                      @QueryParam("customerId") String customerId,
                                      @QueryParam("sinceDate") Date sinceDate);

    @POST
    @Path("/findByEHRSearchCriteria")
    List<Offer> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria);

    @POST
    @Path("/addOffersToEHRCatalog")
    List<Offer> addOffersToEHRCatalog(String[] offerIds);

    @POST
    @Path("/setItemEhrEnabled")
    Offer setItemEhrEnabled(@QueryParam("id") String id,
                            @QueryParam("isEhrEnabled") boolean isEhrEnabled,
                            @QueryParam("ehrLastItemSyncDate") Date ehrLastItemSyncDate);
    @POST
    @Path("/updateOfferProductData")
    void updateOfferProductData(ABiCatalogRecordUpdate aBiCatalogRecordUpdate);

    @GET
    @Path("/enterpriseProductIdentifierIsEHREnabled")
    Boolean enterpriseProductIdentifierIsEHREnabled(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("getEpiDuplicates")
    List<Document> getEpiDuplicates(@QueryParam("epi") String enterpriseProductId);

    @POST
    @Path("/getEHREnabledenterpriseProductIdentifierCount")
    long getEHREnabledenterpriseProductIdentifierCount(List<String> enterpriseProductIdentifiers);

    @GET
    @Path("/getProductEHRDeltaType")
    EItemMasterSupplyItemDeltaType getProductEHRDeltaType(@QueryParam("lastCatRequestDate") Date lastCatRequestDate,
                                @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);
}
