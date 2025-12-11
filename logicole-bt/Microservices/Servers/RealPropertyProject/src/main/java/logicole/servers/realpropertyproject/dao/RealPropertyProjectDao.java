package logicole.servers.realpropertyproject.dao;

import com.mongodb.BasicDBObject;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.project.ProjectDashboardInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectDonate;
import logicole.common.datamodels.realpropertyproject.project.ProjectJournalActionInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectMilestoneDueInfo;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.conversions.Bson;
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

@Dependent
public class RealPropertyProjectDao extends BaseProjectDao<RealPropertyProject> {

    private static final String ID_FIELD = "_id";
    private static final String COLLECTION_NAME = "RealPropertyProject";
    private static final String CUSTOM_FIELD_VALUES_PATH = "customFieldValues";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES_PATH + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String ACTIVE = "isRecordActive";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF_LIST = "facilityRefList";
    private static final String FACILITY_REF_ELEMENT = FACILITY_REF_LIST + ".$[element]";
    private static final String FACILITY_REF_ID = FACILITY_REF_LIST + ".id";
    private static final String WORKFLOW_STATE_FIELD = "workflowState";
    private static final String WORKFLOW_STATE_CURRENT_STEP_NAME = "workflowState.currentStep.name";
    private static final String WORKFLOW_STATE_CLOSED = "Closed";
    private static final String TAG_REF_LIST_NAME = "tagRefList";
    private static final String TAG_REF_LIST_ID_NAME = TAG_REF_LIST_NAME + ".id";
    private static final String SPACE_REF_LIST = "spaceRefList";
	private static final String SPACE_REF_ELEMENT = SPACE_REF_LIST + ".$[element]";
	private static final String SPACE_REF_ID = SPACE_REF_LIST + ".id";
    private static final String ZONE_REF_LIST_NAME = "zoneRefList";
    private static final String ASSET_REF_LIST_NAME = "assetRefList";
    private static final String MANGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANGED_BY_NODE_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String ASSOCIATED_PROJECT_REF_LIST = "associatedProjectRefList";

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
    private static final String CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_EXPENSE_ORG = "changeOrdersList.$[x].changeOrderFundingList.$[y].fundingInfo.expenseFundingNodeRef.fundingSourceRefs.$[z].owningOrg";
    private static final String CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_EXPENSE_ORG_ID = "changeOrdersList.changeOrderFundingList.fundingInfo.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_PROJECT_ORG = "changeOrdersList.$[x].changeOrderFundingList.$[y].fundingInfo.projectFundingNodeRef.fundingSourceRefs.$[z].owningOrg";
    private static final String CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_PROJECT_ORG_ID = "changeOrdersList.changeOrderFundingList.fundingInfo.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String PROGRAMMED_FUND_LIST_EXPENSE_FUNDING_SOURCE_OWNING_ORG_ID = "programmedFundList.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROGRAMMED_FUND_LIST_EXPENSE_FUNDING_SOURCE_OWNING_ORG_ELEMENT = "programmedFundList.$[item].funding.expenseFundingNodeRef.fundingSourceRefs.$[].owningOrg";
    private static final String PROGRAMMED_FUND_LIST_PROJECT_FUNDING_SOURCE_OWNING_ORG_ID = "programmedFundList.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROGRAMMED_FUND_LIST_PROJECT_FUNDING_SOURCE_OWNING_ORG_ELEMENT = "programmedFundList.$[item].funding.projectFundingNodeRef.fundingSourceRefs.$[].owningOrg";

