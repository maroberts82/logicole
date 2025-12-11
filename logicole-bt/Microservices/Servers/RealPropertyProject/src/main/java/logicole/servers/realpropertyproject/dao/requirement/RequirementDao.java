package logicole.servers.realpropertyproject.dao.requirement;

import com.mongodb.BasicDBObject;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.PackageChild;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementDashboardInfo;
import logicole.common.datamodels.realpropertyproject.RequirementJournalActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementLegacyWorkflowHistory;
import logicole.common.datamodels.realpropertyproject.RequirementPrioritization;
import logicole.common.datamodels.realpropertyproject.RequirementPrioritizationActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementPriority;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.RequirementRequestActionInfo;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Dependent
public class RequirementDao extends BaseProjectDao<Requirement> {

    private static final String COLLECTION_NAME = "Requirement";

    private static final String EQUIPMENT_REF_LIST = "assetRefList";
    private static final String EQUIPMENT_REF_LIST_ID = EQUIPMENT_REF_LIST + ".id";
    private static final String ID_FIELD = "_id";
    private static final String WORKFLOW_STATE_FIELD = "workflowState";
    private static final String WORKFLOW_STATE_CURRENT_STEP_NAME = "workflowState.currentStep.name";
    private static final String REQ_WORKFLOW_PROCESS_FIELD = "requirementWorkflowProcess";
    private static final String CUSTOM_FIELD_VALUES_PATH = "customFieldValues";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES_PATH + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String APPROVE = "Approve";
    private static final String SUBMIT = "Submit for Approval";
    private static final String ACCEPT = "Accept";
    private static final String ACTIVE = "isRecordActive";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String PACKAGE_IND = "isPackageInd";
    private static final String PACKAGE_REF_ID = "packageRefId";
    private static final String PACKAGE_CHILD_LIST = "packageChildList";
    private static final String PACKAGE_CHILD_LIST_FACILITY_REF = PACKAGE_CHILD_LIST + ".facilityRef";
    private static final String PACKAGE_CHILD_LIST_FACILITY_REF_ID = PACKAGE_CHILD_LIST_FACILITY_REF + ".id";
    private static final String TAG_REF_LIST_NAME = "tagRefList";
    private static final String TAG_REF_LIST_ID_NAME = TAG_REF_LIST_NAME + ".id";
    private static final String PROGRAM_FISCAL_YEAR = "programFiscalYear";
    private static final String LOCAL_PROJECT_NUMBER = "localProjectNumber";
    private static final String LEGACY_WORKFLOW_HISTORIES = "legacyWorkflowHistories";

    private static final String WORK_ORDER_REF = "workOrderRef";
    private static final String WORK_ORDER_REF_ID = WORK_ORDER_REF + ".id";

    private static final String PROJECT_REF = "projectRef";
    private static final String PROJECT_REF_ID = PROJECT_REF + ".id";

    private static final String SPACE_REF_LIST = "spaceRefList";
	private static final String SPACE_REF_ELEMENT = SPACE_REF_LIST + ".$[element]";
	private static final String SPACE_REF_ID = SPACE_REF_LIST + ".id";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
    
    private static final String REQUEST_FUND_LIST = "requestFundList";
    private static final String REQUEST_PROJECT_CENTER = REQUEST_FUND_LIST + ".funding.projectFundingNodeRef";
    private static final String REQUEST_PROJECT_CENTER_ID = REQUEST_PROJECT_CENTER + ".id";
    private static final String REQUEST_PROJECT_CENTER_FUNDING_SOURCE = REQUEST_PROJECT_CENTER + ".fundingSourceRefs";
    private static final String REQUEST_PROJECT_CENTER_ID_FUNDING_SOURCE_ID = REQUEST_PROJECT_CENTER_FUNDING_SOURCE + ".id";
    private static final String REQUEST_EXPENSE_CENTER = REQUEST_FUND_LIST + ".funding.expenseFundingNodeRef";
    private static final String REQUEST_EXPENSE_CENTER_FUNDING_SOURCE = REQUEST_EXPENSE_CENTER + ".fundingSourceRefs";
    private static final String REQUEST_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID = REQUEST_EXPENSE_CENTER_FUNDING_SOURCE + ".id";

