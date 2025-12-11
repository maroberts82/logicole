package logicole.servers.asset;

import logicole.apis.asset.IMedicalEquipmentMicroserviceApi;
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
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.EquipmentSoftwareManager;
import logicole.servers.asset.business.MedicalEquipmentManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MedicalEquipmentMicroservice extends Microservice implements IMedicalEquipmentMicroserviceApi {

    @Inject
    private MedicalEquipmentManager medicalEquipmentManager;
    @Inject
    private EquipmentSoftwareManager equipmentSoftwareManager;

    public MedicalEquipmentMicroservice() {
        super("Medical Equipment");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = medicalEquipmentManager;
    }

    @Override
    public MedicalEquipmentAssetLoan addDurableItemsToLoan(String loanId, List<DurableItemsOnLoan> durableItemsList) {
        return medicalEquipmentManager.addDurableItemsToLoan(loanId, durableItemsList);
    }

    @Override
    public MedicalEquipmentAssetLoan addEquipmentItemsToLoan(String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsList) {
        return medicalEquipmentManager.addEquipmentItemsToLoan(loanId, equipmentItemsList);
    }

    @Override
    public MedicalEquipmentAssetLoan addMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentManager.addMedicalEquipmentAssetLoanNote(loanId, note);
    }

    @Override
    public boolean doesCustomerHaveAccountableEquipment(String customerId) {
        return medicalEquipmentManager.doesCustomerHaveAccountableEquipment(customerId);
    }

    @Override
    public List<DurableItemsOnLoan> getDurableItemsByLoanId(String loanId) {
        return medicalEquipmentManager.getDurableItemsByLoanId(loanId);
    }

    @Override
    public List<MedicalEquipmentItemsOnLoan> getEquipmentItemsByLoanId(String loanId) {
        return medicalEquipmentManager.getEquipmentItemsByLoanId(loanId);
    }

    @Override
    public List<Asset> getEquipmentItemsWithNoLoanId(String customerId) {
        return medicalEquipmentManager.getEquipmentItemsWithNoLoanId(customerId);
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return medicalEquipmentManager.getSearchEngine("meAssetSearchEngine");
    }

    @Override
    public List<Manufacturer> getManufacturersByOrgIds(List<String> organizationIds) {
        return medicalEquipmentManager.getManufacturersByOrgIds(organizationIds);
    }

    @Override
    public SearchResult<MedicalEquipmentAssetLoanSearchResults> getMedicalEquipmentLoanSearchResults(SearchInput searchInput) {
        return medicalEquipmentManager.getMedicalEquipmentLoanSearchResults(searchInput);
    }

    @Override
    public SearchResult<MedicalEquipmentSearchResults> getMedicalEquipmentSearchResults(SearchInput searchInput) {
        return medicalEquipmentManager.getMEAssetSearchResults(searchInput);
    }

    @Override
    public MedicalEquipmentAssetLoan removeMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentManager.removeMedicalEquipmentAssetLoanNote(loanId, note);
    }

    @Override
    public void renewDurableItemsOnLoan(DurableItemRenewalInformation durableItemRenewalInformation) {
        medicalEquipmentManager.renewDurableItemsOnLoan(durableItemRenewalInformation);
    }

    @Override
    public MedicalEquipmentAssetLoan returnDurableItemsFromLoan(String loanId, List<DurableItemsOnLoan> durableItemsOnLoanList) {
        return medicalEquipmentManager.returnDurableItemsFromLoan(loanId, durableItemsOnLoanList);
    }

    @Override
    public void renewEquipmentItemsOnLoan(EquipmentItemRenewalInformation equipmentItemRenewalInformation) {
        medicalEquipmentManager.renewEquipmentItemsOnLoan(equipmentItemRenewalInformation);
    }

    @Override
    public MedicalEquipmentAssetLoan returnEquipmentItemsFromLoan(String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsToReturnList) {
        return medicalEquipmentManager.returnEquipmentItemsFromLoan(loanId, equipmentItemsToReturnList);
    }

    @Override
    public Asset saveLocationInformation(String id, LocationInformation locationInformation) {
        return medicalEquipmentManager.saveLocationInformation(id, locationInformation);
    }

    @Override
    public Asset saveMedicalEquipment(Asset asset) {
        return medicalEquipmentManager.saveMedicalEquipment(asset);
    }

    @Override
    public MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoan(MedicalEquipmentAssetLoan loan) { return medicalEquipmentManager.saveMedicalEquipmentAssetLoan(loan); }

    @Override
    public MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentManager.saveMedicalEquipmentAssetLoanNote(loanId, note);
    }

    @Override
    public MedicalEquipmentAssetLoan saveMedicalEquipmentLoanFromInformation(MedicalEquipmentAssetLoan loan) {
        return medicalEquipmentManager.saveMedicalEquipmentLoanFromInformation(loan);
    }

    @Override
    public MedicalEquipmentAssetLoan saveMedicalEquipmentLoanToInformation(MedicalEquipmentAssetLoan loan) {
        return medicalEquipmentManager.saveMedicalEquipmentLoanToInformation(loan);
    }

    @Override
    public List<Asset> saveTransfer(METransferRequest meTransferRequest) {
        return medicalEquipmentManager.saveTransfer(meTransferRequest);
    }

    @Override
    public List<Asset> saveLoss(MELossRequest meLossRequest) {
        return medicalEquipmentManager.saveLoss(meLossRequest);
    }

    @Override
    public List<Asset> gainMedicalEquipment(MedicalEquipmentGainDTO medicalEquipmentGainDTO) {
        return medicalEquipmentManager.gainMedicalEquipment(medicalEquipmentGainDTO);
    }

    @Override
    public String generateEcn(String siteOrgId) {
        return medicalEquipmentManager.generateEcn(siteOrgId);
    }

    @Override
    public String generateMedicalEquipmentLoanIdentifier(String siteOrgId) {
        return medicalEquipmentManager.generateMedicalEquipmentLoanIdentifier(siteOrgId);
    }

    @Override
    public List<AccountingStatus> getAccountingStatus() {
        return medicalEquipmentManager.getAccountingStatus();
    }

    @Override
    public Custodian getCustodianByCustomerId(String customerId) { return medicalEquipmentManager.getCustodianByCustomerId(customerId);
    }

    @Override
    public MedicalEquipmentAssetLoan getMedicalEquipmentAssetLoanRecordById(String id) {
        return medicalEquipmentManager.getMedicalEquipmentAssetLoanRecordById(id);
    }

    @Override
    public Asset getMedicalEquipmentByECN(String ecn, String siteOrgId) {
        return medicalEquipmentManager.getMedicalEquipmentByECN(ecn, siteOrgId);
    }

    @Override
    public Asset getMedicalEquipmentBySerial(String serialNumber, String siteOrgId, String nameplateModel, String manufactureId) {
        return medicalEquipmentManager.getMedicalEquipmentBySerial(serialNumber, siteOrgId, nameplateModel, manufactureId);
    }

    @Override
    public List<MEConditionEntry> getMEConditions() {
        return medicalEquipmentManager.getMEConditions();
    }

    @Override
    public List<String> getLossFormNumbers() {
        return medicalEquipmentManager.getLossFormNumbers();
    }

    @Override
    public List<MEEquipmentType> getMEEquipmentTypes() {
        return medicalEquipmentManager.getMEEquipmentTypes();
    }

    @Override
    public List<Ownership> getOwnership() {
        return medicalEquipmentManager.getOwnership();
    }

    @Override
    public List<AssetRef> getSystemECNList(String siteOrgId) {
        return medicalEquipmentManager.getSystemECNList(siteOrgId);
    }

    @Override
    public Asset saveGeneralInformation(Asset asset) { return medicalEquipmentManager.saveGeneralInformation(asset);
    }

    @Override
    public Asset saveMEAssetWarranty(String id, AcquisitionInformation acquisitionInformation) {
        return medicalEquipmentManager.saveMEAssetWarranty(id, acquisitionInformation);
    }

    @Override
    public Asset saveOwnerCustodianInformation(String id, Asset asset) { return medicalEquipmentManager.saveOwnerCustodianInformation(asset);
    }

    public Asset setMEAssetActive(String assetId) {
        return medicalEquipmentManager.setMEAssetActive(assetId);
    }

    @Override
    public Asset setMEAssetInactive(String assetId) {
        return medicalEquipmentManager.setMEAssetInactive(assetId);
    }

    @Override
    public List<TransactionReasonRef> getTransactionReasonsByCode(String code) {
        return medicalEquipmentManager.getTransactionReasonsByCode(code);
    }

    @Override
    public TransactionReasonRef getTransactionReasonByReasonCode(String reasonCode) {
        return medicalEquipmentManager.getTransactionReasonByReasonCode(reasonCode);
    }

    @Override
    public TransactionReason getTransactionReasonsById(String id) {
        return medicalEquipmentManager.getTransactionReasonById(id);
    }

    @Override
    public SearchResult<MedicalEquipmentSoftware> getEquipmentSoftwareSearchResults(SearchInput searchInput) {
        return equipmentSoftwareManager.getEquipmentSoftwareSearchResults(searchInput);
    }

    @Override
    public MedicalEquipmentSoftware getEquipmentSoftwareById(String id) {
        return equipmentSoftwareManager.getEquipmentSoftwareById(id);
    }

    @Override
    public List<SoftwareCompanyRef> getSoftwareCompanies() {
        return equipmentSoftwareManager.getSoftwareCompanies();
    }

    @Override
    public List<OperatingSystemRef> getOperatingSystems() {
        return equipmentSoftwareManager.getOperatingSystems();
    }

    @Override
    public MedicalEquipmentSoftware saveEquipmentSoftware(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        return equipmentSoftwareManager.saveEquipmentSoftware(medicalEquipmentSoftware);
    }

    @Override
    public MedicalEquipmentSoftware saveEquipmentSoftwareLicense(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        return equipmentSoftwareManager.saveEquipmentSoftwareLicense(medicalEquipmentSoftware);
    }

    @Override
    public List<SoftwareNomenclatureRef> getSoftwareNomenclatures() {
        return equipmentSoftwareManager.getSoftwareNomenclatures();
    }

    @Override
    public MedicalEquipmentSoftware addEquipmentSoftwareNote(String id, Note note) {
        return equipmentSoftwareManager.addEquipmentSoftwareNote(id, note);
    }

    @Override
    public MedicalEquipmentSoftware saveEquipmentSoftwareNote(String id, Note note) {
        return equipmentSoftwareManager.saveEquipmentSoftwareNote(id, note);
    }

    @Override
    public MedicalEquipmentSoftware removeEquipmentSoftwareNote(String id, Note note) {
        return equipmentSoftwareManager.removeEquipmentSoftwareNote(id, note);
    }

    @Override
    public List<MedicalEquipmentSoftware> getMedicalEquipmentSoftwareByAssetId(String assetId) {
        return equipmentSoftwareManager.getMedicalEquipmentSoftwareByAssetId(assetId);
    }

    @Override
    public List<Asset> getAvailableEquipment(String customerId) {
        return medicalEquipmentManager.getAvailableEquipment(customerId);
    }
}
