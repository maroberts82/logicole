package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.SoftwareNomenclatureRef;
import logicole.common.datamodels.asset.management.AccountingStatus;
import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.DurableItemRenewalInformation;
import logicole.common.datamodels.asset.management.DurableItemsOnLoan;
import logicole.common.datamodels.asset.management.EquipmentItemRenewalInformation;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.asset.management.MEEquipmentType;
import logicole.common.datamodels.asset.management.MELossRequest;
import logicole.common.datamodels.asset.management.MedicalEquipmentGainDTO;
import logicole.common.datamodels.asset.management.MedicalEquipmentSearchResults;
import logicole.common.datamodels.asset.management.METransferRequest;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoan;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoanSearchResults;
import logicole.common.datamodels.asset.management.MedicalEquipmentItemsOnLoan;
import logicole.common.datamodels.asset.management.MedicalEquipmentSoftware;
import logicole.common.datamodels.asset.management.OperatingSystemRef;
import logicole.common.datamodels.asset.management.Ownership;
import logicole.common.datamodels.asset.management.SoftwareCompanyRef;
import logicole.common.datamodels.asset.management.TransactionReason;
import logicole.common.datamodels.asset.management.TransactionReasonRef;
import logicole.common.datamodels.asset.management.dropDownFeeders.MEConditionEntry;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/medicalequipment")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMedicalEquipmentMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addDurableItemsToLoan")
    MedicalEquipmentAssetLoan addDurableItemsToLoan(@QueryParam("id") String loanId, List<DurableItemsOnLoan> durableItemsList);

    @POST
    @Path("/addEquipmentItemsToLoan")
    MedicalEquipmentAssetLoan addEquipmentItemsToLoan(@QueryParam("id") String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsList);

    @POST
    @Path("/addMedicalEquipmentAssetLoanNote")
    MedicalEquipmentAssetLoan addMedicalEquipmentAssetLoanNote(@QueryParam("id") String loanId, Note note);

    @GET
    @Path("/doesCustomerHaveAccountableEquipment")
    boolean doesCustomerHaveAccountableEquipment(@QueryParam("id") String customerId);

    @POST
    @Path("/removeMedicalEquipmentAssetLoanNote")
    MedicalEquipmentAssetLoan removeMedicalEquipmentAssetLoanNote(@QueryParam("id") String loanId, Note note);

    @POST
    @Path("/renewDurableItemsOnLoan")
    void renewDurableItemsOnLoan(DurableItemRenewalInformation durableItemRenewalInformation);

    @POST
    @Path("/returnDurableItemsFromLoan")
    MedicalEquipmentAssetLoan returnDurableItemsFromLoan(@QueryParam("id") String loanId, List<DurableItemsOnLoan> durableItemsOnLoanList);

    @POST
    @Path("/renewEquipmentItemsOnLoan")
    void renewEquipmentItemsOnLoan(EquipmentItemRenewalInformation equipmentItemRenewalInformation);

    @POST
    @Path("/returnEquipmentItemsFromLoan")
    MedicalEquipmentAssetLoan returnEquipmentItemsFromLoan(@QueryParam("id") String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsToReturnList);

    @POST
    @Path("/saveMedicalEquipment")
    Asset saveMedicalEquipment(Asset asset);

    @POST
    @Path("/saveMedicalEquipmentAssetLoan")
    MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoan(MedicalEquipmentAssetLoan loan);

    @POST
    @Path("/saveMedicalEquipmentAssetLoanNote")
    MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoanNote(@QueryParam("id") String loanId, Note note);

    @POST
    @Path("/saveTransfer")
    List<Asset> saveTransfer(METransferRequest meTransferRequest);

    @POST
    @Path("/saveLoss")
    List<Asset> saveLoss(MELossRequest meLossRequest);

    @POST
    @Path("/gainMedicalEquipment")
    List<Asset> gainMedicalEquipment(MedicalEquipmentGainDTO medicalEquipmentGainDTO);

    @GET
    @Path("/generateEcn")
    String generateEcn(@QueryParam("siteOrgId") String siteOrgId);

    @GET
    @Path("/generateMedicalEquipmentLoanIdentifier")
    String generateMedicalEquipmentLoanIdentifier(@QueryParam("siteOrgId") String siteOrgId);

    @GET
    @Path("/getSearchEngine")
    ESearchEngine getSearchEngine();

    @POST
    @Path("/getManufacturersByOrgIds")
    List<Manufacturer> getManufacturersByOrgIds(List<String> organizationIds);

    @POST
    @Path("/getMedicalEquipmentLoanSearchResults")
    SearchResult<MedicalEquipmentAssetLoanSearchResults> getMedicalEquipmentLoanSearchResults(SearchInput searchInput);

    @POST
    @Path("/getMedicalEquipmentSearchResults")
    SearchResult<MedicalEquipmentSearchResults> getMedicalEquipmentSearchResults(SearchInput searchInput);

    @GET
    @Path("/getAccountingStatus")
    List<AccountingStatus> getAccountingStatus();

    @GET
    @Path("/getCustodianByCustomerId")
    Custodian getCustodianByCustomerId(@QueryParam("customerId") String customerId);

    @GET
    @Path("/getDurableItemsByLoanId")
    List<DurableItemsOnLoan> getDurableItemsByLoanId(@QueryParam("id") String loanId);

    @GET
    @Path("/getEquipmentItemsByLoanId")
    List<MedicalEquipmentItemsOnLoan> getEquipmentItemsByLoanId(@QueryParam("id") String loanId);

    @GET
    @Path("/getEquipmentItemsWithNoLoanId")
    List<Asset> getEquipmentItemsWithNoLoanId(@QueryParam("id") String customerId);

    @GET
    @Path("/getMedicalEquipmentAssetLoanRecordById")
    MedicalEquipmentAssetLoan getMedicalEquipmentAssetLoanRecordById(@QueryParam("id") String id);

    @GET
    @Path("/getMedicalEquipmentByECN")
    Asset getMedicalEquipmentByECN(@QueryParam("ecn") String ecn, @QueryParam("siteOrgId") String siteOrgId);

    @GET
    @Path("/getMedicalEquipmentBySerial")
    Asset getMedicalEquipmentBySerial(@QueryParam("serialNumber") String serialNumber,
                                      @QueryParam("siteOrgId") String siteOrgId,
                                      @QueryParam("nameplateModel") String nameplateModel,
                                      @QueryParam("manufactureId") String manufactureId);

    @GET
    @Path("/getMEConditions")
    List<MEConditionEntry> getMEConditions();

    @GET
    @Path("/getMEEquipmentTypes")
    List<MEEquipmentType> getMEEquipmentTypes();

    @GET
    @Path("/getLossFormNumbers")
    List<String> getLossFormNumbers();

    @GET
    @Path("/getOwnership")
    List<Ownership> getOwnership();

    @GET
    @Path("/getSystemECNList")
    List<AssetRef> getSystemECNList(@QueryParam("siteOrgId") String siteOrgId);

    @POST
    @Path("/saveGeneralInformation")
    Asset saveGeneralInformation(Asset asset);

    @POST
    @Path("/saveLocationInformation")
    Asset saveLocationInformation(@QueryParam("id") String id, LocationInformation locationInformation);

    @POST
    @Path("/saveMEAssetWarranty")
    Asset saveMEAssetWarranty(@QueryParam("id") String id, AcquisitionInformation acquisitionInformation);

    @POST
    @Path("/saveMedicalEquipmentLoanFromInformation")
    MedicalEquipmentAssetLoan saveMedicalEquipmentLoanFromInformation(MedicalEquipmentAssetLoan loan);

    @POST
    @Path("/saveMedicalEquipmentLoanToInformation")
    MedicalEquipmentAssetLoan saveMedicalEquipmentLoanToInformation(MedicalEquipmentAssetLoan loan);

    @POST
    @Path("/saveOwnerCustodianInformation")
    Asset saveOwnerCustodianInformation(@QueryParam("id") String id, Asset asset);

    @GET
    @Path("/setMEAssetActive")
    Asset setMEAssetActive(@QueryParam("assetId") String assetId);

    @GET
    @Path("/setMEAssetInactive")
    Asset setMEAssetInactive(@QueryParam("assetId") String assetId);

    @GET
    @Path("/getTransactionReasonsByCode")
    List<TransactionReasonRef> getTransactionReasonsByCode(@QueryParam("code") String code);

    @GET
    @Path("/getTransactionReasonByReasonCode")
    TransactionReasonRef getTransactionReasonByReasonCode(@QueryParam("reasonCode") String reasonCode);

    @GET
    @Path("/getTransactionReasonById")
    TransactionReason getTransactionReasonsById(@QueryParam("id") String id);

    @POST
    @Path("/getEquipmentSoftwareSearchResults")
    SearchResult<MedicalEquipmentSoftware> getEquipmentSoftwareSearchResults(SearchInput searchInput);

    @GET
    @Path("/getEquipmentSoftwareById")
    MedicalEquipmentSoftware getEquipmentSoftwareById(@QueryParam("id") String id);

    @GET
    @Path("/getSoftwareCompanies")
    List<SoftwareCompanyRef> getSoftwareCompanies();

    @GET
    @Path("/getOperatingSystems")
    List<OperatingSystemRef> getOperatingSystems();

    @POST
    @Path("/saveEquipmentSoftware")
    MedicalEquipmentSoftware saveEquipmentSoftware(MedicalEquipmentSoftware medicalEquipmentSoftware);

    @POST
    @Path("/saveEquipmentSoftwareLicense")
    MedicalEquipmentSoftware saveEquipmentSoftwareLicense(MedicalEquipmentSoftware medicalEquipmentSoftware);

    @GET
    @Path("/getSoftwareNomenclatures")
    List<SoftwareNomenclatureRef> getSoftwareNomenclatures();

    @POST
    @Path("/addEquipmentSoftwareNote")
    MedicalEquipmentSoftware addEquipmentSoftwareNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveEquipmentSoftwareNote")
    MedicalEquipmentSoftware saveEquipmentSoftwareNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/removeEquipmentSoftwareNote")
    MedicalEquipmentSoftware removeEquipmentSoftwareNote(@QueryParam("id") String id, Note note);

    @GET
    @Path("/getMedicalEquipmentSoftwareByAssetId")
    List<MedicalEquipmentSoftware> getMedicalEquipmentSoftwareByAssetId(@QueryParam("assetId") String assetId);

    @GET
    @Path("/getAvailableEquipment")
    List<Asset> getAvailableEquipment(@QueryParam("customerId") String customerId);

}