    private static final String PROGRAMMED_FUND_LIST = "programmedFundList";
    private static final String PROGRAMMED_PROJECT_CENTER = PROGRAMMED_FUND_LIST + ".funding.projectFundingNodeRef";
    private static final String PROGRAMMED_PROJECT_CENTER_ID = PROGRAMMED_PROJECT_CENTER + ".id";
    private static final String PROGRAMMED_PROJECT_CENTER_FUNDING_SOURCE = PROGRAMMED_PROJECT_CENTER + ".fundingSourceRefs";
    private static final String PROGRAMMED_PROJECT_CENTER_ID_FUNDING_SOURCE_ID = PROGRAMMED_PROJECT_CENTER_FUNDING_SOURCE + ".id";
    private static final String PROGRAMMED_EXPENSE_CENTER = PROGRAMMED_FUND_LIST + ".funding.expenseFundingNodeRef";
    private static final String PROGRAMMED_EXPENSE_CENTER_FUNDING_SOURCE = PROGRAMMED_EXPENSE_CENTER + ".fundingSourceRefs";
    private static final String PROGRAMMED_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID = PROGRAMMED_EXPENSE_CENTER_FUNDING_SOURCE + ".id";

    private static final String EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "programmedFundList.$[].funding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "programmedFundList.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "programmedFundList.$[].funding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "programmedFundList.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String REQUEST_FUND_EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "requestFundList.$[].funding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String REQUEST_FUND_EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "requestFundList.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String REQUEST_FUND_PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "requestFundList.$[].funding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String REQUEST_FUND_PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "requestFundList.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String CURRENT_ORGANIZATION_REF = "requirementWorkflowProcess.currentOrganizationRef";

    private static final String WORKFLOW_STEP_HISTORIES_ORGANIZATION_REF =
            "workflowState.workflowStepHistories.$[element].currentUserBtRef.organizationRef";
    private static final String WORKFLOW_STEP_HISTORIES_ORGANIZATION_REF_ID =
            "workflowState.workflowStepHistories.currentUserBtRef.organizationRef.id";

    private static final String WORKFLOW_STATE_ORGANIZATION_REF = "workflowState.organizationRef";

    private static final String PROCESS_LEVEL_PROCESS_LIST_ORGANIZATION_REF =
            "requirementWorkflowProcess.levelProcessList.$[element].organizationRef";
    private static final String PROCESS_LEVEL_PROCESS_LIST_ORGANIZATION_REF_ID =
            "requirementWorkflowProcess.levelProcessList.organizationRef.id";


    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";
    private static final String ELEMENT_ORGANIZATION_REF_ID_FILTER = "element.currentUserBtRef.organizationRef.id";
    private static final String PROCESS_LEVEL_ORGANIZATION_REF_ID_FILTER = "element.organizationRef.id";


    public RequirementDao() {
        super(Requirement.class, COLLECTION_NAME, RequirementRef.class, true);
    }

    public Requirement updateRequirementWorkflowProcess(String requirementId, RequirementWorkflowProcess requirementWorkflowProcess) {
        Query<Requirement> query = this.getQuery();
        query.field(ID_FIELD).equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(REQ_WORKFLOW_PROCESS_FIELD, requirementWorkflowProcess);
        this.update(query, op);
        return query.get();
    }

    public Requirement setPackageChildList(String requirementId, List<PackageChild> packageChildList) {
        Query<Requirement> query = getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> updateOps = getDatabaseOperation();
        if (!ListUtil.isEmpty(packageChildList)) {
            updateOps.set(PACKAGE_CHILD_LIST, packageChildList);
        } else {
            updateOps.unset(PACKAGE_CHILD_LIST);
        }
        update(query, updateOps);
        return findById(requirementId);
    }

