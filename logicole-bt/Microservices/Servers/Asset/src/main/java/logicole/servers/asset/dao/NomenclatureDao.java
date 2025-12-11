package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class NomenclatureDao extends BaseAssetDao<Nomenclature> {

    private static final String COLLECTION_NAME = "Nomenclature";
    private static final boolean ALLOW_DELETE = false;

    private static final String ID_FIELD = "_id";
    private static final String ASSEMBLY_CATEGORY_REF = "assemblyCategoryRef";
    private static final String ASSEMBLY_CATEGORY_ID = ASSEMBLY_CATEGORY_REF + ".id";
    private static final String CODE = "nomenclatureCode";
    private static final String IS_ACTIVE = "isActive";
    private static final String FACILITY_SUBSYSTEM_REF = "facilitySubsystemRef";
    private static final String FACILITY_SUBSYSTEM_ID = FACILITY_SUBSYSTEM_REF + ".id";
    private static final String FACILITY_SYSTEM_REF = "facilitySystemRef";
    private static final String FACILITY_SYSTEM_ID = FACILITY_SYSTEM_REF + ".id";
    private static final String NOMENCLATURE_ID = "_id";
    private static final String NOMENCLATURE_TYPE = "assetType";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String MODALITY_REF = "modalityRef";
    private static final String MODALITY_REF_ID = MODALITY_REF + ".id";
    private static final String TEXT = "nomenclatureText";
    private static final String NOMENCLATURE_CLASS_NAME_REF = "nomenclatureClassNameRef";
    private static final String NOMENCLATURE_CODE = "nomenclatureCode";
    private static final String NOMENCLATURE_TEXT = "nomenclatureText";
    private static final String LIFE_EXPECTANCY = "lifeExpectancyYearsQty";
    private static final String SPECIALTY_REFS = "specialtyRefs";
    private static final String ACCOUNTABILITY_CODE = "accountabilityCode";
    private static final String ACCOUNTABILITY_DESCRIPTION = "accountabilityDescription";
    private static final String RISK_LEVEL = "riskLevel";
    private static final String IS_MAINTENANCE_REQUIRED = "isMaintenanceRequired";
    private static final String DEVICE_DEFINITION = "deviceDefinition";
    private static final String UPDATED_DATE_TIME = "updatedDateTime";
    private static final String UPDATED_BY = "updatedBy";

    public NomenclatureDao() {
        super(Nomenclature.class, COLLECTION_NAME, NomenclatureRef.class, ALLOW_DELETE);
    }

    public List<Nomenclature> getNomenclaturesByType(String type) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(type);
        query.field(IS_ACTIVE).equal(true);

        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesByTypeAndNodes(String type, List<String> nodeIds) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(type);
        query.field(IS_ACTIVE).equal(true);
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesForAssemblyCategory(String assemblyCategoryId) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.RPE.name());
        query.field(ASSEMBLY_CATEGORY_ID).equal(assemblyCategoryId);
        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesForAssemblyCategoryByNodes(String assemblyCategoryId, List<String> nodeIds) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.RPE.name());
        query.field(ASSEMBLY_CATEGORY_ID).equal(assemblyCategoryId);
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesByCode(String code, List<String> nodeIds) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.RPE.name());
        query.field(CODE).regexMatchIgnoreCase(code);
        if (!ListUtil.isEmpty(nodeIds)) {
            query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        }
        return query.asList();
    }

    public Nomenclature findByCodeAndText(String code, String text) {
        Query<Nomenclature> query = getQuery();
        query.field(CODE).equal(code);
        query.field(TEXT).equal(text);
        return query.get();
    }

    public Nomenclature findByTextAndOrg(String text, String organizationId) {
        Query<Nomenclature> query = getQuery();
        query.field(TEXT).equal(text);
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return query.get();
    }

    public List<Nomenclature> getNomenclaturesByPattern(Pattern pattern) {
        Query<Nomenclature> query = this.getQuery();

        query.limit(10);
        query.or(
                query.criteria(CODE).regexMatchIgnoreCase(pattern.pattern()),
                query.criteria(TEXT).regexMatchIgnoreCase(pattern.pattern())
        );

        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesByIds(List<String> nomenclatureIds) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_ID).in(nomenclatureIds);
        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesBySiteRef(String siteId) {
        Query<Nomenclature> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(siteId);
        return query.asList();
    }

    public Nomenclature updateManagedByNodeRefInNomenclature(String nomenclatureId, OrganizationRef organizationRef) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_ID).equal(new ObjectId(nomenclatureId));

        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(MANAGED_BY_NODE_REF, organizationRef);

        this.update(query, op);
        return this.findById(nomenclatureId);
    }

    public List<Nomenclature> getNomenclaturesByAssemblyCategory(String assemblyCategoryId) {
        Query<Nomenclature> query = getQuery();
        query.field(ASSEMBLY_CATEGORY_ID).equal(assemblyCategoryId);
        return query.asList();
    }

    public Integer updateAssemblyCategoryRefInNomenclature(AssemblyCategoryRef assemblyCategoryRef) {
        Query<Nomenclature> query = getQuery();
        query.field(ASSEMBLY_CATEGORY_ID).equal(assemblyCategoryRef.getId());
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(ASSEMBLY_CATEGORY_REF, assemblyCategoryRef);
        return this.update(query, op);
    }

    public List<Nomenclature> getNomenclaturesByFacilitySubsystem(String facilitySubsystemId) {
        Query<Nomenclature> query = getQuery();
        query.field(FACILITY_SUBSYSTEM_ID).equal(facilitySubsystemId);
        return query.asList();
    }

    public Integer updateFacilitySubsystemRefInNomenclature(FacilitySubsystemRef facilitySubsystemRef) {
        Query<Nomenclature> query = getQuery();
        query.field(FACILITY_SUBSYSTEM_ID).equal(facilitySubsystemRef.getId());
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(FACILITY_SUBSYSTEM_REF, facilitySubsystemRef);
        return this.update(query, op);
    }

    public List<Nomenclature> getNomenclaturesByFacilitySystem(String facilitySystemId) {
        Query<Nomenclature> query = getQuery();
        query.field(FACILITY_SYSTEM_ID).equal(facilitySystemId);
        return query.asList();
    }

    public Integer updateFacilitySystemRefInNomenclature(FacilitySystemRef facilitySystemRef) {
        Query<Nomenclature> query = getQuery();
        query.field(FACILITY_SYSTEM_ID).equal(facilitySystemRef.getId());
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(FACILITY_SYSTEM_REF, facilitySystemRef);
        return this.update(query, op);
    }

    public Nomenclature updateNomenclatureDetail(Nomenclature nomenclature) {
        Query<Nomenclature> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(nomenclature.getId()));
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(NOMENCLATURE_CODE, nomenclature.nomenclatureCode);
        op.set(NOMENCLATURE_TEXT, nomenclature.nomenclatureText);
        op.set(MODALITY_REF, nomenclature.modalityRef);
        op.set(NOMENCLATURE_CLASS_NAME_REF, nomenclature.nomenclatureClassNameRef);
        op.set(LIFE_EXPECTANCY, nomenclature.lifeExpectancyYearsQty);
        op.set(SPECIALTY_REFS, nomenclature.specialtyRefs);
        op.set(ACCOUNTABILITY_CODE, nomenclature.accountabilityCode);
        op.set(ACCOUNTABILITY_DESCRIPTION, nomenclature.accountabilityDescription);
        op.set(RISK_LEVEL, nomenclature.riskLevel.toString());
        op.set(IS_MAINTENANCE_REQUIRED, nomenclature.isMaintenanceRequired);
        op.set(DEVICE_DEFINITION, nomenclature.deviceDefinition);
        op.set(DEVICE_DEFINITION, nomenclature.deviceDefinition);
        op.set(UPDATED_DATE_TIME, nomenclature.updatedDateTime);
        op.set(UPDATED_BY, nomenclature.updatedBy);

        return findOneAndUpdate(query, op);
    }

    public List<Nomenclature> getAllNomenclatures() {
        Query<Nomenclature> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.order(Sort.ascending(TEXT));
        return query.asList();
    }

    public Nomenclature getNomenclatureByCodeAndType(String code, String type) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(type);
        query.field(CODE).equal(code);
        return query.get();
    }

    public List<Nomenclature> getNomenclaturesByOrgIds(List<String> organizationIds) {
        Query<Nomenclature> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(organizationIds);
        query.field(IS_ACTIVE).equal(true);
        query.order(Sort.ascending(TEXT));
        return query.asList();
    }

    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, String organizationId) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(type);
        query.field(CODE).equal(code);
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return query.get();
    }

    public Nomenclature getNomenclatureByCodeTypeAndOrg(String code, String type, OrganizationRef currentNodeRef) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(type);
        query.field(CODE).equal(code);
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_ID).hasAnyOf(currentNodeAncestorIds);
        }
        return query.get();
    }

    public ModalityRef getModalityRefByNomenclatureId(String nomenclatureId) {
        ModalityRef ref = new ModalityRef();
        Nomenclature nomenclature = new Nomenclature();
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_ID).equal(new ObjectId(nomenclatureId));
        nomenclature = query.get();
        ref = nomenclature.modalityRef;

        return ref;
    }

    public Nomenclature setNomenclatureIsActive(String id, boolean isActive, String name) {
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(IS_ACTIVE, isActive);
        op.set(UPDATED_DATE_TIME, new Date());
        op.set(UPDATED_BY, name);
        return findOneAndUpdate(id, op);
    }

    public int updateModalityRef(ModalityRef modalityRef) {
        Query<Nomenclature> query = getQuery();
        query.field(MODALITY_REF_ID).equal(modalityRef.id);
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(MODALITY_REF, modalityRef);
        return update(query, op);
    }

    public Integer setModalityRef(List<String> ids, ModalityRef modalityRef) {
        Query<Nomenclature> query = getQueryByIds(ids);
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.name());
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(MODALITY_REF, modalityRef);
        return update(query, op);
    }

    public int deleteModalityRef(ModalityRef modalityRef) {
        Query<Nomenclature> query = getQuery();
        query.field(MODALITY_REF_ID).equal(modalityRef.id);
        UpdateOperations<Nomenclature> op = getDatabaseOperation();
        op.set(MODALITY_REF, null);
        return update(query, op);
    }

    public List<Nomenclature> getNomenclaturesWithoutModality(List<String> nodeIds) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.name());
        query.or(
                query.field(MODALITY_REF_ID).doesNotExist(),
                query.field(MODALITY_REF_ID).equal("")
        );
        query.field(IS_ACTIVE).equal(true);
        if (!ListUtil.isEmpty(nodeIds)) {
            query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        }
        query.project(ID_FIELD, true);
        query.project(NOMENCLATURE_CODE, true);
        query.project(NOMENCLATURE_CLASS_NAME_REF, true);
        query.project(NOMENCLATURE_TEXT, true);
        return query.asList();
    }

    public List<Nomenclature> getNomenclaturesByModality(String modalityId) {
        Query<Nomenclature> query = getQuery();
        query.field(NOMENCLATURE_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.name());
        query.field(MODALITY_REF_ID).equal(modalityId);
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
