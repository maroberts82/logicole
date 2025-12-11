package logicole.servers.asset;

import logicole.apis.asset.IAssetClassificationMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.Accountability;
import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.ClassificationRequestDashboardInfo;
import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.FederalSupplyClassRef;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerContact;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.ManufacturerRequest;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.ModalityDTO;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureClassNameRef;
import logicole.common.datamodels.asset.classification.NomenclatureForDropdown;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.NomenclatureRequest;
import logicole.common.datamodels.asset.classification.RiskLevel;
import logicole.common.datamodels.asset.classification.Specialty;
import logicole.common.datamodels.asset.classification.Vendor;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetClassificationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetClassificationMicroservice extends Microservice implements IAssetClassificationMicroserviceApi {

    @Inject
    private AssetClassificationManager assetClassificationManager;

    public AssetClassificationMicroservice() {
        super("Asset Classification");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = assetClassificationManager;
    }

    @Override
    public FacilitySystem getFacilitySystemById(String id) {
        return assetClassificationManager.getFacilitySystemById(id);
    }

    @Override
    public List<FacilitySystem> getAllActiveFacilitySystems() {
        return assetClassificationManager.getAllActiveFacilitySystems();
    }

    @Override
    public FacilitySubsystem getFacilitySubsystemById(String id) {
        return assetClassificationManager.getFacilitySubsystemById(id);
    }

    @Override
    public List<FacilitySubsystem> getFacilitySubsystemForFacilitySystem(String facilitySystemCode) {
        return assetClassificationManager.getFacilitySubsystemsForFacilitySystem(facilitySystemCode);
    }

    @Override
    public AssemblyCategory getAssemblyCategoryById(String id) {
        return assetClassificationManager.getAssemblyCategoryById(id);
    }

    @Override
    public List<AssemblyCategory> getAssemblyCategoriesForFacilitySubsystem(String facilitySubsystemCode) {
        return assetClassificationManager.getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode);
    }

    @Override
    public List<Nomenclature> getRealPropertyEquipmentNomenclatures() {
        return assetClassificationManager.getRealPropertyEquipmentNomenclatures();
    }

    @Override
    public void loadNomenclature(Nomenclature nomenclature) {
        assetClassificationManager.loadNomenclature(nomenclature);
    }

    @Override
    public void deleteNomenclature(String nomenclatureId) {
        assetClassificationManager.deleteNomenclature(nomenclatureId);
    }

    public ESearchEngine getConsultantSearchEngine() {
        return assetClassificationManager.getSearchEngine("consultantSearchEngine");
    }

    @Override
    public SearchResult<Consultant> getConsultantSearchResults(SearchInput searchInput, List<String> elementsList) {
        return assetClassificationManager.aggregateSearchConsultant(searchInput, elementsList);
    }

    @Override
    public List<NomenclatureForDropdown> getNomenclaturesForDropdown() {
        return assetClassificationManager.getNomenclaturesForDropdown();
    }

    @Override
    public List<Nomenclature> getRealPropertyEquipmentNomenclaturesByNodes(List<String> nodeIds) {
        return assetClassificationManager.getRealPropertyEquipmentNomenclaturesByNodes(nodeIds);
    }

    @Override
    public List<Nomenclature> getMedicalEquipmentNomenclatures() {
        return assetClassificationManager.getMedicalEquipmentNomenclatures();
    }

    @Override
    public SearchResult<Nomenclature> getMedicalEquipmentNomenclatures(SearchInput searchInput, String currentNodeAncestry) {
        return assetClassificationManager.getMedicalEquipmentNomenclatures(searchInput, currentNodeAncestry);
    }

    @Override
    public List<Nomenclature> getMedicalEquipmentNomenclaturesByNodes(List<String> nodeIds) {
        return assetClassificationManager.getMedicalEquipmentNomenclaturesByNodes(nodeIds);
    }

    @Override
    public void processModalityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetClassificationManager.processModalityRefUpdate(dataReferenceUpdate);
    }

    @Override
    public int updateUserProfileRef(UserProfileRef userProfileRef) {
        return assetClassificationManager.updateUserProfileRef(userProfileRef);
    }

    @Override
    public int deleteNomenclatureModalityRef(ModalityRef modalityRef) {
        return assetClassificationManager.deleteNomenclatureModalityRef(modalityRef);
    }

    public ESearchEngine getModalitySearchEngine() {
        return assetClassificationManager.getSearchEngine("modalitySearchEngine");
    }

    @Override
    public SearchResult<Modality> getModalitySearchResults(SearchInput searchInput, List<String> elementsList) {
        return assetClassificationManager.aggregateSearchModality(searchInput, elementsList);
    }

    @Override
    public ModalityRef getModalityRefByNomenclatureId(String nomenclatureId) {
        return assetClassificationManager.getModalityRefByNomenclatureId(nomenclatureId);
    }

    @Override
    public List<Modality> getModalitiesByAgency(String agencyId) {
        return assetClassificationManager.getModalitiesByAgency(agencyId);
    }

    @Override
    public List<Nomenclature> getNomenclaturesForAssemblyCategory(String assemblyCategoryId) {
        return assetClassificationManager.getNomenclaturesForAssemblyCategory(assemblyCategoryId);
    }

    @Override
    public List<Nomenclature> getNomenclaturesForAssemblyCategoryByNodes(String assemblyCategoryId, List<String> nodeIds) {
        return assetClassificationManager.getNomenclaturesForAssemblyCategoryByNodes(assemblyCategoryId, nodeIds);
    }

    @Override
    public List<Nomenclature> getNomenclaturesByCode(String code, List<String> nodeIds) {
        return assetClassificationManager.getNomenclaturesByCode(code, nodeIds);
    }

    @Override
    public Nomenclature getNomenclatureById(String id) {
        return assetClassificationManager.getNomenclatureById(id);
    }

    @Override
    public Nomenclature updateNomenclature(Nomenclature nomenclature) {
        return assetClassificationManager.updateNomenclature(nomenclature);
    }

    @Override
    public SearchResult<Nomenclature> getNomenclatureSearchResults(SearchInput searchInput, List<String> elementsList) {
        return assetClassificationManager.aggregateSearchNomenclature(searchInput, elementsList);
    }

    @Override
    public ESearchEngine getNomenclatureSearchEngine() {
        return assetClassificationManager.getSearchEngine("nomenclatureSearchEngine");
    }

    @Override
    public NomenclatureRequest getNomenclatureRequestById(String id) {
        return assetClassificationManager.getNomenclatureRequestById(id);
    }

    @Override
    public ManufacturerRequest removeManufacturerRequestNote(String id, Note note) {
        return assetClassificationManager.removeManufacturerRequestNote(id, note);
    }

    @Override
    public NomenclatureRequest removeNomenclatureRequestNote(String id, Note note) {
        return assetClassificationManager.removeNomenclatureRequestNote(id, note);
    }

    @Override
    public ManufacturerRequest saveManufacturerRequestNote(String id, Note note) {
        return assetClassificationManager.saveManufacturerRequestNote(id, note);
    }

    @Override
    public NomenclatureRequest saveNomenclatureRequestNote(String id, Note note) {
        return assetClassificationManager.saveNomenclatureRequestNote(id, note);
    }

    @Override
    public NomenclatureRequest getNomenclatureRequestByCode(String code) {
        return assetClassificationManager.getNomenclatureRequestByCode(code);
    }

    @Override
    public NomenclatureRequest getNomenclatureRequestByText(String text) {
        return assetClassificationManager.getNomenclatureRequestByText(text);
    }

    @Override
    public ManufacturerRequest rejectManufacturerRequest(String id, String reason) {
        return assetClassificationManager.rejectManufacturerRequest(id, reason);
    }

    @Override
    public NomenclatureRequest rejectNomenclatureRequest(String id, String reason) {
        return assetClassificationManager.rejectNomenclatureRequest(id, reason);
    }

    @Override
    public NomenclatureRequest updateNomenclatureRequest(NomenclatureRequest nomenclatureRequest) {
        return assetClassificationManager.updateNomenclatureRequest(nomenclatureRequest);
    }

    @Override
    public List<ManufacturerRef> getManufacturerRefsExcludingCurrentRecord(String id) {
        return assetClassificationManager.getManufacturerRefsExcludingCurrentRecord(id);
    }

    @Override
    public List<ManufacturerRef> getAllManufacturerRefs(String organizationId) {
        return assetClassificationManager.getAllManufacturerRefs(organizationId);
    }

    @Override
    public Manufacturer getManufacturerById(String id) {
        return assetClassificationManager.getManufacturerById(id);
    }

    @Override
    public Manufacturer getManufacturerByManufacturerCode(String manufacturerCode) {
        return assetClassificationManager.getManufacturerByManufacturerCode(manufacturerCode);
    }

    @Override
    public Manufacturer getManufacturerByCageCode(String cageCode) {
        return assetClassificationManager.getManufacturerByCageCode(cageCode);
    }

    @Override
    public Manufacturer getManufacturerByDunsCode(String dunsCode) {
        return assetClassificationManager.getManufacturerByDunsCode(dunsCode);
    }

    @Override
    public SearchResult<Manufacturer> getManufacturerSearchResults(SearchInput searchInput) {
        return assetClassificationManager.aggregateSearchManufacturer(searchInput);
    }

    @Override
    public ESearchEngine getManufacturerSearchEngine() {
        return assetClassificationManager.getSearchEngine("manufacturerSearchEngine");
    }

    @Override
    public Manufacturer updateManufacturer(Manufacturer manufacturer) {
        return assetClassificationManager.updateManufacturer(manufacturer);
    }

    @Override
    public Manufacturer saveManufacturer(Manufacturer manufacturer) {
        return assetClassificationManager.saveManufacturer(manufacturer);
    }

    @Override
    public Manufacturer getManufacturerByNames(String name, String id) {
        return assetClassificationManager.getManufacturerByNames(name, id);
    }

    @Override
    public Manufacturer getManufacturerByNameCodeAndOrg(String name, String code, String organizationId) {
        return assetClassificationManager.getManufacturerByNameCodeAndOrg(name, code, organizationId);
    }

    @Override
    public Manufacturer getManufacturerByCageCodeAndOrg(String cageCode, String organizationId) {
        return assetClassificationManager.getManufacturerByCageCodeAndOrg(cageCode, organizationId);
    }

    @Override
    public Manufacturer getManufacturerByDunsCodeAndOrg(String dunsCode, String organizationId) {
        return assetClassificationManager.getManufacturerByDunsCodeAndOrg(dunsCode, organizationId);
    }

    @Override
    public ManufacturerRequest getManufacturerRequestByManufacturerCodeAndOrg(String manufacturerCode, String organizationId) {
        return assetClassificationManager.getManufacturerRequestByManufacturerCodeAndOrg(manufacturerCode, organizationId);
    }

    @Override
    public ManufacturerRequest getManufacturerRequestByCageCodeAndOrg(String cageCode, String organizationId) {
        return assetClassificationManager.getManufacturerRequestByCageCodeAndOrg(cageCode, organizationId);
    }

    @Override
    public ManufacturerRequest getManufacturerRequestByDunsCodeAndOrg(String dunsCode, String organizationId) {
        return assetClassificationManager.getManufacturerRequestByDunsCodeAndOrg(dunsCode, organizationId);
    }

    public ManufacturerRequest getManufacturerRequestById(String id) {
        return assetClassificationManager.getManufacturerRequestById(id);
    }

    @Override
    public List<ManufacturerRequest> getAllHistoricalManufacturerRequests(String activeFilter) {
        return assetClassificationManager.getAllHistoricalManufacturerRequests(activeFilter);
    }

    @Override
    public List<NomenclatureRequest> getAllHistoricalNomenclatureRequests(String activeFilter) {
        return assetClassificationManager.getAllHistoricalNomenclatureRequests(activeFilter);
    }

    @Override
    public List<ManufacturerRequest> getAllOutstandingManufacturerRequests(String activeFilter, String type) {
        return assetClassificationManager.getAllOutstandingManufacturerRequests(activeFilter, type);
    }

    @Override
    public List<NomenclatureRequest> getAllOutstandingNomenclatureRequests(String activeFilter, String type) {
        return assetClassificationManager.getAllOutstandingNomenclatureRequests(activeFilter, type);
    }

    @Override
    public ManufacturerRequest updateManufacturerRequest(ManufacturerRequest manufacturerRequest) {
        return assetClassificationManager.updateManufacturerRequest(manufacturerRequest);
    }

    @Override
    public void updateAssemblyCategoryRefsInNomenclatures(AssemblyCategoryRef assemblyCategoryRef) {
        assetClassificationManager.updateAssemblyCategoryRefsInNomenclatures(assemblyCategoryRef);
    }

    @Override
    public void updateFacilitySubsystemRefInNomenclatures(FacilitySubsystemRef facilitySubsystemRef) {
        assetClassificationManager.updateFacilitySubsystemRefsInNomenclatures(facilitySubsystemRef);
    }

    @Override
    public void updateFacilitySystemRefInNomenclature(FacilitySystemRef facilitySystemRef) {
        assetClassificationManager.updateFacilitySystemRefInNomenclatures(facilitySystemRef);
    }

    @Override
    public void updateManufacturerRefs(ManufacturerRef manufacturerRef) {
        assetClassificationManager.updateManufacturerRefs(manufacturerRef);
    }

    @Override
    public List<Specialty> getAllSpecialtyRecords() {
        return assetClassificationManager.getAllSpecialtyRecords();
    }

    @Override
    public List<RiskLevel> getAllRiskLevelRecords() {
        return assetClassificationManager.getAllRiskLevelRecords();
    }

    @Override
    public List<Accountability> getAllAccountabilityRecords() {
        return assetClassificationManager.getAllAccountabilityRecords();
    }

    @Override
    public List<Vendor> getVendorList(String siteIdentifier) {
        return assetClassificationManager.getVendorList(siteIdentifier);
    }


    @Override
    public FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem) {
        return assetClassificationManager.updateFacilitySystem(facilitySystem);
    }

    @Override
    public FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        return assetClassificationManager.updateFacilitySubsystem(facilitySubsystem);
    }

    @Override
    public ClassificationRequestDashboardInfo getClassificationRequestDashboardStats() {
        return assetClassificationManager.getClassificationRequestDashboardStats();
    }

    @Override
    public ManufacturerRequest cancelManufacturerRequest(String id, String reason) {
        return assetClassificationManager.cancelManufacturerRequest(id, reason);
    }

    @Override
    public NomenclatureRequest cancelNomenclatureRequest(String id, String reason) {
        return assetClassificationManager.cancelNomenclatureRequest(id, reason);
    }

    @Override
    public NomenclatureRequest reworkNomenclatureRequest(String id, String reason) {
        return assetClassificationManager.reworkNomenclatureRequest(id, reason);
    }

    @Override
    public ManufacturerRequest reworkManufacturerRequest(String id, String reason) {
        return assetClassificationManager.reworkManufacturerRequest(id, reason);
    }

    @Override
    public ManufacturerRequest submitManufacturerRequestForReview(ManufacturerRequest manufacturerRequest) {
        return assetClassificationManager.submitManufacturerRequestForReview(manufacturerRequest);
    }

    @Override
    public NomenclatureRequest submitNomenclatureRequestForReview(NomenclatureRequest nomenclatureRequest) {
        return assetClassificationManager.submitNomenclatureRequestForReview(nomenclatureRequest);
    }

    @Override
    public ManufacturerRequest saveManufacturerRequestComment(String id, String serviceOrgId, String comment) {
        return assetClassificationManager.saveManufacturerRequestComment(id, serviceOrgId, comment);
    }

    @Override
    public ManufacturerRequest deleteManufacturerRequestComment(String id, String serviceOrgId, String commentId) {
        return assetClassificationManager.deleteManufacturerRequestComment(id, serviceOrgId, commentId);
    }

    @Override
    public NomenclatureRequest saveNomenclatureRequestComment(String id, String serviceOrgId, String comment) {
        return assetClassificationManager.saveNomenclatureRequestComment(id, serviceOrgId, comment);
    }

    @Override
    public NomenclatureRequest deleteNomenclatureRequestComment(String id, String serviceOrgId, String commentId) {
        return assetClassificationManager.deleteNomenclatureRequestComment(id, serviceOrgId, commentId);
    }

    @Override
    public Nomenclature getNomenclatureByCodeAndType(String code, String type) {
        return assetClassificationManager.getNomenclatureByCodeAndType(code, type);
    }

    @Override
    public List<Nomenclature> getNomenclaturesByOrgIds(List<String> organizationIds) {
        return assetClassificationManager.getNomenclaturesByOrgIds(organizationIds);
    }

    @Override
    public List<Nomenclature> getAllNomenclatures() {
        return assetClassificationManager.getAllNomenclatures();
    }

    @Override
    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, String organizationId) {
        return assetClassificationManager.getNomenclatureByCodeTypeAndOrg(code, type, organizationId);
    }

    @Override
    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, OrganizationRef org) {
        return assetClassificationManager.getNomenclatureByCodeTypeAndOrg(code, type, org);
    }

    @Override
    public NomenclatureRef getNomenclatureRefByTextAndOrg(String text, String organizationId) {
        return assetClassificationManager.getNomenclatureRefByTextAndOrg(text, organizationId);
    }

    @Override
    public Nomenclature saveNomenclature(Nomenclature nomenclature) {
        return assetClassificationManager.saveNomenclature(nomenclature);
    }

    @Override
    public List<FederalSupplyClassRef> getFederalSupplyClass() {
        return assetClassificationManager.getFederalSupplyClass();
    }

    @Override
    public List<NomenclatureClassNameRef> getNomenclatureClassNames(List<String> nodeIds) {
        return assetClassificationManager.getNomenclatureClassNames(nodeIds);
    }

    @Override
    public Nomenclature setNomenclatureIsActive(String id, boolean isActive) {
        return assetClassificationManager.setNomenclatureIsActive(id, isActive);
    }

    @Override
    public Manufacturer setManufacturerIsActive(String id, boolean isActive) {
        return assetClassificationManager.setManufacturerIsActive(id, isActive);
    }

    @Override
    public ManufacturerContact saveManufacturerContact(ManufacturerContact contact) {
        return assetClassificationManager.saveManufacturerContact(contact);
    }

    @Override
    public List<ManufacturerContact> getManufacturerContacts(String manufacturerId, String siteId) {
        return assetClassificationManager.getManufacturerContacts(manufacturerId, siteId);
    }

    @Override
    public boolean removeManufacturerContact(String manufacturerContactId) {
        return assetClassificationManager.removeManufacturerContact(manufacturerContactId);
    }

    @Override
    public ManufacturerContact saveManufacturerContactNote(String id, Note note) {
        return assetClassificationManager.saveManufacturerContactNote(id, note);
    }

    @Override
    public ManufacturerContact removeManufacturerContactNote(String id, Note note) {
        return assetClassificationManager.removeManufacturerContactNote(id, note);
    }

    @Override
    public Modality getModalityById(String id) {
        return assetClassificationManager.getModalityById(id);
    }

    @Override
    public Modality getModalityByNameAndOrg(String name, String orgId) {
        return assetClassificationManager.getModalityByNameAndOrg(name, orgId);
    }

    @Override
    public Modality createModality(ModalityDTO modalityDTO) {
        return assetClassificationManager.createModality(modalityDTO);
    }

    @Override
    public Modality saveModality(ModalityDTO modalityDTO) {
        return assetClassificationManager.saveModality(modalityDTO);
    }

    @Override
    public List<Nomenclature> getNomenclaturesWithoutModality(List<String> nodeIds) {
        return assetClassificationManager.getNomenclaturesWithoutModality(nodeIds);
    }

    @Override
    public List<Nomenclature> getNomenclaturesByModality(String modalityId) {
        return assetClassificationManager.getNomenclaturesByModality(modalityId);
    }

    @Override
    public Modality setModalityIsActive(String id, boolean isActive) {
        return assetClassificationManager.setModalityIsActive(id, isActive);
    }

    @Override
    public List<Consultant> getActiveConsultantsByModality(String modalityId) {
        return assetClassificationManager.getActiveConsultantsByModality(modalityId);
    }

    @Override
    public List<Consultant> getAllConsultantsByModality(String modalityId) {
        return assetClassificationManager.getAllConsultantsByModality(modalityId);
    }

    @Override
    public Consultant getConsultantById(String id) {
        return assetClassificationManager.getConsultantById(id);
    }

    @Override
    public List<Consultant> getAllActiveConsultantsByOrg(String orgId) {
        return assetClassificationManager.getAllActiveConsultantsByOrg(orgId);
    }

    @Override
    public List<Consultant> getAllConsultantsByOrg(String orgId) {
        return assetClassificationManager.getAllConsultantsByOrg(orgId);
    }

    @Override
    public Consultant createConsultant(Consultant consultant) {
        return assetClassificationManager.createConsultant(consultant);
    }

    @Override
    public Consultant saveConsultant(Consultant consultant) {
        return assetClassificationManager.saveConsultant(consultant);
    }

    @Override
    public Consultant getConsultantByProfileIdAndOrg(String userProfileId, String orgId) {
        return assetClassificationManager.getConsultantByProfileIdAndOrg(userProfileId, orgId);
    }

    @Override
    public Boolean getHasConsultantsByModalityAndOrg(String modalityId, String orgId) {
        return assetClassificationManager.getHasConsultantsByModalityAndOrg(modalityId, orgId);
    }

    @Override
    public Consultant setConsultantIsActive(String id, boolean isActive) {
        return assetClassificationManager.setConsultantIsActive(id, isActive);
    }

    @Override
    public int deleteConsultantModalityRef(ModalityRef modalityRef) {
        return assetClassificationManager.deleteConsultantModalityRef(modalityRef);
    }
}