    public List<String> getRequirementProgramFiscalYears() {
        Query<Requirement> query = getQuery();
        BasicDBObject bdo = new BasicDBObject(PROGRAM_FISCAL_YEAR, new BasicDBObject("$ne", null));
        query.or(
                query.criteria(ACTIVE).equal(true),
                query.criteria(ACTIVE).equal(null),
                query.criteria(ACTIVE).doesNotExist()
        );
        List<String> fiscalYears = query.distinct(PROGRAM_FISCAL_YEAR, bdo);
        Collections.sort(fiscalYears);
        return fiscalYears;
    }

    public List<Requirement> getUnfundedRequirementsByProgramFiscalYear(RequirementPrioritizationActionInfo prioritization) {
        Query<Requirement> query = getQuery();
        query.or(
                query.criteria(ACTIVE).equal(true),
                query.criteria(ACTIVE).equal(null),
                query.criteria(ACTIVE).doesNotExist()
        );
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(ERequirementWorkflowStepName.APPROVED.displayText, ERequirementWorkflowStepName.CLOSED.displayText, "", null));
        query.field(SITE_REF_ID).in(prioritization.siteIds);
        query.field(PROGRAM_FISCAL_YEAR).equal(prioritization.programFiscalYear);
        return query.asList();
    }

    public int saveRequirementPrioritization(RequirementPrioritizationActionInfo prioritizationActionInfo) {
        Query<Requirement> query = getQuery();
        query.field(PROGRAM_FISCAL_YEAR).equal(prioritizationActionInfo.programFiscalYear);
        query.field(SITE_REF_ID).in(prioritizationActionInfo.siteIds);

        UpdateOperations<Requirement> op = getDatabaseOperation();
        BasicDBObject pullFields = new BasicDBObject("nodeTypeRef.level", prioritizationActionInfo.nodeTypeRef.level);
        op.pull("priorityList", pullFields);
        updateMany(query.getFilter(), op);

        List<WriteModel<Requirement>> writes = new ArrayList<>();
        for (RequirementPrioritization prioritization : prioritizationActionInfo.requirementPrioritization) {
            Optional<RequirementPriority> requirementPriority = prioritization.priorityList.stream()
                    .filter(p -> p.nodeTypeRef.level.equals(prioritizationActionInfo.nodeTypeRef.level))
                    .findFirst();

            requirementPriority.ifPresent(priority -> writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", new ObjectId(prioritization.id)),
                            new Document("$push", new Document("priorityList", priority))
                    )
            ));
        }

        return bulkUpdate(writes);
    }

    public void removePackageRefIds(String packageId) {
        Query<Requirement> query = getQuery();
        query.field(PACKAGE_REF_ID).equalIgnoreCase(packageId);

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.unset(PACKAGE_REF_ID);

        updateMany(query.getFilter(), op);
    }

    public List<Requirement> findRequirementsByFacilityId(String facilityId) {
        Query<Requirement> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.asList();
    }

    public List<Requirement> findRequirementsByPackageIds(List<String> packageIds) {
        Query<Requirement> query = getQuery();
        query.field(PACKAGE_REF_ID).in(packageIds);
        return query.asList();
    }

    public List<Requirement> findRequirementsByWorkOrderId(String workOrderId) {
        Query<Requirement> query = getQuery();
        query.field(WORK_ORDER_REF_ID).equal(workOrderId);
        return query.asList();
    }

    public List<Requirement> findAvailableRequirementsToPackage(String packageId, String facilityId) {
        Query<Requirement> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(PACKAGE_IND).equal(false);
        query.field(ACTIVE).equal(true);
        query.or(
                query.criteria(PACKAGE_REF_ID).equal(null),
                query.criteria(PACKAGE_REF_ID).doesNotExist(),
                query.criteria(PACKAGE_REF_ID).equal(packageId));
        return query.asList();

    }

    public List<Requirement> findRequirementsByEquipmentId(String equipmentId) {
        Query<Requirement> query = getQuery();
        query.filter(EQUIPMENT_REF_LIST_ID, equipmentId);
        return query.asList();
    }

    public List<Requirement> findRequirementsByRoomIds(List<String> roomIds, String managedByNodeId) {
        Query<Requirement> query = getQuery();
        query.field(SPACE_REF_ID).in(roomIds);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.asList();
    }

    public long countRequirementsInSpace(String spaceId, String spaceIdentifier, String managedByNodeId) {
        Query<Requirement> query = getQuery();
        query.filter(SPACE_REF_ID, spaceId);
        query.filter("spaceRefList.identifier", spaceIdentifier);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.count();
    }

    public List<Requirement> findAvailableRequirementsForProject(String id, List<String> facilityId) {
        Query<Requirement> query = this.getQuery();
        query.field(FACILITY_REF_ID).in(facilityId);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.or(
                query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(ERequirementWorkflowStepName.APPROVED.displayText),
                query.criteria(PROJECT_REF_ID).equal(id)
        );
        query.or(
                query.criteria(WORK_ORDER_REF_ID).equal(null),
                query.criteria(WORK_ORDER_REF_ID).doesNotExist()
        );
        // individual requirements & requirement packages
        query.or(query.and(
                query.or(query.criteria(PACKAGE_IND).equal(false), query.criteria(PACKAGE_IND).equal(null),
                        query.criteria(PACKAGE_IND).doesNotExist()),
                query.or(query.criteria(PACKAGE_REF_ID).equal(null), query.criteria(PACKAGE_REF_ID).doesNotExist())),
                query.criteria(PACKAGE_IND).equal(true));

        query.field(ACTIVE).equal(true);
        query.or(
                query.criteria(PROJECT_REF_ID).equal(null),
                query.criteria(PROJECT_REF_ID).doesNotExist(),
                query.criteria(PROJECT_REF_ID).equal(id)
        );
        return query.asList();
    }

    public List<Requirement> findAvailableRequirementsToPackageByFacilityIds(String packageId, List<String> facilityIds) {
        Query<Requirement> query = getQuery();
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.or(
                query.criteria(PACKAGE_IND).equal(false),
                query.criteria(PACKAGE_IND).equal(null),
                query.criteria(PACKAGE_IND).doesNotExist()
        );
        query.field(ACTIVE).equal(true);
        query.or(
                query.criteria(PACKAGE_REF_ID).equal(null),
                query.criteria(PACKAGE_REF_ID).doesNotExist(),
                query.criteria(PACKAGE_REF_ID).equal(packageId));
        return query.asList();
    }

    public List<Requirement> findAvailableRequirementsToPackageBySite(String packageId, String siteId) {
        Query<Requirement> query = getQuery();
        query.field(SITE_REF_ID).equal(siteId);
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(ERequirementWorkflowStepName.CLOSED.displayText, "", null));
        query.or(
                query.criteria(PACKAGE_IND).equal(false),
                query.criteria(PACKAGE_IND).equal(null),
                query.criteria(PACKAGE_IND).doesNotExist()
        );
        query.field(ACTIVE).equal(true);
        query.or(
                query.criteria(PACKAGE_REF_ID).equal(null),
                query.criteria(PACKAGE_REF_ID).doesNotExist(),
                query.criteria(PACKAGE_REF_ID).equal(packageId));

        query.or((query.and(query.criteria(PACKAGE_REF_ID).equal(packageId),
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(ERequirementWorkflowStepName.ASSIGNED.displayText))),
        query.or(query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(ERequirementWorkflowStepName.ASSIGNED.displayText, "", null))));
        query.field(FACILITY_REF).notEqual(null);
        return query.asList();
    }

    public int updateProjectRef(List<String> ids, RealPropertyProjectRef projectRef) {
        Query<Requirement> query = getQueryByIds(ids);

        UpdateOperations<Requirement> ops = getDatabaseOperation();
        ops.set(PROJECT_REF, projectRef);

        return update(query, ops);
    }

    public int updateFacilityRefsInRequirements(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateFacilityRefsInPackages(FacilityRef facilityRef) {
        Query<Requirement> query = getQuery();
        query.field(PACKAGE_CHILD_LIST_FACILITY_REF_ID).equal(facilityRef.getId());

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PACKAGE_CHILD_LIST + ".$[element].facilityRef", facilityRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(
                Collections.singletonList(Filters.eq("element.facilityRef.id", facilityRef.getId())));

        return this.update(query, operations, options);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public int updateRequirementActiveByPackageRefIds(List<String> packageRefIds, boolean isActive) {
        Query<Requirement> query = getQuery();
        query.field(PACKAGE_REF_ID).in(packageRefIds);
        UpdateOperations<Requirement> ops = getDatabaseOperation();
        ops.set(ACTIVE, isActive);
        return update(query, ops);
    }

    public long updateRequirementsActiveByFacilityIds(List<String> facilityIds) {
        Query<Requirement> query = getQuery();
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.field(ACTIVE).equal(false);

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(ACTIVE, true);

        return update(query, op);
    }

    public int clearLocalProjectNumbers(List<String> ids) {
        Query<Requirement> query = getQueryByIds(ids);

        UpdateOperations<Requirement> ops = getDatabaseOperation();
        ops.set(LOCAL_PROJECT_NUMBER, "");

        return update(query, ops);
    }

    public long getRequirementStatusCountByFacilityId(String facilityId, Boolean isActive) {
        Query<Requirement> query = getQuery();
        query.filter(FACILITY_REF_ID, facilityId);
        query.field(ACTIVE).equal(isActive);
        return query.count();
    }

    public long getActiveRequirementCountByAsset(String assetId) {
        Query<Requirement> query = getQuery();
        query.filter("assetRefList.id", assetId);
        query.field(ACTIVE).equal(true);
        return query.count();
    }

    public void saveWorkOrderRef(String requirementId, WorkOrderRef workOrderRef) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(WORK_ORDER_REF, workOrderRef);
        this.update(query, op);
    }

    public Requirement addLegacyWorkflowHistory(String requirementId,
                                                RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.push(LEGACY_WORKFLOW_HISTORIES, legacyWorkflowHistory);
        update(query, op);
        return findById(requirementId);
    }

    public Requirement addReplaceLegacyWorkflowHistories(String requirementId,
                                                         List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(LEGACY_WORKFLOW_HISTORIES, legacyWorkflowHistories);
        update(query, op);
        return findById(requirementId);
    }

    public Requirement removeLegacyWorkflowHistory(String requirementId,
                                                   RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.pull(LEGACY_WORKFLOW_HISTORIES, legacyWorkflowHistory);
        update(query, op);
        return findById(requirementId);
    }

    public Requirement removeAllLegacyWorkflowHistories(String requirementId) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(requirementId));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.unset(LEGACY_WORKFLOW_HISTORIES);
        update(query, op);
        return findById(requirementId);
    }

    public List<Requirement> getRequirementsBySectionId(String sectionId, Boolean isActive) {
        Query<Requirement> query = getQuery();
        query.filter("sectionRefList.id", sectionId);
        if ( isActive != null ) {
        	query.field(ACTIVE).equal(isActive);
        }
        return query.asList();
    }

    public int removePackageRefId(String id, Boolean removeProject) {
        Query<Requirement> query = this.getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.unset(PACKAGE_REF_ID);
        if (removeProject) {
            op.unset(PROJECT_REF);
        }
        
        op.unset(WORK_ORDER_REF);
        return update(query, op);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<Requirement> recordsWithCustomFieldValues = getRequirementRecordsByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public List<Requirement> getRequirementRecordsByCustomFieldId(String customFieldId) {
        Query<Requirement> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public Requirement saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<Requirement> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        this.update(query, op);
        return this.findById(id);
    }

    public Requirement saveCustomFieldRefList(String requirementId, List<CustomFieldValue> customFieldValues) {
        Query<Requirement> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(requirementId));

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        this.update(query, op);
        return this.findById(requirementId);
    }

    public int updateRequirementsActive(List<String> ids, boolean isActive) {
        Query<Requirement> query = getQueryByIds(ids);

        UpdateOperations<Requirement> ops = getDatabaseOperation();
        ops.set(ACTIVE, isActive);

        return update(query, ops);
    }

    public Requirement getRequirementFromWorkOrderId(String workOrderId) {
        Query<Requirement> query = getQuery();
        query.filter(WORK_ORDER_REF_ID, workOrderId);
        return query.get();
    }

    public int unsetLocalProjectNumInPackage(String packageId) {
        Query<Requirement> query = getQuery();
        query.filter(PACKAGE_REF_ID, packageId);
        query.field(LOCAL_PROJECT_NUMBER).exists();
        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.unset(LOCAL_PROJECT_NUMBER);
        return this.update(query, operations);
    }

    public RequirementDashboardInfo getRequirementDashboardStats(Date fromDate, String currentUserNodeRefId, List<String> facilityIds) {
        RequirementDashboardInfo requirementDashboardInfo = new RequirementDashboardInfo();
        requirementDashboardInfo.requirementActionRequiredDue = 0;

        Instant fromDateInstant;
        fromDateInstant = fromDate.toInstant();
        Document match2 = Document.parse("{$match: { $and: [{'journals.journalActions.requiredDate' : {$lte : new Date()}}," +
                "{'journals.journalActions.requiredDate' : {$gt : ISODate('" + fromDateInstant + "')}}" +
                "{'journals.journalActions.completedDate' : null}]}}");
        Document unwind1 = new Document("$unwind", "$journals");
        Document unwind2 = new Document("$unwind", "$journals.journalActions");
        Document group = Document.parse("{$group: {_id: null, requirementActionRequiredDue: {$sum: 1 }}}");

        List<Document> pipeline = new ArrayList<>();

        if (!ListUtil.isEmpty(facilityIds)) {
            Document match1 = Document.parse("{$match: { $or: [{\"" + FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}," +
                    "{\"" + PACKAGE_CHILD_LIST_FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}]}}");
            pipeline.add(match1);
        }

        pipeline.addAll(Arrays.asList(unwind1, unwind2, match2, group));
        AggregateIterable<RequirementDashboardInfo> results = mongoDbCollection.aggregate(pipeline, RequirementDashboardInfo.class);
        Iterator<RequirementDashboardInfo> iter = results.iterator();

        if (iter.hasNext()) {
            RequirementDashboardInfo result = iter.next();
            requirementDashboardInfo.requirementActionRequiredDue = result.requirementActionRequiredDue;
        }

        Query<Requirement> query = getQuery();
        query.field(WORKFLOW_STATE_FIELD).exists();
        query.field("requirementWorkflowProcess.currentOrganizationRef.id").equal(currentUserNodeRefId);
        query.or(
                query.criteria("workflowState.currentStep.workflowStepDefinition.workflowActions.name").equal(APPROVE),
                query.criteria("workflowState.currentStep.workflowStepDefinition.workflowActions.name").equal(SUBMIT)
        );
        requirementDashboardInfo.actionRequiredQty = query.count();

        return requirementDashboardInfo;
    }

    public List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo(List<String> facilityIds, Date fromDate) {
        Instant fromDateInstant;
        fromDateInstant = fromDate.toInstant();
        Document match2 = Document.parse("{$match: { $and: [{'journals.journalActions.requiredDate' : {$lte : new Date()}}," +
                "{'journals.journalActions.requiredDate' : {$gt : ISODate('" + fromDateInstant + "')}}" +
                "{'journals.journalActions.completedDate' : null}]}}");
        Document unwind1 = new Document("$unwind", "$journals");
        Document unwind2 = new Document("$unwind", "$journals.journalActions");
        Document projection = Document.parse("{$project: {requirementNumber: '$requirementNumber'," +
                "title: '$title'," +
                "siteName: '$siteRef.name'," +
                "journalDate: '$journals.createdDate'," +
                "isRecordActive: '$isRecordActive'," +
                "journalSubject: '$journals.journalSubject'," +
                "journalDate: '$journals.createdDate'," +
                "journalAction: '$journals.journalActions.journalAction'," +
                "requiredDate: '$journals.journalActions.requiredDate'," +
                "_id: 1 } }");

        List<Document> pipeline = new ArrayList<>();
        if (!ListUtil.isEmpty(facilityIds)) {
            Document match1 = Document.parse("{$match: { $or: [{\"" + FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}," +
                    "{\"" + PACKAGE_CHILD_LIST_FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}]}}");
            pipeline.add(match1);
        }
        pipeline.addAll(Arrays.asList(unwind1, unwind2, match2, projection));

        return aggregate(pipeline, RequirementJournalActionInfo.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo(UserProfile userProfile) {
        Query<Requirement> query = getQuery();
        query.field(WORKFLOW_STATE_FIELD).exists();
        query.field("requirementWorkflowProcess.currentOrganizationRef.id").equal(userProfile.currentNodeRef.id);
        query.or(
                query.criteria("workflowState.currentStep.workflowStepDefinition.workflowActions.name").equal(APPROVE),
                query.criteria("workflowState.currentStep.workflowStepDefinition.workflowActions.name").equal(SUBMIT)
        );
        return query.asList();
    }

    public long getOpenRequirementCountByFacilityId(String facilityId) {
        Query<Requirement> query = getQuery();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(ERequirementWorkflowStepName.CLOSED.displayText, "", null));
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.count();
    }

    public List<String> getRequirementIdsByWorkOrderId(String workOrderId) {
        Query<Requirement> query = getQuery();
        query.filter(WORK_ORDER_REF_ID, workOrderId);
        query.project(ID_FIELD, true);
        List<Requirement> requirements = query.asList();
        return requirements.stream().map(PersistedEntity::getId).collect(Collectors.toList());
    }

    public long removeAssociatedWorkOrder(String workOrderId) {
        Query<Requirement> query = getQuery();
        query.filter(WORK_ORDER_REF_ID, workOrderId);

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.unset(WORK_ORDER_REF);

        return update(query, op);
    }

    public List<Requirement> getRequirementsByTagId(String tagId) {
        Query<Requirement> query = getQuery();
        query.field(TAG_REF_LIST_ID_NAME).equal(tagId);
        return query.asList();
    }

    public List<Requirement> findBySiteDodaacAndDmlssRequirementSerial(String siteDodaac, Integer dmlssRequirementSerial) {
        Query<Requirement> query = getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssRequirementSerial").equal(dmlssRequirementSerial);
        return query.asList();
    }

    public List<Requirement> findBySiteDodaacAndDmlssRequirementNumber(String siteDodaac, String dmlssRequirementNumber) {
        Query<Requirement> query = getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssRequirementNumber").equal(dmlssRequirementNumber);
        return query.asList();
    }

    public Requirement saveTagRefList(String requirementId, List<TagRef> tagRefList) {
        Query<Requirement> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(requirementId));

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(TAG_REF_LIST_NAME, tagRefList);

        this.update(query, op);
        return this.findById(requirementId);
    }

    public int updateCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Requirement> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Requirement> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH + ".$.customFieldRef", customFieldRef);

        return update(query, op);
    }

    public int deleteCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Requirement> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Requirement> databaseOperation = getDatabaseOperation();
        databaseOperation.pull(CUSTOM_FIELD_VALUES_PATH, new BasicDBObject("customFieldRef.id", customFieldRef.getId()));

        return update(query, databaseOperation);
    }

    public int updateTagRefs(TagRef tagRef) {
        return updateArrayRefs(TAG_REF_LIST_NAME, tagRef);
    }

    public int updateSpaceRefs(SpaceRef spaceRef) {
        return updateArrayRefs(SPACE_REF_LIST, spaceRef);
    }

    public int deleteSpaceRefs(SpaceRef spaceRef) {
        return deleteArrayRefs(SPACE_REF_LIST, spaceRef);
    }

    public int updateRequestedProjectCenterFundingNodeRefs(FundingNodeRef fundingNodeRef) {
        String nodeId = fundingNodeRef.getId();

        Query<Requirement> query = getQuery();
        query.field(REQUEST_PROJECT_CENTER_ID).equal(nodeId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".$[element].funding.projectFundingNodeRef", fundingNodeRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.funding.projectFundingNodeRef.id", nodeId)));

        return update(query, operations, options);
    }

    public int updateProgrammedProjectCenterFundingNodeRefs(FundingNodeRef fundingNodeRef) {
        String nodeId = fundingNodeRef.getId();

        Query<Requirement> query = getQuery();
        query.field(PROGRAMMED_PROJECT_CENTER_ID).equal(fundingNodeRef.getId());

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".$[element].funding.projectFundingNodeRef", fundingNodeRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.funding.projectFundingNodeRef.id", nodeId)));

        return update(query, operations, options);
    }

    public int updateRequestedProjectCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<Requirement> query = getQuery();
        query.field(REQUEST_PROJECT_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".funding.projectFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateProgrammedProjectCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<Requirement> query = getQuery();
        query.field(PROGRAMMED_PROJECT_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".funding.projectFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateRequestedExpenseCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<Requirement> query = getQuery();
        query.field(REQUEST_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".funding.expenseFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateProgrammedExpenseCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<Requirement> query = getQuery();
        query.field(PROGRAMMED_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".funding.expenseFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateOrganizationRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
    
    public Requirement updateRequirementFundsActive(String requirementId, @NotNull boolean isActive) {
    	 UpdateOperations<Requirement> op = getDatabaseOperation();
         op.set("showFunding", isActive);

         return this.findOneAndUpdate(requirementId, op);
    }
    
	public Requirement saveRequestFunds(String requirementId, List<RealPropertyProjectFund> requestFundList) {
		UpdateOperations<Requirement> op = getDatabaseOperation();
	    op.set(REQUEST_FUND_LIST, requestFundList);
	        
	    return this.findOneAndUpdate(requirementId, op);
	}
	
	public Requirement saveProgrammedFunds(String requirementId, List<RealPropertyProjectFund> programmedFundList) {
		UpdateOperations<Requirement> op = getDatabaseOperation();
	    op.set(PROGRAMMED_FUND_LIST, programmedFundList);
	        
	    return this.findOneAndUpdate(requirementId, op);
	}

    public void saveRequirementAttachment(String requirementId, Attachment attachment) {
        if (StringUtil.isBlankOrNull(requirementId) || attachment == null || attachment.fileRef == null || attachment.fileRef.getId() == null) {
            throw new ValidationException("Invalid file attachment parameters");
        }

        if (attachmentAlreadyExistsInRequirement(requirementId, attachment)) {
            logger.info(String.format(
                    "Attachment fileRef %s already exists in Requirement %s, therefore no update was performed",
                    attachment.fileRef.getId(), requirementId));
        } else {
            Query<Requirement> query = getQuery();
            query.field("_id").equal(new ObjectId(requirementId));

            UpdateOperations<Requirement> updateOperations = getDatabaseOperation();
            updateOperations.push("attachments", attachment);

            findOneAndUpdate(query, updateOperations);
        }
    }

    private boolean attachmentAlreadyExistsInRequirement(String requirementId, Attachment attachment) {
        Requirement requirement = findById(requirementId);
        if (requirement == null) {
            throw new ValidationException(String.format("Requirement %s not found", requirementId));
        }

        if (!ListUtil.isEmpty(requirement.attachments)) {
            for (Attachment a : requirement.attachments) {
                if (a.fileRef != null && StringUtil.safeEquals(a.fileRef.getId(), attachment.fileRef.getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    public int updateExpenseRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateProjectRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateRequestFundExpenseRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(REQUEST_FUND_EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_EXPENSE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateRequestFundProjectRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(REQUEST_FUND_PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_PROJECT_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateCurrentOrganizationRefs(OrganizationRef organizationRef) {
        return updateRefs(CURRENT_ORGANIZATION_REF, organizationRef);
    }

    public int updateWorkflowHistoriesCurrentUserBtRefOrganizationRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(WORKFLOW_STEP_HISTORIES_ORGANIZATION_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(WORKFLOW_STEP_HISTORIES_ORGANIZATION_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_ORGANIZATION_REF_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateWorkflowStateOrganizationRef(OrganizationRef organizationRef) {
        return updateRefs(WORKFLOW_STATE_ORGANIZATION_REF, organizationRef);
    }

    public int updateWorkflowProcessOrganizationRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Requirement> query = getQuery();
        query.field(PROCESS_LEVEL_PROCESS_LIST_ORGANIZATION_REF_ID).equal(refId);

        UpdateOperations<Requirement> operations = getDatabaseOperation();
        operations.set(PROCESS_LEVEL_PROCESS_LIST_ORGANIZATION_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(PROCESS_LEVEL_ORGANIZATION_REF_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

}
