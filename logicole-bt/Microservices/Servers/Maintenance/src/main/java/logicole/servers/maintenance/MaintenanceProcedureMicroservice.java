package logicole.servers.maintenance;

import logicole.apis.maintenance.IMaintenanceProcedureMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.CloneMaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.SpecialCharacter;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.common.servers.servers.Microservice;
import logicole.servers.maintenance.business.MaintenanceProcedureManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenanceProcedureMicroservice extends Microservice implements IMaintenanceProcedureMicroserviceApi {

    @Inject
    private MaintenanceProcedureManager maintenanceProcedureManager;

    public MaintenanceProcedureMicroservice() {
        super("MaintenanceProcedure");
    }


    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = maintenanceProcedureManager;
    }

    @Override
    public MaintenanceProcedure createMaintenanceProcedureDraft(MaintenanceProcedure maintenanceProcedure) {
        return maintenanceProcedureManager.createMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @Override
    public MaintenanceProcedure finalizeMaintenanceProcedureDraft(String id) {
        return maintenanceProcedureManager.finalizeMaintenanceProcedureDraft(id);
    }

    @Override
    public MaintenanceProcedure createDraftFromId(String id) {
        return maintenanceProcedureManager.createDraftFromId(id);
    }

    @Override
    public MaintenanceProcedure inactivateMaintenanceProcedure(String id, String userOrgNodeId) {
        return maintenanceProcedureManager.inactivateMaintenanceProcedure(id, userOrgNodeId);
    }

    @Override
    public MaintenanceProcedure findById(String id) {
        return maintenanceProcedureManager.findById(id);
    }

    @Override
    public List<MedicalEquipmentMaintenanceProcedureSummary> getMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        return maintenanceProcedureManager.getMedicalEquipmentMaintenanceProcedureSummaries(nodeId);
    }

    @Override
    public List<MedicalEquipmentMaintenanceProcedureSummary> getAgencyMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        return maintenanceProcedureManager.getAgencyMedicalEquipmentMaintenanceProcedureSummaries(nodeId);
    }

    @Override
    public MaintenanceProcedure associateMaintenancePlan(String id, MaintenancePlanRef maintenancePlanRef) {
        return maintenanceProcedureManager.associateMaintenancePlan(id, maintenancePlanRef);
    }

    @Override
    public MaintenanceProcedure unassociateMaintenancePlan(String id, MaintenancePlanRef maintenancePlanRef) {
        return maintenanceProcedureManager.unassociateMaintenancePlan(id, maintenancePlanRef);
    }

    @Override
    public MaintenanceProcedure saveMaintenanceProcedureHeaderInformation(MaintenanceProcedure maintenanceProcedure) {
        return maintenanceProcedureManager.saveMaintenanceProcedureHeaderInformation(maintenanceProcedure);
    }

    @Override
    public SearchResult<MaintenanceProcedure> getMaintenanceProcedureSearchResults(SearchInput searchInput, String ancestry, Integer level) {
        return maintenanceProcedureManager.getMaintenanceProcedureSearchResults(searchInput, ancestry, level);
    }

    @Override
    public MaintenanceProcedure updateGeneralInformation(MaintenanceProcedure maintenanceProcedure) {
        return maintenanceProcedureManager.updateGeneralInformation(maintenanceProcedure);
    }

    @Override
    public MaintenanceProcedure deleteById(String id) {
        return maintenanceProcedureManager.deleteById(id);
    }

    @Override
    public MaintenanceProcedure addMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        return maintenanceProcedureManager.addMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Override
    public MaintenanceProcedure addMaintenanceProcedureCatalogPart(String id,
                                                                   MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return maintenanceProcedureManager.addMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Override
    public MaintenanceProcedure updateMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return maintenanceProcedureManager.updateMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Override
    public MaintenanceProcedure deleteMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return maintenanceProcedureManager.deleteMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @Override
    public MaintenanceProcedure updateMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        return maintenanceProcedureManager.updateMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Override
    public MaintenanceProcedure deleteMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        return maintenanceProcedureManager.deleteMaintenanceProcedureGenericPart(id, genericPart);
    }

    @Override
    public List<GenericPart> getGenericParts() {
        return maintenanceProcedureManager.getGenericParts();
    }

    @Override
    public GenericPart addGenericPart(GenericPart genericPart) {
        return maintenanceProcedureManager.addGenericPart(genericPart);
    }

    @Override
    public GenericPart updateGenericPart(GenericPart genericPart) {
        return maintenanceProcedureManager.updateGenericPart(genericPart);
    }

    @Override
    public boolean deleteGenericPart(String id) {
        return maintenanceProcedureManager.deleteGenericPart(id);
    }

    @Override
    public List<TestEquipmentSpecialTool> getTestEquipmentSpecialTools() {
        return maintenanceProcedureManager.getTestEquipmentSpecialTools();
    }

    @Override
    public TestEquipmentSpecialTool createTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.createTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @Override
    public TestEquipmentSpecialTool updateTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.updateTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @Override
    public void deleteTestEquipmentSpecialToolById(String id) {
        maintenanceProcedureManager.deleteTestEquipmentSpecialToolById(id);
    }

    @Override
    public List<MiscellaneousSupply> getMiscellaneousSupplies() {
        return maintenanceProcedureManager.getMiscellaneousSupplies();
    }

    @Override
    public MiscellaneousSupply addMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.addMiscellaneousSupply(miscellaneousSupply);
    }

    @Override
    public MiscellaneousSupply updateMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.updateMiscellaneousSupply(miscellaneousSupply);
    }

    @Override
    public boolean deleteMiscellaneousSupply(String id) {
        return maintenanceProcedureManager.deleteMiscellaneousSupply(id);
    }

    @Override
    public List<SpecialCharacter> getSpecialCharacters() {
        return maintenanceProcedureManager.getSpecialCharacters();
    }

    @Override
    public MaintenanceProcedure addPreventiveMaintenanceTask(String id, Task task) {
        return maintenanceProcedureManager.addPreventiveMaintenanceTask(id, task);
    }

    @Override
    public MaintenanceProcedure updatePreventiveMaintenanceTask(String id, Task task) {
        return maintenanceProcedureManager.updatePreventiveMaintenanceTask(id, task);
    }

    @Override
    public MaintenanceProcedure deletePreventiveMaintenanceTask(String id, Task task) {
        return maintenanceProcedureManager.deletePreventiveMaintenanceTask(id, task);
    }

    @Override
    public MaintenanceProcedure addMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Override
    public MaintenanceProcedure updateMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.updateMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Override
    public MaintenanceProcedure deleteMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.deleteMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Override
    public MaintenanceProcedure createMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return maintenanceProcedureManager.createMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @Override
    public MaintenanceProcedure addMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Override
    public MaintenanceProcedure updateMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Override
    public MaintenanceProcedure deleteMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.deleteMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Override
    public MaintenanceProcedure createMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return maintenanceProcedureManager.createMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @Override
    public MaintenanceProcedure addInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.addInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure updateInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.updateInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure deleteInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.deleteInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure addCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.addCalibrationTask(id, calibrationTask);
    }

    @Override
    public MaintenanceProcedure updateCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.updateCalibrationTask(id, calibrationTask);
    }

    @Override
    public MaintenanceProcedure deleteCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.deleteCalibrationTask(id, calibrationTask);
    }

    @Override
    public MaintenanceProcedure addScheduledPartsReplacementTask(String id, Task task) {
        return maintenanceProcedureManager.addScheduledPartsReplacementTask(id, task);
    }

    @Override
    public MaintenanceProcedure updateScheduledPartsReplacementTask(String id, Task task) {
        return maintenanceProcedureManager.updateScheduledPartsReplacementTask(id, task);
    }

    @Override
    public MaintenanceProcedure deleteScheduledPartsReplacementTask(String id, Task task) {
        return maintenanceProcedureManager.deleteScheduledPartsReplacementTask(id, task);
    }

    @Override
    public MaintenanceProcedure addAcceptanceInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.addAcceptanceInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure updateAcceptanceInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.updateAcceptanceInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure deleteAcceptanceInspectionTask(String id, Task task) {
        return maintenanceProcedureManager.deleteAcceptanceInspectionTask(id, task);
    }

    @Override
    public MaintenanceProcedure addAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.addAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Override
    public MaintenanceProcedure updateAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.updateAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Override
    public MaintenanceProcedure deleteAcceptanceCalibrationTask(String id, CalibrationTask calibrationTask) {
        return maintenanceProcedureManager.deleteAcceptanceCalibrationTask(id, calibrationTask);
    }

    @Override
    public SearchResult<MaintenanceProcedure> getSiteMaintenanceProcedures(SearchInput searchInput, String currentNodeAncestry, Integer level) {
        return maintenanceProcedureManager.getSiteMaintenanceProcedures(searchInput, currentNodeAncestry, level);
    }

    @Override
    public MaintenanceProcedure copyTasks(String id, String type, List<Task> tasks) {
        return maintenanceProcedureManager.copyTasks(id, type, tasks);
    }

    @Override
    public MaintenanceProcedure copyCalibrationTasks(String id, String type, List<CalibrationTask> calibrationTasks) {
        return maintenanceProcedureManager.copyCalibrationTasks(id, type, calibrationTasks);
    }

    @Override
    public MaintenanceProcedure clone(CloneMaintenanceProcedure maintenanceProcedure) {
        return maintenanceProcedureManager.clone(maintenanceProcedure);
    }

    @Override
    public Integer getMaxUploadSize() {
        return maintenanceProcedureManager.getMaxUploadSize();
    }

    @Override
    public List<Attachment> addAttachment(String id, Attachment attachment) {
        return maintenanceProcedureManager.addAttachment(id, attachment);
    }


    @Override
    public List<Attachment> saveAttachment(String id, Attachment attachment) {
        return maintenanceProcedureManager.saveAttachment(id, attachment);
    }

    @Override
    public List<Attachment> removeAttachment(String id, String fileId) {
        return maintenanceProcedureManager.removeAttachment(id, fileId);
    }
}