    private static final String CONTRACT_LIST_AWARD_FUND_FUNDING_EXPENSE_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG = "projectContractList.$[x].awardFundList.$[y].funding.expenseFundingNodeRef.fundingSourceRefs.$[z].owningOrg";
    private static final String CONTRACT_LIST_AWARD_FUND_FUNDING_EXPENSE_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG_ID = "projectContractList.awardFundList.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String CONTRACT_LIST_AWARD_FUND_FUNDING_PROJECT_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG = "projectContractList.$[x].awardFundList.$[y].funding.projectFundingNodeRef.fundingSourceRefs.$[z].owningOrg";
    private static final String CONTRACT_LIST_AWARD_FUND_FUNDING_PROJECT_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG_ID = "projectContractList.awardFundList.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String REQUEST_FUND_LIST_FUNDING_EXPENSE_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG = "requestFundList.$[x].funding.expenseFundingNodeRef.fundingSourceRefs.$[y].owningOrg";
    private static final String REQUEST_FUND_LIST_FUNDING_EXPENSE_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID = "requestFundList.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String REQUEST_FUND_LIST_FUNDING_PROJECT_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG = "requestFundList.$[x].funding.projectFundingNodeRef.fundingSourceRefs.$[y].owningOrg";
    private static final String REQUEST_FUND_LIST_FUNDING_PROJECT_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID = "requestFundList.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF = "workflowState.workflowStepHistories.$[element].currentUserBtRef.organizationRef";
    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID = "workflowState.workflowStepHistories.currentUserBtRef.organizationRef.id";


    public RealPropertyProjectDao() {
        super(RealPropertyProject.class, COLLECTION_NAME, RealPropertyProjectRef.class, false);
    }

    public List<RealPropertyProject> getProjectsByFacilityId(String facilityId) {
        Query<RealPropertyProject> query = getQuery();
        query.filter(FACILITY_REF_ID, facilityId);
        return query.asList();
    }

    public List<RealPropertyProject> getProjectsByRoomIds(List<String> roomIds, String managedByNodeId) {
        Query<RealPropertyProject> query = getQuery();
        query.field(SPACE_REF_ID).in(roomIds);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.asList();
    }

    public long countProjectsInSpace(String spaceId, String spaceIdentifier, String managedByNodeId) {
        Query<RealPropertyProject> query = getQuery();
        query.filter(SPACE_REF_ID, spaceId);
        query.filter("spaceRefList.identifier", spaceIdentifier);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.count();
    }

    public List<RealPropertyProject> getProjectsByRequirmentId(String requirementId) {
        Query<RealPropertyProject> query = getQuery();
        query.filter("requirementRefList.id", requirementId);
        return query.asList();
    }


    public List<RealPropertyProject> getProjectsByFacilityIds(String projectId, List<String> facilityIds) {
        Query<RealPropertyProject> query = getQuery();
        query.field("facilityRefList.id").hasAnyOf(facilityIds);
        query.field(ACTIVE).equal(true);
        query.field("_id").notEqual(new ObjectId(projectId));
        return query.asList();
    }

    public ProjectDashboardInfo getProjectDashboardStats(List<String> facilityIds, Date fromDate) {
        ProjectDashboardInfo projectDashboardInfo = new ProjectDashboardInfo();
        projectDashboardInfo.projectActionRequiredDue = 0;
        projectDashboardInfo.projectProjectedMilestoneDue = 0;

        Query<RealPropertyProject> query = getQuery();

        query.field("milestoneList.projectedCompletionDate").lessThanOrEqual(new Date());
        query.field("milestoneList.projectedCompletionDate").greaterThan(fromDate);
        query.field("milestoneList.actualCompletionDate").equal(null);
        if (!ListUtil.isEmpty(facilityIds)) {
            query.field(FACILITY_REF_ID).in(facilityIds);
        }
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(WORKFLOW_STATE_CLOSED, "", null));
        projectDashboardInfo.projectProjectedMilestoneDue =  query.count();

        Instant fromDateInstant;
        fromDateInstant = fromDate.toInstant();
        Document match2 = Document.parse("{$match: { $and: [{'journals.journalActions.requiredDate' : {$lte : new Date()}}," +
                "{'journals.journalActions.requiredDate' : {$gt : ISODate('" + fromDateInstant + "')}}" +
                "{'journals.journalActions.completedDate' : null} {'" + WORKFLOW_STATE_CURRENT_STEP_NAME + "': {$exists: true, $nin: ['" + WORKFLOW_STATE_CLOSED + "', '', null]}}]}}");
        Document unwind1 = new Document("$unwind", "$journals");
        Document unwind2 = new Document("$unwind", "$journals.journalActions");
        Document group = Document.parse("{$group: {_id: null, projectActionRequiredDue: {$sum: 1 }}}");

