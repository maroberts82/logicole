package logicole.servers.asset;

import logicole.apis.asset.IAssetMaintenanceProcedureMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.*;
import logicole.common.datamodels.asset.maintenance.procedure.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetMaintenanceProcedureManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetMaintenanceProcedureMicroservice extends Microservice implements IAssetMaintenanceProcedureMicroserviceApi {

    @Inject
    private AssetMaintenanceProcedureManager assetMaintenanceProcedureManager;

    public AssetMaintenanceProcedureMicroservice() {
        super("Asset Maintenance Procedure");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = assetMaintenanceProcedureManager;
    }

    @Override
    public Integer getMaxUploadSize() {
        return assetMaintenanceProcedureManager.getMaxUploadSize();
    }

    @Override
    public void loadRpssMaintenanceProcedure(MaintenanceProcedure mp) {
        assetMaintenanceProcedureManager.loadRpssMaintenanceProcedure(mp);
    }

    @Override
    public MaintenanceProcedure getProcedureByLogicalKey(String procedureIdentifier,
                                                         String authoritativeSourceId,
                                                         String owningOrganizationId) {
        return assetMaintenanceProcedureManager.getProcedureByLogicalKey(
                procedureIdentifier, authoritativeSourceId, owningOrganizationId);
    }

    @Override
    public long getProcedureCountByNomenclature(String nomenclatureId) {
        return assetMaintenanceProcedureManager.getProcedureCountByNomenclature(nomenclatureId);
    }

    @Override
    public long getCountByRegulatoryComplianceActionAndScope(String regulatoryComplianceActionId, List<String> orgIds) {
        return assetMaintenanceProcedureManager.getCountByRegulatoryComplianceActionAndScope(regulatoryComplianceActionId, orgIds);
    }

    @Override
    public long getCountByRegulatoryComplianceCodeAndScope(String regulatoryComplianceCodeId, List<String> orgIds) {
        return assetMaintenanceProcedureManager.getCountByRegulatoryComplianceCodeAndScope(regulatoryComplianceCodeId, orgIds);
    }

    @Override
    public List<MaintenanceProcedure> findByOrgAndProcTypeAndDmlssSerial(String owningOrgId,
                                                                         String procedureType,
                                                                         Integer dmlssProcSerial) {
        return assetMaintenanceProcedureManager.findByOrgAndProcTypeAndDmlssSerial(owningOrgId, procedureType, dmlssProcSerial);
    }

    @Override
    public List<MaintenanceProcedure> getMaintenanceProcedureDetailsList(DetailSearchCriteria searchCriteria) {
        return assetMaintenanceProcedureManager.getMaintenanceProcedureDetailsList(searchCriteria);
    }

    @Override
    public List<String> migrateAuthoritativeProcedure(AuthoritativeProcedure procedure) {
        return assetMaintenanceProcedureManager.migrateAuthoritativeProcedure(procedure);
    }

    @Override
    public ESearchEngine getMaintenanceProcedureSearchEngine() {
        return assetMaintenanceProcedureManager.getMaintenanceProcedureSearchEngine();
    }


    @Override
    public SearchResult<MaintenanceProcedureSummary> findMaintenanceProcedures(SearchInput searchInput) {
        return assetMaintenanceProcedureManager.findMaintenanceProcedures(searchInput);
    }

    @Override
    public MaintenanceProcedure cloneProcedure(String id) {
        return assetMaintenanceProcedureManager.cloneProcedure(id);
    }

    @Override
    public MaintenanceProcedure setProcedureIsActive(String id, boolean isActive) {
        return assetMaintenanceProcedureManager.setProcedureIsActive(id, isActive);
    }

    @Override
    public void setProcedureIsDeleted(String id) {
        assetMaintenanceProcedureManager.setProcedureIsDeleted(id);
    }

    @Override
    public MaintenanceProcedure findById(String id) {
        return assetMaintenanceProcedureManager.findById(id);
    }

    @Override
    public List<MaintenanceProcedure> findByIds(List<String> ids) {
        return assetMaintenanceProcedureManager.findByIds(ids);
    }

    @Override
    public MaintenanceProcedure save(MaintenanceProcedure procedure) {
        return assetMaintenanceProcedureManager.save(procedure);
    }

    @Override
    public List<ItemRecipient> getItemRecipients() {
        return assetMaintenanceProcedureManager.getItemRecipients();
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForAssemblyCategory(String id) {
        return assetMaintenanceProcedureManager.getProceduresForAssemblyCategory(id);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForFrequency(String id) {
        return assetMaintenanceProcedureManager.getProceduresForFrequency(id);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForOrganization(String id) {
        return assetMaintenanceProcedureManager.getProceduresForOrganization(id);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForFacilitySystem(String id) {
        return assetMaintenanceProcedureManager.getProceduresForFacilitySystem(id);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForFacilitySubsystem(String id) {
        return assetMaintenanceProcedureManager.getProceduresForFacilitySubsystem(id);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForNomenclature(String id) {
        return assetMaintenanceProcedureManager.getProceduresForNomenclature(id);
    }

    @Override
    public List<MaintenanceProcedureRef> getProcedureRefsWithSameNomenclature(String nomenclatureId) {
        return assetMaintenanceProcedureManager.getProcedureRefsWithSameNomenclature(nomenclatureId);
    }

    @Override
    public NomenclatureRef getNomenclatureRef(@NotNull @QueryParam("id") String id) {
        return assetMaintenanceProcedureManager.getNomenclatureRef(id);
    }

    @Override
    public List<Nomenclature> getNomenclatures(String searchInput) {
        return assetMaintenanceProcedureManager.getNomenclatures(searchInput);
    }

    @Override
    public RegulatoryComplianceAction addRegulatoryComplianceAction(RegulatoryComplianceAction action) {
        return assetMaintenanceProcedureManager.addRegulatoryComplianceAction(action);
    }

    @Override
    public RegulatoryComplianceAction updateRegulatoryComplianceAction(RegulatoryComplianceAction action) {
        return assetMaintenanceProcedureManager.updateRegulatoryComplianceAction(action);
    }

    @Override
    public void deleteRegulatoryComplianceAction(String actionId) {
        assetMaintenanceProcedureManager.deleteRegulatoryComplianceAction(actionId);
    }

    @Override
    public List<RegulatoryComplianceAction> getRegulatoryComplianceActions() {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceActions();
    }

    @Override
    public RegulatoryComplianceAction getRegulatoryComplianceActionById(String id) {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceActionById(id);
    }

    @Override
    public RegulatoryComplianceAction getRegulatoryComplianceActionByName(String name) {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceActionByName(name);
    }

    @Override
    public RegulatoryComplianceCode addRegulatoryComplianceCode(RegulatoryComplianceCode code) {
        return assetMaintenanceProcedureManager.addRegulatoryComplianceCode(code);
    }

    @Override
    public RegulatoryComplianceCode updateRegulatoryComplianceCode(RegulatoryComplianceCode code) {
        return assetMaintenanceProcedureManager.updateRegulatoryComplianceCode(code);
    }

    @Override
    public void deleteRegulatoryComplianceCode(String codeId) {
        assetMaintenanceProcedureManager.deleteRegulatoryComplianceCode(codeId);
    }

    @Override
    public List<RegulatoryComplianceCode> getRegulatoryComplianceCodes() {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceCodes();
    }

    @Override
    public RegulatoryComplianceCode getRegulatoryComplianceCodeById(String id) {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceCodeById(id);
    }

    @Override
    public RegulatoryComplianceCode getRegulatoryComplianceCodeByName(String name) {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceCodeByName(name);
    }

    @Override
    public List<RegulatoryComplianceSubject> getRegulatoryComplianceSubjects() {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceSubjects();
    }

    @Override
    public AssemblyCategory addAssemblyCategory(AssemblyCategory assemblyCategory) {
        return assetMaintenanceProcedureManager.addAssemblyCategory(assemblyCategory);
    }

    @Override
    public AssemblyCategory updateAssemblyCategory(AssemblyCategory assemblyCategory) {
        return assetMaintenanceProcedureManager.updateAssemblyCategory(assemblyCategory);
    }

    @Override
    public void deleteAssemblyCategory(String assemblyCategoryId) {
        assetMaintenanceProcedureManager.deleteAssemblyCategory(assemblyCategoryId);
    }

    @Override
    public List<AssemblyCategory> getAllAssemblyCategories() {
        return assetMaintenanceProcedureManager.getAllAssemblyCategories();
    }

    @Override
    public AssemblyCategory getAssemblyCategoryById(String id) {
        return assetMaintenanceProcedureManager.getAssemblyCategoryById(id);
    }

    @Override
    public void loadAssemblyCategory(AssemblyCategory assemblyCategory) {
        assetMaintenanceProcedureManager.loadAssemblyCategory(assemblyCategory);
    }

    @Override
    public void loadFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        assetMaintenanceProcedureManager.loadFacilitySubsystem(facilitySubsystem);
    }

    @Override
    public void loadFacilitySystem(FacilitySystem facilitySystem) {
        assetMaintenanceProcedureManager.loadFacilitySystem(facilitySystem);
    }


    @Override
    public AssemblyCategory getAssemblyCategoryByCodeAndDescription(String code, String description) {
        return assetMaintenanceProcedureManager.getAssemblyCategoryByCodeAndDescription(code, description);
    }

    @Override
    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        return assetMaintenanceProcedureManager.saveAttachment(id, attachmentToSave);
    }

    @Override
    public List<Attachment> removeAttachment(String id, String fileId) {
        return assetMaintenanceProcedureManager.removeAttachment(id, fileId);
    }

    @Override
    public MaintenanceProcedure saveToolsAndMaterials(String id, List<ToolsAndMaterial> toolsAndMaterials) {
        return assetMaintenanceProcedureManager.saveToolsAndMaterials(id, toolsAndMaterials);
    }

    @Override
    public MaintenanceProcedure saveResources(String id, List<Resource> resources) {
        return assetMaintenanceProcedureManager.saveResources(id, resources);
    }

    @Override
    public MaintenanceProcedure saveReview(String id, Review review) {
        return assetMaintenanceProcedureManager.saveReview(id, review);
    }

    @Override
    public MaintenanceProcedure saveProcedureHeader(MaintenanceProcedure procedure) {
        return assetMaintenanceProcedureManager.saveProcedureHeader(procedure);
    }

    @Override
    public List<SpecialtyRef> getAllSpecialties() {
        return assetMaintenanceProcedureManager.getAllSpecialties();
    }

    @Override
    public MaintenanceProcedureSummary getMaintenanceProcedureSummaryById(String id) {
        return assetMaintenanceProcedureManager.getMaintenanceProcedureSummaryById(id);
    }

    @Override
    public MaintenanceProcedure saveTasks(String id, List<String> tasks) {
        return assetMaintenanceProcedureManager.saveTasks(id, tasks);
    }

    @Override
    public MaintenanceProcedure saveSafety(String id, String editSafety) {
        return assetMaintenanceProcedureManager.saveSafety(id, editSafety);
    }

    @Override
    public Skill addSkill(Skill skill) {
        return assetMaintenanceProcedureManager.addSkill(skill);
    }

    @Override
    public Skill updateSkill(Skill skill) {
        return assetMaintenanceProcedureManager.updateSkill(skill);
    }

    @Override
    public void deleteSkill(String skillId) {
        assetMaintenanceProcedureManager.deleteSkill(skillId);
    }

    @Override
    public void loadSkill(Skill skill) {
        assetMaintenanceProcedureManager.loadSkill(skill);
    }

    @Override
    public List<Skill> getAllSkills() {
        return assetMaintenanceProcedureManager.getAllSkills();
    }

    @Override
    public Skill getSkillById(String id) {
        return assetMaintenanceProcedureManager.getSkillById(id);
    }

    @Override
    public Skill getSkillByCodeAndName(String code, String name) {
        return assetMaintenanceProcedureManager.getSkillByCodeAndName(code, name);
    }

    @Override
    public SkillRef getSkillRefByCodeOrNameIgnoreCase(String value) {
        return assetMaintenanceProcedureManager.getSkillRefByCodeOrNameIgnoreCase(value);
    }

    @Override
    public SkillRef getSkillRefByCode(String code) {
        return assetMaintenanceProcedureManager.getSkillRefByCode(code);
    }

    @Override
    public FacilitySystemRef getFacilitySystemRefByCode(String code) {
        return assetMaintenanceProcedureManager.getFacilitySystemRefByCode(code);
    }

    @Override
    public FacilitySubsystemRef getFacilitySubsystemRefByCode(String code) {
        return assetMaintenanceProcedureManager.getFacilitySubsystemRefByCode(code);
    }

    @Override
    public AssemblyCategoryRef getAssemblyCategoryRefByCode(String code) {
        return assetMaintenanceProcedureManager.getAssemblyCategoryRefByCode(code);
    }

    @Override
    public NomenclatureRef getNomenclatureRefByCodeAndText(String code, String text) {
        return assetMaintenanceProcedureManager.getNomenclatureRefByCodeAndText(code, text);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresForSkill(String id) {
        return assetMaintenanceProcedureManager.getProceduresForSkill(id);
    }

    @Override
    public MaintenanceProcedure saveNote(String id, Note note) {
        return assetMaintenanceProcedureManager.saveNote(id, note);
    }

    @Override
    public MaintenanceProcedure removeNote(String id, Note note) {
        return assetMaintenanceProcedureManager.removeNote(id, note);
    }

    @Override
    public MaintenanceProcedure saveInspection(String id, String candidate, String notes) {
        return assetMaintenanceProcedureManager.saveInspection(id, candidate, notes);
    }

    @Override
    public List<MaintenanceProcedure> getProceduresByAuthoritativeSourceId(String id) {
        return assetMaintenanceProcedureManager.getProceduresByAuthoritativeSourceId(id);
    }

    @Override
    public MaintenanceProcedure saveNewProcedure(MaintenanceProcedure procedure) {
        return assetMaintenanceProcedureManager.saveNewProcedure(procedure);
    }

    @Override
    public boolean procedureIdentifierExists(String procedureIdentifier, String owningOrganizationId) {
        return assetMaintenanceProcedureManager.procedureIdentifierExists(procedureIdentifier, owningOrganizationId);
    }

    @Override
    public MaintenanceProcedure saveAssemblyCategoryRef(String id, AssemblyCategoryRef assemblyCategoryRef) {
        return assetMaintenanceProcedureManager.saveAssemblyCategoryRef(id, assemblyCategoryRef);
    }

    @Override
    public MaintenanceProcedure saveAuthoritativeSourceRef(String id, AuthoritativeSourceRef authoritativeSourceRef) {
        return assetMaintenanceProcedureManager.saveAuthoritativeSourceRef(id, authoritativeSourceRef);
    }

    @Override
    public MaintenanceProcedure saveFacilitySystemRef(String id, FacilitySystemRef facilitySystemRef) {
        return assetMaintenanceProcedureManager.saveFacilitySystemRef(id, facilitySystemRef);
    }

    @Override
    public MaintenanceProcedure saveFacilitySubsystemRef(String id, FacilitySubsystemRef facilitySubsystemRef) {
        return assetMaintenanceProcedureManager.saveFacilitySubsystemRef(id, facilitySubsystemRef);
    }

    @Override
    public FacilitySubsystem addFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        return assetMaintenanceProcedureManager.addFacilitySubsystem(facilitySubsystem);
    }

    @Override
    public FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem) {
        return assetMaintenanceProcedureManager.updateFacilitySubsystem(facilitySubsystem);
    }

    @Override
    public void deleteFacilitySubsystem(String facilitySubsystemId) {
        assetMaintenanceProcedureManager.deleteFacilitySubsystem(facilitySubsystemId);

    }

    @Override
    public List<FacilitySubsystem> getAllFacilitySubsystems() {
        return assetMaintenanceProcedureManager.getAllFacilitySubsystems();
    }

    @Override
    public FacilitySubsystem getFacilitySubsystemById(String id) {
        return assetMaintenanceProcedureManager.getFacilitySubsystemById(id);
    }

    @Override
    public FacilitySubsystem getFacilitySubsystemByCodeAndDescription(String code, String description) {
        return assetMaintenanceProcedureManager.getFacilitySubsystemByCodeAndDescription(code, description);
    }

    @Override
    public FacilitySystem addFacilitySystem(FacilitySystem facilitySystem) {
        return assetMaintenanceProcedureManager.addFacilitySystem(facilitySystem);
    }

    @Override
    public FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem) {
        return assetMaintenanceProcedureManager.updateFacilitySystem(facilitySystem);
    }

    @Override
    public void deleteFacilitySystem(String facilitySystemId) {
        assetMaintenanceProcedureManager.deleteFacilitySystem(facilitySystemId);
    }

    @Override
    public List<FacilitySystem> getAllFacilitySystems() {
        return assetMaintenanceProcedureManager.getAllFacilitySystems();
    }

    @Override
    public FacilitySystem getFacilitySystemById(String id) {
        return assetMaintenanceProcedureManager.getFacilitySystemById(id);
    }

    @Override
    public FacilitySystem getFacilitySystemByCodeAndDescription(String code, String description) {
        return assetMaintenanceProcedureManager.getFacilitySystemByCodeAndDescription(code, description);
    }

    @Override
    public MaintenanceProcedure saveFrequencyRef(String id, FrequencyRef frequencyRef) {
        return assetMaintenanceProcedureManager.saveFrequencyRef(id, frequencyRef);
    }

    @Override
    public MaintenanceProcedure saveNomenclatureRef(String id, NomenclatureRef nomenclatureRef) {
        return assetMaintenanceProcedureManager.saveNomenclatureRef(id, nomenclatureRef);
    }

    @Override
    public MaintenanceProcedure saveOwningOrganizationRef(String id, OrganizationRef owningOrganizationRef) {
        return assetMaintenanceProcedureManager.saveOwningOrganizationRef(id, owningOrganizationRef);
    }

    @Override
    public MaintenanceProcedure saveSkillRef(String id, SkillRef skillRef) {
        return assetMaintenanceProcedureManager.saveSkillRef(id, skillRef);
    }

    @Override
    public void processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetMaintenanceProcedureManager.processOrganizationRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processFrequencyRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetMaintenanceProcedureManager.processFrequencyRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processRegulatoryComplianceActionRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetMaintenanceProcedureManager.processRegulatoryComplianceActionRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processRegulatoryComplianceCodeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetMaintenanceProcedureManager.processRegulatoryComplianceCodeRefUpdate(dataReferenceUpdate);
    }

    @Override
    public List<NomenclatureRef> getAllNomenclatureRefs() {
        return assetMaintenanceProcedureManager.getAllNomenclatureRefs();
    }

    @Override
    public Nomenclature getNomenclatureById(String id) {
        return assetMaintenanceProcedureManager.getNomenclatureById(id);
    }

    @Override
    public List<MaintenanceProcedureRef> getRegulatoryComplianceProcedureRefs() {
        return assetMaintenanceProcedureManager.getRegulatoryComplianceProcedureRefs();
    }

    @Override
    public int getBulkUpdateRecordLimit() {
        return assetMaintenanceProcedureManager.getBulkUpdateRecordLimit();
    }
}
