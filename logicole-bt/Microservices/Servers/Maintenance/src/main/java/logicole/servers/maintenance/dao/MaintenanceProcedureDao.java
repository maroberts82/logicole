package logicole.servers.maintenance.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.GenericPartRef;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupplyRef;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialToolRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class MaintenanceProcedureDao extends BaseMaintenanceDao<MaintenanceProcedure> {
    @Inject
    private StringUtil stringUtil;

    private static final String COLLECTION_NAME = "MaintenanceProcedure";
    private static final boolean ALLOW_DELETE = false;
    private static final String IS_AGENCY_LEVEL = "isAgencyLevel";
    private static final String MAINTENANCE_PROCEDURE_ID = "_id";
    private static final String IS_ACTIVE = "isActive";
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String GENERIC_PARTS_REF_ID = "genericParts.genericPartRef.id";
    private static final String PROCEDURE_IDENTIFIER = "procedureIdentifier";
    private static final String TEST_EQUIPMENT_SPECIAL_TOOLS_REF_ID = "testEquipmentSpecialTools.testEquipmentSpecialToolRef.id";
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MISC_SUPPLIES_REF_ID = "miscellaneousSupplies.miscellaneousSupplyRef.id";
    private static final String IS_DRAFT = "isDraft";
    private static final String PROCEDURE_TITLE = "procedureTitle";
    private static final String VERSION_NUMBER = "versionNumber";
    private static final String MANAGED_BY_NODE_ID = "managedByNodeRef.id";
    private static final String ATTACHMENTS = "attachments";
    private static final String FILE_ID = "fileRef.fileId";
    private static final String ATTACHMENTS_FILE_ID = ATTACHMENTS + "." + FILE_ID;
    private static final String DERIVED_FROM_PROCEDURE_ID = "derivedFromProcedureSummary._id";

    private static final String NOMENCLATURE_REF_MANAGED_BY_NODE_REF = "nomenclatureRef.managedByNodeRef";

    public MaintenanceProcedureDao() {
        super(MaintenanceProcedure.class, COLLECTION_NAME, MaintenanceProcedureRef.class, ALLOW_DELETE);
    }

    public MaintenanceProcedure inactivateMaintenanceProcedure(String id) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set(IS_ACTIVE, false);
        return findOneAndUpdate(query, updateOperations);
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_DRAFT).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(MANAGED_BY_NODE_REF_ID).equal(nodeId);
        query.project(MAINTENANCE_PROCEDURE_ID, true);
        query.project(PROCEDURE_TITLE, true);
        query.project(VERSION_NUMBER, true);
        query.project(PROCEDURE_IDENTIFIER, true);
        query.project(MANAGED_BY_NODE_ID, true);

        List<MaintenanceProcedure> procedures = query.asList();
        return procedures.stream()
                .map(MaintenanceProcedure::getSummary)
                .collect(Collectors.toList());
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getAgencyMedicalEquipmentMaintenanceProcedureSummaries(String nodeId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_DRAFT).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(MANAGED_BY_NODE_REF_ID).equal(nodeId);
        query.field(IS_AGENCY_LEVEL).equal(true);
        query.project(MAINTENANCE_PROCEDURE_ID, true);
        query.project(PROCEDURE_TITLE, true);
        query.project(VERSION_NUMBER, true);
        query.project(PROCEDURE_IDENTIFIER, true);
        query.project(MANAGED_BY_NODE_ID, true);

        List<MaintenanceProcedure> procedures = query.asList();
        return procedures.stream()
                .map(MaintenanceProcedure::getSummary)
                .collect(Collectors.toList());
    }

    public MaintenanceProcedure addMaintenancePlanRef(String id, MaintenancePlanRef maintenancePlanRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.push("maintenancePlanRefs", maintenancePlanRef);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateMaintenancePlanRefs(String id, List<MaintenancePlanRef> maintenancePlanRefs) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("maintenancePlanRefs", maintenancePlanRefs);
        return findOneAndUpdate(query, updateOperations);
    }

    public boolean isGenericPartReferencedInActiveProcedure(String genericPartRefId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(IS_DRAFT).equal(false);
        query.field(GENERIC_PARTS_REF_ID).equal(genericPartRefId);
        return query.count() > 0;
    }

    public boolean isTestEquipmentReferencedInActiveProcedure(String testEquipmentSpecialToolRefId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(IS_DRAFT).equal(false);
        query.field(TEST_EQUIPMENT_SPECIAL_TOOLS_REF_ID).equal(testEquipmentSpecialToolRefId);
        return query.count() > 0;
    }

    public boolean isMiscSupplyReferencedInActiveProcedure(String miscSupplyRefId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(IS_DRAFT).equal(false);
        query.field(MISC_SUPPLIES_REF_ID).equal(miscSupplyRefId);
        return query.count() > 0;
    }

    public MaintenanceProcedure addMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        genericPart.genericPartId = stringUtil.getUUID();
        updateOperations.push("genericParts", genericPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("genericParts.genericPartId").equal(genericPart.genericPartId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("genericParts.$", genericPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureGenericPart(String id, MaintenanceProcedureGenericPart genericPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("genericParts", genericPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addMaintenanceProcedureCatalogPart(String id,
                                                                   MaintenanceProcedureCatalogedPart mpCatalogPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        mpCatalogPart.catalogedPartId = stringUtil.getUUID();
        updateOperations.push("catalogedParts", mpCatalogPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("catalogedParts.catalogedPartId").equal(mpCatalogPart.catalogedPartId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("catalogedParts.$", mpCatalogPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureCatalogPart(String id,
                                                                      MaintenanceProcedureCatalogedPart mpCatalogPart) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("catalogedParts", mpCatalogPart);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        testEquipmentSpecialTool.testEquipmentSpecialToolId = stringUtil.getUUID();
        updateOperations.push("testEquipmentSpecialTools", testEquipmentSpecialTool);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("testEquipmentSpecialTools.testEquipmentSpecialToolId").equal(testEquipmentSpecialTool.testEquipmentSpecialToolId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("testEquipmentSpecialTools.$", testEquipmentSpecialTool);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureTestEquipmentSpecialTool(String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("testEquipmentSpecialTools", testEquipmentSpecialTool);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addCalibrationTask(String id, CalibrationTask calibrationTask) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        calibrationTask.taskId = stringUtil.getUUID();
        updateOperations.push("calibrationTasks", calibrationTask);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateCalibrationTask(String id, CalibrationTask calibrationTask) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("calibrationTasks.taskId").equal(calibrationTask.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("calibrationTasks.$", calibrationTask);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteCalibrationTask(String id, CalibrationTask calibrationTask) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("calibrationTasks", calibrationTask);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addPreventiveMaintenanceTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        task.taskId = stringUtil.getUUID();
        updateOperations.push("preventiveMaintenanceTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updatePreventiveMaintenanceTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("preventiveMaintenanceTasks.taskId").equal(task.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("preventiveMaintenanceTasks.$", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deletePreventiveMaintenanceTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("preventiveMaintenanceTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        task.taskId = stringUtil.getUUID();
        updateOperations.push("inspectionTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("inspectionTasks.taskId").equal(task.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("inspectionTasks.$", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("inspectionTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        miscellaneousSupply.miscellaneousSupplyId = stringUtil.getUUID();
        updateOperations.push("miscellaneousSupplies", miscellaneousSupply);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("miscellaneousSupplies.miscellaneousSupplyId").equal(miscellaneousSupply.miscellaneousSupplyId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("miscellaneousSupplies.$", miscellaneousSupply);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteMaintenanceProcedureMiscellaneousSupply(String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("miscellaneousSupplies", miscellaneousSupply);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addScheduledPartsReplacementTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        task.taskId = stringUtil.getUUID();
        updateOperations.push("scheduledPartsReplacementTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateScheduledPartsReplacementTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("scheduledPartsReplacementTasks.taskId").equal(task.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("scheduledPartsReplacementTasks.$", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteScheduledPartsReplacementTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("scheduledPartsReplacementTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addAcceptanceInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        task.taskId = stringUtil.getUUID();
        updateOperations.push("acceptanceInspectionTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateAcceptanceInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("acceptanceInspectionTasks.taskId").equal(task.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("acceptanceInspectionTasks.$", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteAcceptanceInspectionTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("acceptanceInspectionTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure addAcceptanceCalibrationTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        task.taskId = stringUtil.getUUID();
        updateOperations.push("acceptanceCalibrationTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure updateAcceptanceCalibrationTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field("acceptanceCalibrationTasks.taskId").equal(task.taskId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("acceptanceCalibrationTasks.$", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure deleteAcceptanceCalibrationTask(String id, Task task) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.pull("acceptanceCalibrationTasks", task);
        return findOneAndUpdate(query, updateOperations);
    }

    public MaintenanceProcedure findLastFinalizedProcedureByIdentifier(String procedureIdentifier) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(PROCEDURE_IDENTIFIER).equal(procedureIdentifier);
        query.field(METADATA_IS_DELETED).equal(false);
        return query.findFirst();
    }

    public boolean isCurrentActiveVersion(String id) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field(IS_DRAFT).equal(false);
        query.field(IS_ACTIVE).equal(true);
        query.field(METADATA_IS_DELETED).equal(false);
        return query.count() > 0;
    }

    public boolean isProcedureAlreadyClonedOrPromoted(String id) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(DERIVED_FROM_PROCEDURE_ID).equal(id);
        query.field(METADATA_IS_DELETED).equal(false);
        return query.count() > 0;
    }

    public boolean isDraftAlreadyCreated(MaintenanceProcedure maintenanceProcedure) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(PROCEDURE_IDENTIFIER).equal(maintenanceProcedure.procedureIdentifier);
        query.field(MANAGED_BY_NODE_REF_ID).equal(maintenanceProcedure.managedByNodeRef.id);
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(IS_DRAFT).equal(true);
        return query.count() > 0;
    }

    public List<Attachment> addAttachment(String id, Attachment attachment) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.push(ATTACHMENTS, attachment);
        MaintenanceProcedure maintenanceProcedure = findOneAndUpdate(query, updateOperations);
        return maintenanceProcedure.attachments;
    }


    public List<Attachment> saveAttachment(String id, Attachment attachment) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field(ATTACHMENTS_FILE_ID).equal(attachment.fileRef.fileId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("attachments.$", attachment);
        MaintenanceProcedure maintenanceProcedure = findOneAndUpdate(query, updateOperations);
        return maintenanceProcedure.attachments;
    }

    public List<Attachment> removeAttachment(String id, String fileId) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MAINTENANCE_PROCEDURE_ID).equal(new ObjectId(id));
        query.field(ATTACHMENTS_FILE_ID).equal(fileId);
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        HashMap<String, String> attachment = new HashMap<>();
        attachment.put(FILE_ID, fileId);
        updateOperations.pull(ATTACHMENTS, attachment);
        MaintenanceProcedure maintenanceProcedure = findOneAndUpdate(query, updateOperations);
        return maintenanceProcedure.attachments;
    }

    public int updateCatalogedPart(CatalogRef catalogRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field("catalogedParts.catalogedPart._id").equal(catalogRef.getId());
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("catalogedParts.$[filter].catalogedPart.description", catalogRef.shortDescription);
        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(List.of(Filters.eq("filter.catalogedPart._id", catalogRef.getId())));
        return update(query, updateOperations, updateOptions);
    }

    public int updateGenericPartRef(GenericPartRef genericPartRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(GENERIC_PARTS_REF_ID).equal(genericPartRef.getId());
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("genericParts.$.genericPartRef", genericPartRef);
        return update(query, updateOperations);
    }

    public int updateTestEquipmentSpecialToolRef(TestEquipmentSpecialToolRef testEquipmentSpecialToolRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(TEST_EQUIPMENT_SPECIAL_TOOLS_REF_ID).equal(testEquipmentSpecialToolRef.getId());
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("testEquipmentSpecialTools.$.testEquipmentSpecialToolRef", testEquipmentSpecialToolRef);
        return update(query, updateOperations);
    }

    public int updateMiscellaneousSupplyRef(MiscellaneousSupplyRef miscellaneousSupplyRef) {
        Query<MaintenanceProcedure> query = getQuery();
        query.field(MISC_SUPPLIES_REF_ID).equal(miscellaneousSupplyRef.getId());
        UpdateOperations<MaintenanceProcedure> updateOperations = getDatabaseOperation();
        updateOperations.set("miscellaneousSupplies.$.miscellaneousSupplyRef", miscellaneousSupplyRef);
        return update(query, updateOperations);
    }

    public int updateNomenclature(NomenclatureRef nomenclatureRef) {
        return updateArrayRefs("maintenancePlanRefs.nomenclatureRef", nomenclatureRef);
    }

    public int updateManagedByOrgRef(OrganizationRef organizationRef) {
        updateRefs(NOMENCLATURE_REF_MANAGED_BY_NODE_REF, organizationRef);
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateDeepOrgRef(OrganizationRef organizationRef, String orgId, String orgRef, String orgIdFilter) {
        String refId = organizationRef.getId();

        Query<MaintenanceProcedure> query = getQuery();
        query.field(orgId).equal(refId);

        UpdateOperations<MaintenanceProcedure> operations = getDatabaseOperation();
        operations.set(orgRef, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(orgIdFilter, refId)));

        return this.update(query, operations, options);
    }

// TODO - uncomment once common model can be updated
//    public int updateItem(ItemRef itemRef) {
//        return updateArrayRefs("maintenancePlanRefs.itemRef", itemRef);
//    }

}