        List<Document> pipeline = new ArrayList<>();
        if (!ListUtil.isEmpty(facilityIds)) {
            Document match1 = Document.parse("{$match: {\"" + FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}}");
            pipeline.add(match1);
        }
        pipeline.addAll(Arrays.asList(unwind1, unwind2, match2, group));

        AggregateIterable<ProjectDashboardInfo> results = mongoDbCollection.aggregate(pipeline, ProjectDashboardInfo.class);
        Iterator<ProjectDashboardInfo> iter = results.iterator();

        if (iter.hasNext()) {
            ProjectDashboardInfo result = iter.next();
            projectDashboardInfo.projectActionRequiredDue = result.projectActionRequiredDue;
        }

        return projectDashboardInfo;
    }

    public List<ProjectJournalActionInfo> getProjectsByJournalActionInfo(List<String> facilityIds, Date fromDate) {
            Instant fromDateInstant;
            fromDateInstant = fromDate.toInstant();
            Document match2 = Document.parse("{$match: { $and: [{'journals.journalActions.requiredDate' : {$lte : new Date()}}," +
                    "{'journals.journalActions.requiredDate' : {$gt : ISODate('" + fromDateInstant + "')}}," +
                    "{'journals.journalActions.completedDate' : null}, {'" + WORKFLOW_STATE_CURRENT_STEP_NAME + "': {$exists: true, $nin: ['" + WORKFLOW_STATE_CLOSED + "', '', null]}}]}}");
            Document unwind1 = new Document("$unwind", "$journals");
            Document unwind2 = new Document("$unwind", "$journals.journalActions");
            Document projection = Document.parse("{$project: {projectNumber: '$projectNumber'," +
                    "title: '$title'," +
                    "siteRef: '$siteRef'," +
                    "milestoneList: '$milestoneList'," +
                    "journalSubject: '$journals.journalSubject'," +
                    "journalDate: '$journals.createdDate'," +
                    "actionRequired: '$journals.journalActions.journalAction'," +
                    "actionRequiredDate: '$journals.journalActions.requiredDate'," +
                    "constructionFiscalYear: '$projectClassification.workFiscalYear'," +
                    "projectStatus: '$workflowState.currentStep.name'," +
                    "_id: 1 } }");


        List<Document> pipeline = new ArrayList<>();
        if (!ListUtil.isEmpty(facilityIds)) {
            Document match1 = Document.parse("{$match: {\"" + FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}}");
            pipeline.add(match1);
        }
        pipeline.addAll(Arrays.asList(unwind1, unwind2, match2, projection));

        return aggregate(pipeline, ProjectJournalActionInfo.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo(List<String> facilityIds, Date fromDate) {
        Instant fromDateInstant;
        fromDateInstant = fromDate.toInstant();
        Document match2 = Document.parse("{$match: { $and: [{'milestoneList.projectedCompletionDate' : {$lte : new Date()}}," +
                "{'milestoneList.projectedCompletionDate' : {$gt : ISODate('" + fromDateInstant + "')}}," +
                "{'milestoneList.actualCompletionDate' : null}, {'" + WORKFLOW_STATE_CURRENT_STEP_NAME + "': {$exists: true, $nin: ['" + WORKFLOW_STATE_CLOSED + "', '', null]}}]}}");
        Document unwind1 = new Document("$unwind", "$milestoneList");
        Document projection = Document.parse("{$project: {projectNumber: '$projectNumber'," +
                "title: '$title'," +
                "siteName: '$siteRef.name'," +
                "milestoneRef: '$milestoneList.milestoneRef'," +
                "startDate: '$milestoneList.startDate'," +
                "isRecordActive: '$isRecordActive'," +
                "projectedCompletionDate: '$milestoneList.projectedCompletionDate'," +
                "percentComplete: '$milestoneList.percentComplete'," +
                "actualCompletionDate: '$milestoneList.actualCompletionDate'," +
                "constructionFiscalYear: '$projectClassification.workFiscalYear'," +
                "_id: 1 } }");

        List<Document> pipeline = new ArrayList<>();
        if (!ListUtil.isEmpty(facilityIds)) {
            Document match1 = Document.parse("{$match: {\"" + FACILITY_REF_ID + "\": {$in: [\"" + String.join("\",\"", facilityIds) + "\"]}}}");
            pipeline.add(match1);
        }
        pipeline.addAll(Arrays.asList(unwind1, match2, projection));

        return aggregate(pipeline, ProjectMilestoneDueInfo.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<RealPropertyProject> recordsWithCustomFieldValues = getProjectRecordsByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public List<RealPropertyProject> getProjectRecordsByCustomFieldId(String customFieldId) {
        Query<RealPropertyProject> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public RealPropertyProject saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<RealPropertyProject> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        this.update(query, op);
        return this.findById(id);
    }

    public int updateCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH + ".$.customFieldRef", customFieldRef);

        return update(query, op);
    }

    public int deleteCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<RealPropertyProject> databaseOperation = getDatabaseOperation();
        databaseOperation.pull(CUSTOM_FIELD_VALUES_PATH, new BasicDBObject("customFieldRef.id", customFieldRef.getId()));

        return update(query, databaseOperation);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityRef.getId());

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(FACILITY_REF_ELEMENT, facilityRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(
                Collections.singletonList(Filters.eq("element.id", facilityRef.getId())));

        return this.update(query, operations, options);
    }

    public int updateSpaceRefs(SpaceRef spaceRef) {
        return updateArrayRefs(SPACE_REF_LIST, spaceRef);
    }

    public int deleteSpaceRefs(SpaceRef spaceRef) {
        return deleteArrayRefs(SPACE_REF_LIST, spaceRef);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public RealPropertyProject updateProjectDonate(String id, ProjectDonate projectDonate) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
        op.set("projectDonate", projectDonate);
        this.update(query, op);
        return this.findById(id);
    }

    public List<RealPropertyProject> getProjectsByRequirement(Requirement requirement) {
        Query<RealPropertyProject> query = getQuery();
        query.filter("requirementRefList.id", requirement.getId());
        return query.asList();
    }

    public int updateProjectsActive(List<String> ids, boolean isActive) {
        Query<RealPropertyProject> query = getQueryByIds(ids);

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.set(ACTIVE, isActive);

        return update(query, ops);
    }

    public RealPropertyProject addRequirementRef(String id, RequirementRef requirementRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.push("requirementRefList", requirementRef);

        return findOneAndUpdate(query, ops);
    }

    public RealPropertyProject addWorkOrderRef(String id, WorkOrderRef workOrderRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.push("workOrderRefList", workOrderRef);

        return findOneAndUpdate(query, ops);
    }

    public RealPropertyProject addAssociatedProjectRef(String projectId,
                                                       RealPropertyProjectRef projectRef) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(projectId));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.push("associatedProjectRefList", projectRef);

        return findOneAndUpdate(query, ops);
    }

    public RealPropertyProject updateProjectActive(String id, boolean isActive) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.set("isRecordActive", isActive);

        return findOneAndUpdate(query, ops);
    }

    public RealPropertyProject cancelLegacyProject(String id, Date cancelDate) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.set("projectCancelDate", cancelDate);
        ops.unset("projectCompleteDate");

        return findOneAndUpdate(query, ops);
    }
    
    public RealPropertyProject completeLegacyProject(String id, Date completeDate) {
        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RealPropertyProject> ops = getDatabaseOperation();
        ops.set("projectCompleteDate", completeDate);
        ops.unset("projectCancelDate");

        return findOneAndUpdate(query, ops);
    }

    public long updateProjectsActiveByFacilityIds(List<String> facilityIds) {
        Query<RealPropertyProject> query = getQuery();
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.field(ACTIVE).equal(false);

        UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
        op.set(ACTIVE, true);

        return update(query, op);
    }

    public long getProjectStatusCountByFacilityId(String facilityId, Boolean isActive) {
        Query<RealPropertyProject> query = getQuery();
        query.field(ACTIVE).equal(isActive);
        query.filter(FACILITY_REF_ID, facilityId);
        return query.count();
    }

    public long getActiveProjectCountByAssetId(String assetId) {
        Query<RealPropertyProject> query = getQuery();
        query.field("assetRefList.id").equal(assetId);
        query.field(ACTIVE).equal(true);
        return query.count();
    }

    public List<RealPropertyProject> getProjectsByAssetId(String assetId) {
        Query<RealPropertyProject> query = getQuery();
        query.field("assetRefList.id").equal(assetId);
        query.field(ACTIVE).equal(true);
        return query.asList();
    }
    
    public long getOpenProjectCountByFacilityId(String facilityId) {
        Query<RealPropertyProject> query = getQuery();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).exists();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(WORKFLOW_STATE_CLOSED, "", null));
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.count();
    }

    public List<RealPropertyProject> getProjectsByTagId(String tagId) {
        Query<RealPropertyProject> query = getQuery();
        query.field(TAG_REF_LIST_ID_NAME).equal(tagId);
        return query.asList();
    }

    public List<RealPropertyProject> findBySiteDodaacAndDmlssProjectSerial(String siteDodaac, Integer dmlssProjectSerial) {
        Query<RealPropertyProject> query = getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssProjectSerial").equal(dmlssProjectSerial);
        return query.asList();
    }

    public int updateAssetRefs(AssetRef assetRef) {
        return updateArrayRefs(ASSET_REF_LIST_NAME, assetRef);
    }

    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        return updateRefs(MANGED_BY_NODE_REF, organizationRef);
    }

    public int updateRealPropertyProjectRefs(RealPropertyProjectRef realPropertyProjectRef) {
        return updateArrayRefs(ASSOCIATED_PROJECT_REF_LIST, realPropertyProjectRef);
    }

    public int updateTagRefs(TagRef tagRef) {
        return updateArrayRefs(TAG_REF_LIST_NAME, tagRef);
    }

    public int updateZoneRefs(ZoneRef zoneRef) {
        return updateArrayRefs(ZONE_REF_LIST_NAME, zoneRef);
    }

    public int updateRequestedProjectCenterFundingNodeRefs(FundingNodeRef fundingNodeRef) {
        String nodeId = fundingNodeRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(REQUEST_PROJECT_CENTER_ID).equal(nodeId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".$[element].funding.projectFundingNodeRef", fundingNodeRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.funding.projectFundingNodeRef.id", nodeId)));

        return update(query, operations, options);
    }

    public int updateProgrammedProjectCenterFundingNodeRefs(FundingNodeRef fundingNodeRef) {
        String nodeId = fundingNodeRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(PROGRAMMED_PROJECT_CENTER_ID).equal(fundingNodeRef.getId());

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".$[element].funding.projectFundingNodeRef", fundingNodeRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.funding.projectFundingNodeRef.id", nodeId)));

        return update(query, operations, options);
    }

    public int updateRequestedProjectCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(REQUEST_PROJECT_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".$[parentElement].funding.projectFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        Bson arrayFilters = Filters.and(Filters.exists("parentElement.funding.projectFundingNodeRef"), Filters.eq("element.id", refId));
        options.arrayFilters(Collections.singletonList(arrayFilters));

        return this.update(query, operations, options);
    }

    public int updateProgrammedProjectCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(PROGRAMMED_PROJECT_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".funding.projectFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateRequestedExpenseCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(REQUEST_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST + ".funding.expenseFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateProgrammedExpenseCenterFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        String refId = fundingSourceRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(PROGRAMMED_EXPENSE_CENTER_ID_FUNDING_SOURCE_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST + ".funding.expenseFundingNodeRef.fundingSourceRefs.$[element]", fundingSourceRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.id", refId)));

        return this.update(query, operations, options);
    }

    public List<String> getContactIdsForAssignmentPocNames(List<String> pocNames) {
        String matchCsv = String.format("'%s'", String.join("','", pocNames));
        Document match1 = Document.parse("{$match: {'_metadata.isDeleted': {$in: [null, false]}}}");
        Document project = Document.parse("" +
                "{" +
                "   $project: {" +
                "       assignList: {" +
                "           businessContact: {" +
                "               $map: {" +
                "                   'input': '$assignList'," +
                "                   'as': 'assign'," +
                "                   'in': {" +
                "                       contact: {" +
                "                          fullName: {$concat: ['$$assign.businessContact.contact.firstName', ' ', '$$assign.businessContact.contact.lastName']}," +
                "                          contactId: '$$assign.businessContact.contact.contactId'" +
                "                       }" +
                "                   }" +
                "               }" +
                "           }" +
                "       }" +
                "   }" +
                "}");

        Document match2 = Document.parse(String.format("{$match: {'assignList.businessContact.contact.fullName': {$in: [%s]}}}", matchCsv));

        Document unwind1 = Document.parse("{$unwind: '$assignList'}");
        Document unwind2 = Document.parse("{$unwind: '$assignList.businessContact'}");
        Document unwind3 = Document.parse("{$unwind: '$assignList.businessContact.contact'}");
        Document replaceRoot = Document.parse("{$replaceRoot: {newRoot: '$assignList.businessContact.contact'}}");
        Document match3 = Document.parse(String.format("{$match: {'fullName': {$in: [%s]}}}", matchCsv));
        Document group = Document.parse("{$group: {_id: '$contactId'}}");

        List<Document> pipeline = new ArrayList<>(Arrays.asList(match1, project, match2, unwind1, unwind2, unwind3, replaceRoot, match3, group));
        List<String> ids = new ArrayList<>();

        aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>())
                .forEach(aggregationDoc -> {
                    ids.add(aggregationDoc.get("_id", String.class));
                });

        return ids;
    }

    public boolean isContactInProject(String contactId) {
        Query<RealPropertyProject> query = getQuery();
        query.or(
                query.criteria("businessContactList.contact.contactId").equal(contactId),
                query.criteria("assignList.businessContact.contact.contactId").equal(contactId)
        );
        if (query.count() > 0){return true;} else {return false;}
    }

    public void saveProjectAttachment(String projectId, Attachment attachment) {
        if (StringUtil.isBlankOrNull(projectId) || attachment == null || attachment.fileRef == null || attachment.fileRef.getId() == null) {
            throw new ValidationException("Invalid file attachment parameters");
        }

        Query<RealPropertyProject> query = getQuery();
        query.field("_id").equal(new ObjectId(projectId));
        UpdateOperations<RealPropertyProject> updateOperations = getDatabaseOperation();

        RealPropertyProject project = findById(projectId);

        if (attachmentAlreadyExistsInProject(projectId, attachment, project)) {
            updateOperations.set("attachments", project.attachments);
        } else {
            updateOperations.push("attachments", attachment);
        }
        findOneAndUpdate(query, updateOperations);

    }

    private boolean attachmentAlreadyExistsInProject(String projectId, Attachment attachment, RealPropertyProject project) {
        if (project == null) {
            throw new ValidationException(String.format("Project %s not found", projectId));
        }

        if (!ListUtil.isEmpty(project.attachments)) {
            for (Attachment a : project.attachments) {
                if (a.fileRef != null && StringUtil.safeEquals(a.fileRef.getId(), attachment.fileRef.getId())) {
                	a.category = attachment.category;
                	a.description = attachment.description;
                	a.section = attachment.section;
                    return true;
                }
            }
        }
        return false;
    }

    public RealPropertyProject saveRequestFunds(String projectId, List<RealPropertyProjectFund> requestFundList) {
		UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
	    op.set(REQUEST_FUND_LIST, requestFundList);
	        
	    return this.findOneAndUpdate(projectId, op);
	}
	
	public RealPropertyProject saveProgrammedFunds(String projectId, List<RealPropertyProjectFund> programmedFundList) {
		UpdateOperations<RealPropertyProject> op = getDatabaseOperation();
	    op.set(PROGRAMMED_FUND_LIST, programmedFundList);
	        
	    return this.findOneAndUpdate(projectId, op);
	}

	public int updateProgrammedFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(PROGRAMMED_FUND_LIST_EXPENSE_FUNDING_SOURCE_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST_EXPENSE_FUNDING_SOURCE_OWNING_ORG_ELEMENT, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("item.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateProgrammedFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(PROGRAMMED_FUND_LIST_PROJECT_FUNDING_SOURCE_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(PROGRAMMED_FUND_LIST_PROJECT_FUNDING_SOURCE_OWNING_ORG_ELEMENT, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("item.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateChangeOrderListChangeOrderExpenseOrganizationRefs(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_EXPENSE_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_EXPENSE_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options = options.arrayFilters(setChangeOrderListFilterValues("expenseFundingNodeRef", refId));

        return this.update(query, operations, options);
    }

    public int updateChangeOrderListChangeOrderProjectOrganizationRefs(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_PROJECT_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(CHANGE_ORDER_LIST_CHANGE_ORDER_FUNDING_OWNING_PROJECT_ORG, organizationRef);
        UpdateOptions options = new UpdateOptions();


        options = options.arrayFilters(setChangeOrderListFilterValues("projectFundingNodeRef",refId));


        return this.update(query, operations, options);
    }

    public int projectContractListAwardFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(CONTRACT_LIST_AWARD_FUND_FUNDING_EXPENSE_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(CONTRACT_LIST_AWARD_FUND_FUNDING_EXPENSE_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options = options.arrayFilters(setContractListFilterValues("expenseFundingNodeRef", refId));

        return this.update(query, operations, options);
    }

    public int projectContractListAwardFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(CONTRACT_LIST_AWARD_FUND_FUNDING_PROJECT_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(CONTRACT_LIST_AWARD_FUND_FUNDING_PROJECT_FUNDING_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options = options.arrayFilters(setContractListFilterValues("projectFundingNodeRef", refId));

        return this.update(query, operations, options);
    }

    public int updateRequestFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(REQUEST_FUND_LIST_FUNDING_EXPENSE_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST_FUNDING_EXPENSE_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options = options.arrayFilters(setRequestFundListFilterValues("expenseFundingNodeRef", refId));

        return this.update(query, operations, options);
    }


    public int updateRequestFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(REQUEST_FUND_LIST_FUNDING_PROJECT_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(REQUEST_FUND_LIST_FUNDING_PROJECT_FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options = options.arrayFilters(setRequestFundListFilterValues("projectFundingNodeRef", refId));

        return this.update(query, operations, options);
    }

    public int updateWorkflowStateWorkflowStepHistoriesCurrentUserBtRefOrganizationRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field(WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID).equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set(WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.currentUserBtRef.organizationRef.id", refId)));

        return this.update(query, operations, options);
    }

    public int updateWorkflowStateOrganizationRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<RealPropertyProject> query = getQuery();
        query.field("workflowState.organizationRef.id").equal(refId);

        UpdateOperations<RealPropertyProject> operations = getDatabaseOperation();
        operations.set("workflowState.organizationRef", organizationRef);

        return this.update(query, operations);
    }


    private List<Bson> setChangeOrderListFilterValues(String subLocation, String id) {
        String location = String.format("y.fundingInfo.%s.fundingSourceRefs", subLocation);
        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.exists( "x.changeOrderFundingList"));
        filters.add(Filters.exists(location));
        filters.add(Filters.eq( "z.owningOrg.id", id));
        return filters;
    }

    private List<Bson> setContractListFilterValues (String subLocation, String id) {
        String location = String.format("y.funding.%s.fundingSourceRefs", subLocation);
        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.exists( "x.awardFundList"));
        filters.add(Filters.exists(location));
        filters.add(Filters.eq( "z.owningOrg.id", id));
        return filters;
    }

    private List<Bson> setRequestFundListFilterValues (String subLocation, String id) {
        String location = String.format("x.funding.%s.fundingSourceRefs", subLocation);
        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.exists(location));
        filters.add(Filters.eq( "y.owningOrg.id", id));
        return filters;
    }



}
