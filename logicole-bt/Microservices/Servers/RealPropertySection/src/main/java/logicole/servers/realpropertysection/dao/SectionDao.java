package logicole.servers.realpropertysection.dao;

import com.mongodb.BasicDBObject;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.realpropertysection.SectionDashboardInfo;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;

@Dependent
public class SectionDao extends BaseSectionDao<Section> {
    private static final String ASSET_REF = "assetRef";
    private static final String COLLECTION_NAME = "Section";
    private static final String IS_ACTIVE = "isRecordActive";
    private static final String NAME = "sectionName";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String FLOOR_REF_ID = "floorRef.id";
    private static final String ID_FIELD = "_id";
    private static final String IS_LINKED_TO_SMS = "isLinkedToSMS";
    private static final String CUSTOM_FIELD_VALUES_PATH = "customFieldValues";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES_PATH + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String TAG_REF_LIST_NAME = "tagRefList";
    private static final String TAG_REF_LIST_ID_NAME = TAG_REF_LIST_NAME + ".id";

    private static final String MANAGED_BY_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";

    private static final String NOMENCLATURE_MANAGED_BY_NODE_REF = "assetRefList.$[element].nomenclatureRef.managedByNodeRef";
    private static final String NOMENCLATURE_MANAGED_BY_NODE_REF_ID = "assetRefList.nomenclatureRef.managedByNodeRef.id";

    public SectionDao() {
        super(Section.class, COLLECTION_NAME, SectionRef.class, false);
    }

    public List<Section> findByNameAndFacility(String name, FacilityRef facilityRef) {
        Query<Section> query = getQuery();
        query.or(query.field(IS_ACTIVE).equal(true), query.field(IS_ACTIVE).equal(null));
        query.field(NAME).equalIgnoreCase(name);
        if (facilityRef != null && !StringUtil.isEmptyOrNull(facilityRef.id)) {
            query.field(FACILITY_REF_ID).equal(facilityRef.id);
        }
        return query.asList();
    }

    public List<Section> getSectionsByFacilityIds(List<String> facilityIds, String activeStatus) {
        Query<Section> query = getQuery();
        query.criteria(FACILITY_REF_ID).in(facilityIds);
        if ("ACTIVE".equals(activeStatus)) {
            query.criteria(IS_ACTIVE).equal(true);
        }
        if ("INACTIVE".equals(activeStatus)) {
            query.criteria(IS_ACTIVE).equal(false);
        }
        return query.asList();
    }

    public List<Section> getSectionsByFloorIds(List<String> floorIds) {
        Query<Section> query = getQuery();
        query.criteria(FLOOR_REF_ID).in(floorIds);
        return query.asList();
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<Section> recordsWithCustomFieldValues = getSectionRecordsByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public List<Section> getSectionRecordsByCustomFieldId(String customFieldId) {
        Query<Section> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public Section saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<Section> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Section> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return this.findOneAndUpdate(query, op);
    }

    public Section saveCustomFieldRefList(String sectionId, List<CustomFieldValue> customFieldValues) {
        Query<Section> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(sectionId));

        UpdateOperations<Section> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return this.findOneAndUpdate(query, op);
    }

    public int updateSectionsActive(List<String> ids, boolean isActive) {
        Query<Section> query = getQueryByIds(ids);

        UpdateOperations<Section> ops = getDatabaseOperation();
        ops.set(IS_ACTIVE, isActive);

        return update(query, ops);
    }

    public Section setSectionActive(String id, boolean status) {
        Query<Section> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Section> op = getDatabaseOperation();
        op.set(IS_ACTIVE, status);

        return this.findOneAndUpdate(query, op);
    }

    public long setSectionsActiveByFacilityIds(List<String> facilityIds) {
        Query<Section> query = getQuery();
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.field(IS_ACTIVE).equal(false);

        UpdateOperations<Section> op = getDatabaseOperation();
        op.set(IS_ACTIVE, true);

        return update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public List<Section> getMatchingSections(String facilityId, String systemId, String subsystemId,
                                             String assemblyCategoryId, String componentSubtypeId) {
        Query<Section> query = getQuery();
        query.criteria("facilityRef.id").equal(facilityId);
        query.criteria("systemRef.id").equal(systemId);
        query.criteria("subsystemRef.id").equal(subsystemId);
        query.criteria("assemblyCategoryRef.id").equal(assemblyCategoryId);
        query.criteria("componentSubtypeRef.id").equal(componentSubtypeId);
        return query.asList();
    }

    public SectionDashboardInfo getSectionDashboardStats(String managedByNodeId) {
        SectionDashboardInfo sectionDashboardInfo = new SectionDashboardInfo();
        sectionDashboardInfo.activeSections = 0;
        sectionDashboardInfo.sectionsLinkedToBuilder = 0;
        sectionDashboardInfo.sectionsNotLinkedToBuilder = 0;

        Query<Section> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).contains(managedByNodeId);
        }
        sectionDashboardInfo.activeSections = ((Number) query.count()).intValue();

        query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(IS_LINKED_TO_SMS).equal(true);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).contains(managedByNodeId);
        }
        sectionDashboardInfo.sectionsLinkedToBuilder = ((Number) query.count()).intValue();

        query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(IS_LINKED_TO_SMS).equal(false);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).contains(managedByNodeId);
        }
        sectionDashboardInfo.sectionsNotLinkedToBuilder = ((Number) query.count()).intValue();

        return sectionDashboardInfo;
    }

    public List<Section> getSectionsByAssetIds(List<String> assetIds) {
        Query<Section> query = getQuery();
        query.criteria("assetRefList.id").in(assetIds);
        return query.asList();
    }

    public long getSectionStatusCountByFacilityId(String facilityId, Boolean isActive) {
        Query<Section> query = getQuery();
        query.field(IS_ACTIVE).equal(isActive);
        query.field(FACILITY_REF_ID).equal(facilityId);
        return query.count();
    }

    public long getActiveSectionCountByAssetId(String assetId) {
        Query<Section> query = getQuery();
        query.criteria("assetRefList.id").equal(assetId);
        query.field(IS_ACTIVE).equal(true);
        return query.count();
    }
    
    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateAssetRefListNomenclatureRefOrgRef(OrganizationRef organizationRef) {
        String orgId = organizationRef.getId();

        Query<Section> query = getQuery();
        query.field(NOMENCLATURE_MANAGED_BY_NODE_REF_ID).equal(orgId);

        UpdateOperations<Section> operations = getDatabaseOperation();
        operations.set(NOMENCLATURE_MANAGED_BY_NODE_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.nomenclatureRef.managedByNodeRef.id", orgId)));

        return update(query, operations, options);

    }

    public int updateCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Section> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Section> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH + ".$.customFieldRef", customFieldRef);

        return update(query, op);
    }

    public int deleteCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Section> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Section> databaseOperation = getDatabaseOperation();
        databaseOperation.pull(CUSTOM_FIELD_VALUES_PATH, new BasicDBObject("customFieldRef.id", customFieldRef.getId()));

        return update(query, databaseOperation);
    }
    
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef managedBy) {
   	 	Query<Section> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        UpdateOperations<Section> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(MANAGED_BY_NODE_REF, managedBy);
        return update(query, organizationRefOps);
   }

    public List<Section> getSectionsByTagId(String tagId) {
        Query<Section> query = getQuery();
        query.field(TAG_REF_LIST_ID_NAME).equal(tagId);
        return query.asList();
    }

    public int updateTagRefs(TagRef tagRef) {
        return updateArrayRefs(TAG_REF_LIST_NAME, tagRef);
    }
}
