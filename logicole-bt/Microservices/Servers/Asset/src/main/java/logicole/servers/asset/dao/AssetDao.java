package logicole.servers.asset.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.AdditionalInformation;
import logicole.common.datamodels.asset.management.AssemblyInformation;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetProductInformation;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetWarrantyInfo;
import logicole.common.datamodels.asset.management.AuditInformation;
import logicole.common.datamodels.asset.management.ConditionInformation;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.EAssetWarrantyType;
import logicole.common.datamodels.asset.management.EQaQcInspectionMethod;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.asset.management.Features;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.asset.management.MaintenanceContractInformation;
import logicole.common.datamodels.asset.management.PrimeComponent;
import logicole.common.datamodels.asset.management.RealPropertyAsset;
import logicole.common.datamodels.asset.management.ReferenceDocument;
import logicole.common.datamodels.asset.management.Specification;
import logicole.common.datamodels.asset.management.Warranty;
import logicole.common.datamodels.general.EActiveStatus;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.order.order.OrderItem;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Capacity;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Dependent
public class AssetDao extends BaseAssetDao<Asset> {
    @Inject
    private StringUtil stringUtil;

    private static final String COLLECTION_NAME = "Asset";
    private static final boolean ALLOW_DELETE = false;
    private static final String ID_FIELD = "_id";
    private static final String ACQUISITION_PATH = "acquisitionInformation";
    private static final String ACQUISITION_REPLACEMENT_COST_PATH = ACQUISITION_PATH + ".replacementCost";
    private static final String ACQUISITION_COST_PATH = ACQUISITION_PATH + ".acquisitionCost";
    private static final String ADDITIONAL_PATH = "additionalInformation";
    private static final String AUDIT_PATH = "auditInformation";
    private static final String QA_INSPECTION_METHOD = ADDITIONAL_PATH + ".qaInspectionMethod";
    private static final String QC_INSPECTION_METHOD = ADDITIONAL_PATH + ".qcInspectionMethod";
    private static final String RISK_FACTOR_PATH = ADDITIONAL_PATH + ".riskFactor";
    private static final String AUDIT_BY_PATH = AUDIT_PATH + ".validation.validator";
    private static final String AUDIT_DATE_PATH = AUDIT_PATH + ".validation.validationDate";
    private static final String CONDITION_PATH = "conditionInformation";
    private static final String CONDITION_INSTALL_DATE_PATH = CONDITION_PATH + ".installDate";
    private static final String CONDITION_LIFE_EXPECTANCY_PATH = CONDITION_PATH + ".lifeExpectancyInYears";
    private static final String CONDITION_ASSESSMENT_REQUIRED_PATH = CONDITION_PATH + ".isAssessmentRequired";
    private static final String CONDITION_ASSESSMENTS_PATH = CONDITION_PATH + ".assessments";
    private static final String CUSTOM_FIELD_VALUES_PATH = "customFieldValues";
    private static final String FEATURES_PATH = "features";
    private static final String HAZARDS_PATH = FEATURES_PATH + ".hazards";
    private static final String FEATURES_CAPACITIES_PATH = FEATURES_PATH + ".capacity";
    private static final String SPECIFICATIONS_PATH = FEATURES_PATH + ".specifications";
    private static final String IDENTIFICATION_PATH = "identification";
    private static final String REAL_PROPERTY_ASSET_PATH = "realPropertyAsset";
    private static final String REAL_PROPERTY_ASSET_MANUFACTURER_NAME_PATH = "realPropertyAsset.manufacturerBusinessContactRef";
    private static final String REAL_PROPERTY_ASSET_MANUFACTURER_SERIAL_NUMBER_PATH = "realPropertyAsset.serialNumber";
    private static final String REAL_PROPERTY_ASSET_MODEL_NUMBER_PATH = "realPropertyAsset.modelNumber";
    private static final String REAL_PROPERTY_ASSET_CATALOG_NUMBER_PATH = "realPropertyAsset.catalogNumber";
    private static final String ASSEMBLY_ENGINEERING_RPE_ID_PATH = "realPropertyAsset.rpssEngineeringId";
    private static final String BARCODE_PATH = IDENTIFICATION_PATH + ".barcode";
    private static final String LOCATION_PATH = "locationInformation";
    private static final String INSTALLATION_REF = LOCATION_PATH + ".installationRef";
    private static final String INSTALLATION_REF_ID = INSTALLATION_REF + ".id";
    private static final String INSTALLATION_SITE_REF = LOCATION_PATH + ".installationSiteRef";
    private static final String INSTALLATION_SITE_REF_ID = INSTALLATION_SITE_REF + ".id";
    private static final String SPACE_REF_PATH = LOCATION_PATH + ".spaceRef";
    private static final String OTHER_LOCATION_PATH = LOCATION_PATH + ".otherLocation";
    private static final String ASSET_PRODUCT_PATH = "assetProduct";
    private static final String ASSET_PRODUCT_CAPACITIES_PATH = ASSET_PRODUCT_PATH + ".capacity";
    private static final String MAINTENANCE_CONTRACT_PATH = "maintenanceContractInformation";
    private static final String MAINTENANCE_CONTRACT_NUMBER_PATH = MAINTENANCE_CONTRACT_PATH + ".contractNumber";
    private static final String MAINTENANCE_CONTRACTOR_PATH = MAINTENANCE_CONTRACT_PATH + ".contractorPoc";
    private static final String MAINTENANCE_CONTRACT_START_DATE_PATH = MAINTENANCE_CONTRACT_PATH + ".startDate";
    private static final String MAINTENANCE_CONTRACT_TITLE_PATH = MAINTENANCE_CONTRACT_PATH + ".contractTitle";
    private static final String MAINTENANCE_CONTRACT_END_DATE_PATH = MAINTENANCE_CONTRACT_PATH + ".endDate";
    private static final String MAINTENANCE_INFORMATION_PATH = "maintenanceInformation";
    private static final String MAINTENANCE_PM = MAINTENANCE_INFORMATION_PATH + ".isMaintenancePerformedOnParentAsset";
    private static final String ACTIVE = "isActive";
    private static final String ASSEMBLY_CATEGORY_REF = "assemblyCategoryRef";
    private static final String ASSEMBLY_CATEGORY_ID = ASSEMBLY_CATEGORY_REF + ".id";
    private static final String IDENTIFIER = "identifier";
    private static final String PARENT_ASSET_REF = "parentAssetRef";
    private static final String PARENT_ASSET_REF_ID = PARENT_ASSET_REF + ".id";
    private static final String ASSET_TYPE = "assetType";
    private static final String ASSET_GROUP_REF = "assetGroupRef";
    private static final String ASSET_GROUP_ID = ASSET_GROUP_REF + ".id";
    private static final String FACILITY_ID = LOCATION_PATH + ".facilityRef.id";
    private static final String NOMENCLATURE_REF = "nomenclatureRef";
    private static final String REAL_PROPERTY_EQUIPMENT_SPARE = "realPropertyEquipmentSpare";
    private static final String FACILITY_SUBSYSTEM_REF = "facilitySubsystemRef";
    private static final String FACILITY_SYSTEM_REF = "facilitySystemRef";
    private static final String FACILITY_REF = LOCATION_PATH + ".facilityRef";
    private static final String NOMENCLATURE_ID = "nomenclatureRef.id";
    private static final String MANUFACTURER_REF = ASSET_PRODUCT_PATH + ".manufacturerRef";
    private static final String MANUFACTURER_ID = ASSET_PRODUCT_PATH + ".manufacturerRef.id";
    private static final String ORGANIZATION_REF = "managedByNodeRef";
    private static final String ORGANIZATION_REF_ID = ORGANIZATION_REF + ".id";
    private static final String ORGANIZATION_ANCESTRY = ORGANIZATION_REF + ".ancestry";
    private static final String REAL_PROPERTY_ASSET = "realPropertyAsset";
    private static final String REFERENCE_DOCUMENTS = "referenceDocuments";
    private static final String ROOM_ID = LOCATION_PATH + ".spaceRef.id";
    private static final String SECTION_REF = "sectionRef";
    private static final String SECTION_REF_ID = SECTION_REF + ".id";
    private static final String SPACE_REF = LOCATION_PATH + ".spaceRef";
    private static final String SPACE_REF_ID = SPACE_REF + ".id";
    private static final String SPACE_REF_LIST = "spaceRefList";
    private static final String STANDARDS = "standards";
    private static final String TAG_REF_LIST_NAME = "tagRefList";
    private static final String TAG_REF_LIST_ID_NAME = TAG_REF_LIST_NAME + ".id";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES_PATH + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String VENDOR_REF = "acquisitionInformation.vendorRef";
    private static final String VENDOR_ID_NAME = VENDOR_REF + ".id";
    public static final String PURCHASE_ORDER_NUMBER = "acquisitionInformation.purchaseOrderNumber";
    public static final String WARRANTY_VENDOR_ID = "acquisitionInformation.vendorContactId";
    public static final String WARRANTY_CONTACT = "acquisitionInformation.contractPoc";
    public static final String WARRANTY_START_DATE = "acquisitionInformation.warranty.warrantyBeginDate";
    public static final String WARRANTY_PARTS_DURATION = "acquisitionInformation.warranty.warrantyPartsDuration";
    public static final String WARRANTY_PARTS_CALENDAR_TYPE = "acquisitionInformation.warranty.warrantyPartsCalendarType";
    public static final String WARRANTY_PARTS_END_DATE = "acquisitionInformation.warranty.warrantyPartsEndDate";
    public static final String WARRANTY_LABOR_DURATION = "acquisitionInformation.warranty.warrantyLaborDuration";
    public static final String WARRANTY_LABOR_CALENDAR_TYPE = "acquisitionInformation.warranty.warrantyLaborCalendarType";
    public static final String WARRANTY_LABOR_END_DATE = "acquisitionInformation.warranty.warrantyLaborEndDate";
    private static final String ZONE_REF = "locationInformation.zoneRef";
    private static final String ZONE_REF_LIST = "zoneRefList";
    private static final String ZONE_ID_NAME = ZONE_REF + ".id";
    private static final String ASSET_ITEM_REF_ID = "itemRef.id";
    private static final String MEDICAL_EQUIPMENT_ASSET_CUSTOMER_REF = "medicalEquipmentAsset.customerRef";
    private static final String ASSET_PRODUCT_NOMENCLATURE_REF_MANAGED_BY_REF = "assetProduct.nomenclatureRef.managedByNodeRef";
    private static final String STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_MANAGED_BY_NODE_REF =
            "standards.$[element].regulatoryComplianceCodeRef.managedByNodeRef";
    private static final String STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_MANAGED_BY_NODE_REF_ID =
            "standards.regulatoryComplianceCodeRef.managedByNodeRef.id";
    private static final String ELEMENT_ID_FILTER = "element.regulatoryComplianceCodeRef.managedByNodeRef.id";

    public AssetDao() {
        super(Asset.class, COLLECTION_NAME, AssetRef.class, ALLOW_DELETE);
    }

    public Asset addAssetNote(String assetId, Note note) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        op.push("notes", note);

        return findOneAndUpdate(query, op);
    }

    public Asset addReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        referenceDocument.referenceDocumentId = stringUtil.getUUID();
        op.push(REFERENCE_DOCUMENTS, referenceDocument);

        return findOneAndUpdate(query, op);
    }

    public void addSectionRefToAsset(String assetId, SectionRef sectionRef) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SECTION_REF, sectionRef);
        this.update(query, op);
    }

    public void removeSectionRefFromAsset(String assetId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(SECTION_REF);
        this.update(query, op);
    }

    public Asset addStandard(String assetId, Standards standards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        standards.standardId = stringUtil.getUUID();
        op.push(STANDARDS, standards);
        this.update(query, op);
        return this.findById(assetId);
    }

    public long getWarrantyCount(String userNodeId, Date maxDate, String queryField) {
        Query<Asset> query = getQuery();
        if (!userNodeId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.field(ORGANIZATION_ANCESTRY).contains(userNodeId);
        }
        query.field(queryField).lessThanOrEqual(maxDate);
        query.field(ACTIVE).equal(true);
        return query.count();
    }

    public List<AssetWarrantyInfo> getAssetByWarrantyInfo(String userNodeId, Date maxDate, String warrantyType) {
        Query<Asset> query = getQuery();

        if (warrantyType.equals(EAssetWarrantyType.PARTS.name())) {
            query.field(WARRANTY_PARTS_END_DATE).lessThanOrEqual(maxDate);
        } else if (warrantyType.equals(EAssetWarrantyType.LABOR.name())) {
            query.field(WARRANTY_LABOR_END_DATE).lessThanOrEqual(maxDate);
        } else if (warrantyType.equals(EAssetWarrantyType.ALL.name())) {
            query.or(
                    query.field(WARRANTY_PARTS_END_DATE).lessThanOrEqual(maxDate),
                    query.field(WARRANTY_LABOR_END_DATE).lessThanOrEqual(maxDate)
            );
        } else {
            logger.warn("Asset warranty type not found.");
            return new ArrayList<>();
        }

        if (!userNodeId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.field(ORGANIZATION_ANCESTRY).contains(userNodeId);
        }

        query.field(ACTIVE).equal(true);

        return query.asList();
    }

    public List<Asset> getAssetsByAssetRefId(String assetRefId) {
        Query<Asset> query = getQuery();
        query.field(PARENT_ASSET_REF_ID).equal(assetRefId);
        return query.asList();
    }

    public List<Asset> getAssetsByAssetGroupId(String assetGroupId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_GROUP_ID).equal(assetGroupId);
        return query.asList();
    }

    public List<Asset> getAssetsByManufacturerId(String manufacturerId) {
        Query<Asset> query = getQuery();
        query.field(MANUFACTURER_ID).equal(manufacturerId);
        return query.asList();
    }

    public List<Asset> getAssetsByFacilityId(String facilityId) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        return query.asList();
    }

    public List<Asset> getAssetsByInstallationId(String installationId) {
        Query<Asset> query = getQuery();
        query.field("locationInformation.installationRef.id").equal(installationId);
        return query.asList();
    }

    public List<Asset> getAssetsByInstallationSiteId(String installationSiteId) {
        Query<Asset> query = getQuery();
        query.field("locationInformation.installationSiteRef.id").equal(installationSiteId);
        return query.asList();
    }

    public List<Asset> getAssetsByRoomId(String roomId) {
        Query<Asset> query = getQuery();
        query.field(ROOM_ID).equal(roomId);
        return query.asList();
    }

    public List<Asset> getAssetsBySectionRefId(String sectionRefId) {
        Query<Asset> query = getQuery();
        query.field(SECTION_REF_ID).equal(sectionRefId);
        return query.asList();
    }

    public List<Asset> getAssetsByTagId(String tagId) {
        Query<Asset> query = getQuery();
        query.field(TAG_REF_LIST_ID_NAME).equal(tagId);
        return query.asList();
    }

    public List<Asset> getAssetsByCustomFieldId(String customFieldId) {
        Query<Asset> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public List<Asset> getAssetsByVendorId(String vendorId) {
        Query<Asset> query = getQuery();
        query.field(VENDOR_ID_NAME).equal(vendorId);
        return query.asList();
    }

    public List<Asset> getAssetsByZoneId(String zoneId) {
        Query<Asset> query = getQuery();
        query.field(ZONE_ID_NAME).equal(zoneId);
        return query.asList();
    }

    public List<PrimeComponent> getPrimeComponents(String assetId, String facilityId) {
        Query<Asset> query = getQuery();
        query.project(IDENTIFIER, true);
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ACTIVE).equal(true);
        query.field(ID_FIELD).notEqual(new ObjectId(assetId));
        query.field(PARENT_ASSET_REF_ID).notEqual(assetId);
        return query.asList();
    }

    public List<Asset> getRpeAssetsByFacilityId(String facilityId, EActiveStatus activeStatus) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());

        if (EActiveStatus.ACTIVE.equals(activeStatus)) {
            query.field(ACTIVE).equal(true);
        } else if (EActiveStatus.INACTIVE.equals(activeStatus)) {
            query.field(ACTIVE).equal(false);
        }

        query.project(IDENTIFIER, true);
        query.project(ASSET_TYPE, true);
        query.project(ACTIVE, true);
        query.project(REAL_PROPERTY_ASSET_PATH, true);
        query.project(NOMENCLATURE_REF, true);
        query.project(CONDITION_PATH, true);
        query.project(LOCATION_PATH, true);
        query.project(IDENTIFICATION_PATH, true);
        query.project(ADDITIONAL_PATH, true);
        query.project(ASSET_GROUP_REF, true);
        return query.asList();
    }

    public List<Asset> getRpeAssetsByFacilityIdWithNoAssetGroup(String facilityId) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        query.and(query.or(query.field(ASSET_GROUP_ID).equal(""),
                query.field(ASSET_GROUP_ID).doesNotExist()));
        query.project(IDENTIFIER, true);
        query.project(ASSET_TYPE, true);
        query.project(ACTIVE, true);
        query.project(REAL_PROPERTY_ASSET_PATH, true);
        query.project(NOMENCLATURE_REF, true);
        query.project(CONDITION_PATH, true);
        query.project(LOCATION_PATH, true);
        query.project(IDENTIFICATION_PATH, true);
        query.project(ASSET_GROUP_REF, true);
        return query.asList();
    }

    public List<Asset> getRpeAssetsByFacilityIds(List<String> ids) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).in(ids);
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        query.field(ACTIVE).equal(true);
        query.project(IDENTIFIER, true);
        query.project(ASSET_TYPE, true);
        query.project(ACTIVE, true);
        query.project(REAL_PROPERTY_ASSET_PATH, true);
        query.project(NOMENCLATURE_REF, true);
        query.project(LOCATION_PATH, true);
        query.project(IDENTIFICATION_PATH, true);
        return query.asList();
    }

    public List<Asset> getRpeAssetsForSections(String sectionId, String facilityId) {
        List<Asset> assetList;
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        query.field(ACTIVE).equal(true);
        query.and(query.or(query.field(SECTION_REF_ID).equal(sectionId),
                query.field(SECTION_REF_ID).doesNotExist(), query.field(SECTION_REF_ID).equal("")));
        query.project(IDENTIFIER, true);
        query.project(ASSET_TYPE, true);
        query.project(ACTIVE, true);
        query.project(REAL_PROPERTY_ASSET_PATH, true);
        query.project(NOMENCLATURE_REF, true);
        query.project(CONDITION_PATH, true);
        query.project(LOCATION_PATH, true);
        query.project(IDENTIFICATION_PATH, true);
        query.project(ASSET_GROUP_REF, true);
        assetList = query.asList();
        return assetList;
    }

    public List<Asset> getRpeAssetsForSpace(String facilityId, String roomId, String managedByNodeId) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ROOM_ID).equal(roomId);
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(ORGANIZATION_ANCESTRY).contains(managedByNodeId);
        }
        query.project(IDENTIFIER, true);
        query.project(ASSET_TYPE, true);
        query.project(ACTIVE, true);
        query.project(REAL_PROPERTY_ASSET_PATH, true);
        query.project(NOMENCLATURE_REF, true);
        query.project(LOCATION_PATH, true);
        query.project(IDENTIFICATION_PATH, true);
        return query.asList();
    }

    public List<Asset> getRpeAssetsWithNoAssetGroup(String nomenclatureId, String facilityId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        query.field(NOMENCLATURE_ID).equal(nomenclatureId);
        query.field(FACILITY_ID).equal(facilityId);
        query.and(query.or(query.field(ASSET_GROUP_ID).equal(""),
                query.field(ASSET_GROUP_ID).doesNotExist()));
        query.field(ACTIVE).equal(true);
        return query.asList();
    }

    public List<Asset> getSubComponentsForPrime(String assetId) {
        Query<Asset> query = getQuery();
        query.field(PARENT_ASSET_REF_ID).equal(assetId);
        return query.asList();
    }

    public List<Asset> getSubComponentsNoPrime(String assetId, String facilityId, String primeId) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ID_FIELD).notEqual(new ObjectId(assetId));

        if (!StringUtil.isEmptyOrNull(primeId)) {
            query.field(ID_FIELD).notEqual(new ObjectId(primeId));
        }

        query.field(ACTIVE).equal(true);
        query.field(PARENT_ASSET_REF_ID).notEqual(assetId);
        query.and(query.or(query.field(PARENT_ASSET_REF_ID).doesNotExist(), query.field(PARENT_ASSET_REF_ID).equal("")));
        return query.asList();
    }

    public Asset removeAssetNote(String assetId, Note note) {
        Query<Asset> query = getQuery();

        query.field(ID_FIELD).equal(new ObjectId(assetId));
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.pull("notes", note);

        return findOneAndUpdate(query, op);
    }

    public Asset removeReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.pull(REFERENCE_DOCUMENTS, referenceDocument);

        return findOneAndUpdate(query, op);
    }

    public Asset removeStandard(String assetId, Standards standards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.pull(STANDARDS, standards);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAdditionalInformation(String id, AdditionalInformation additionalInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ADDITIONAL_PATH, additionalInformation);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetConditionInformation(String id, ConditionInformation conditionInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_PATH + ".installDate", conditionInformation.installDate);
        op.set(CONDITION_PATH + ".lifeExpectancyInYears", conditionInformation.lifeExpectancyInYears);
        op.set(CONDITION_PATH + ".isAssessmentRequired", conditionInformation.isAssessmentRequired);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetConditionAssessment(String id, ConditionInformation conditionInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_PATH + ".assessments", conditionInformation.assessments);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetCost(String id, AcquisitionInformation acquisitionInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACQUISITION_PATH + ".acquisitionCost", acquisitionInformation.acquisitionCost);
        op.set(ACQUISITION_PATH + ".acquisitionDate", acquisitionInformation.acquisitionDate);
        op.set(ACQUISITION_PATH + ".replacementCost", acquisitionInformation.replacementCost);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetNote(String assetId, Note note) {
        Query<Asset> query = getQuery();

        query.field(ID_FIELD).equal(new ObjectId(assetId));
        UpdateOperations<Asset> op = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        op.set("notes.$", note);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetMaintenanceContractInformation(String id, MaintenanceContractInformation maintenanceContractInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACT_PATH + ".contractNumber", maintenanceContractInformation.contractNumber);
        op.set(MAINTENANCE_CONTRACT_PATH + ".contractTitle", maintenanceContractInformation.contractTitle);
        op.set(MAINTENANCE_CONTRACT_PATH + ".contractorPoc", maintenanceContractInformation.contractorPoc);
        op.set(MAINTENANCE_CONTRACT_PATH + ".startDate", maintenanceContractInformation.startDate);
        op.set(MAINTENANCE_CONTRACT_PATH + ".endDate", maintenanceContractInformation.endDate);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssetWarranty(String id, AcquisitionInformation acquisitionInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACQUISITION_PATH + ".purchaseOrderNumber", acquisitionInformation.purchaseOrderNumber);
        op.set(ACQUISITION_PATH + ".vendorContactId", acquisitionInformation.vendorContactId);
        op.set(ACQUISITION_PATH + ".contractPoc", acquisitionInformation.contractPoc);
        op.set(ACQUISITION_PATH + ".warranty", acquisitionInformation.warranty);

        return findOneAndUpdate(query, op);
    }

    public Asset saveAssemblyInformation(String id, AssemblyInformation assemblyInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(NOMENCLATURE_REF, assemblyInformation.nomenclatureRef);
        op.set(IDENTIFICATION_PATH, assemblyInformation.identification);
        op.set(REAL_PROPERTY_ASSET_PATH, assemblyInformation.realPropertyAsset);
        op.set(MAINTENANCE_INFORMATION_PATH, assemblyInformation.maintenanceInformation);
        op.set(ASSET_GROUP_REF, assemblyInformation.assetGroupRef);
        op.set(PARENT_ASSET_REF, assemblyInformation.parentAssetRef);
        op.set(ASSEMBLY_CATEGORY_REF, assemblyInformation.assemblyCategoryRef);
        op.set(FACILITY_SUBSYSTEM_REF, assemblyInformation.facilitySubsystemRef);
        op.set(FACILITY_SYSTEM_REF, assemblyInformation.facilitySystemRef);
        op.set(SECTION_REF, assemblyInformation.sectionRef);
        op.set(REAL_PROPERTY_EQUIPMENT_SPARE, assemblyInformation.realPropertyEquipmentSpare);

        return findOneAndUpdate(query, op);
    }

    public void saveAttachments(Asset asset) {
        Query<Asset> query = this.getQueryForId(asset.getId());

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set("attachments", asset.attachments);

        this.update(query, op);
    }

    public Asset saveAuditInformation(String id, AuditInformation auditInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(AUDIT_PATH, auditInformation);

        return findOneAndUpdate(query, op);
    }

    public Asset saveEquipmentIdentifier(String id, String identifier) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(IDENTIFIER, identifier);

        return findOneAndUpdate(query, op);
    }

    public Asset saveEquipmentTags(String id, List<TagRef> tagRefList) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(TAG_REF_LIST_NAME, tagRefList);

        return findOneAndUpdate(query, op);
    }


    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<Asset> recordsWithCustomFieldValues = getAssetsByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public Asset saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return findOneAndUpdate(query, op);
    }

    public Asset saveCapacityInformation(String id, Features features) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(FEATURES_CAPACITIES_PATH, features.capacity);

        return findOneAndUpdate(query, op);
    }

    public void saveCustomFieldRefList(String assetId, List<CustomFieldValue> customFieldValuesList) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValuesList);

        findOneAndUpdate(query, op);
    }

    public Asset saveHazardsInformation(String id, List<String> hazards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(FEATURES_PATH + ".hazards", hazards);

        return findOneAndUpdate(query, op);
    }

    public Asset saveLocationInformation(String id, LocationInformation locationInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(LOCATION_PATH, locationInformation);

        return findOneAndUpdate(query, op);
    }

    public Asset saveSpecificationsInformation(String id, Features features) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPECIFICATIONS_PATH, features.specifications);

        return findOneAndUpdate(query, op);
    }

    public Asset saveProductCapacity(String id, Capacity capacity) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSET_PRODUCT_CAPACITIES_PATH, capacity);

        return findOneAndUpdate(query, op);
    }

    public Asset saveMEProductInformation(String id, AssetProductInformation productInformation) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSET_PRODUCT_PATH, productInformation);

        return findOneAndUpdate(query, op);
    }

    public Asset saveRoomsSupported(String id, List<SpaceRef> roomsToSave) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPACE_REF_LIST, roomsToSave);

        return findOneAndUpdate(query, op);
    }

    public Asset saveRPEProductInformation(String id, RealPropertyAsset realPropertyAsset) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_ASSET, realPropertyAsset);

        return findOneAndUpdate(query, op);
    }

    public Asset saveProductSpecifications(String id, List<Specification> productSpecifications) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSET_PRODUCT_PATH + ".specifications", productSpecifications);

        return findOneAndUpdate(query, op);
    }

    public Asset saveReferenceDocument(String assetId, ReferenceDocument referenceDocument) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        query.field("referenceDocuments.referenceDocumentId").equal(referenceDocument.referenceDocumentId);
        op.set("referenceDocuments.$", referenceDocument);

        return findOneAndUpdate(query, op);
    }

    public Asset saveStandard(String assetId, Standards standards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        query.field("standards.standardId").equal(standards.standardId);
        op.set("standards.$", standards);

        return findOneAndUpdate(query, op);
    }

    public void saveTagRefList(String assetId, List<TagRef> tagRefList) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(TAG_REF_LIST_NAME, tagRefList);

        findOneAndUpdate(query, op);
    }

    public Asset saveZonesSupported(String id, List<ZoneRef> zonesToSave) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ZONE_REF_LIST, zonesToSave);

        return findOneAndUpdate(query, op);
    }

    public Long getAssetCountInAssetGroup(String assetGroupId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_GROUP_ID).equal(assetGroupId);
        return query.count();
    }

    public void deleteAssetRef(String assetId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(PARENT_ASSET_REF);

        findOneAndUpdate(query, op);
    }

    public void setPMPerformedOnParent(String assetId, Boolean value) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_PM, value);
        this.update(query, op);
    }

    public Integer updateAssetRef(AssetRef assetRef) {
        Query<Asset> query = getQuery();
        query.field(PARENT_ASSET_REF_ID).equal(assetRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(PARENT_ASSET_REF, assetRef);
        return this.update(query, op);
    }

    public void updateSectionRef(String id, SectionRef sectionRef) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SECTION_REF, sectionRef);

        findOneAndUpdate(query, op);
    }

    public Asset deleteAssetGroupRef(String assetId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(ASSET_GROUP_REF);

        return findOneAndUpdate(query, op);
    }

    public void deleteSectionRef(String assetId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(SECTION_REF);

        findOneAndUpdate(query, op);
    }

    public void updateAssetGroupRef(String id, AssetGroupRef assetGroupRef) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSET_GROUP_REF, assetGroupRef);

        findOneAndUpdate(query, op);
    }

    public Integer updateAssemblyCategoryRef(AssemblyCategoryRef assemblyCategoryRef) {
        Query<Asset> query = getQuery();
        query.field(ASSEMBLY_CATEGORY_ID).equal(assemblyCategoryRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSEMBLY_CATEGORY_REF, assemblyCategoryRef);
        return this.update(query, op);
    }

    public Integer updateFacilityRefs(FacilityRef facilityRef) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(FACILITY_REF, facilityRef);
        return this.update(query, op);
    }

    public Integer updateInstallationRef(InstallationRef installationRef) {
        Query<Asset> query = getQuery();
        query.field(INSTALLATION_REF_ID).equal(installationRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(INSTALLATION_REF, installationRef);
        return this.update(query, op);
    }

    public Integer updateInstallationSiteRef(SiteRef installationSiteRef) {
        Query<Asset> query = getQuery();
        query.field(INSTALLATION_SITE_REF_ID).equal(installationSiteRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(INSTALLATION_SITE_REF, installationSiteRef);
        return this.update(query, op);
    }

    public Integer updateManufacturerRef(ManufacturerRef manufacturerRef) {
        Query<Asset> query = getQuery();
        query.field(MANUFACTURER_ID).equal(manufacturerRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MANUFACTURER_REF, manufacturerRef);
        return this.update(query, op);
    }

    public Integer updateNomenclatureRef(NomenclatureRef nomenclatureRef) {
        Query<Asset> query = getQuery();
        query.field(NOMENCLATURE_ID).equal(nomenclatureRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(NOMENCLATURE_REF, nomenclatureRef);
        return this.update(query, op);
    }

    public Integer updateSpaceRef(SpaceRef spaceRef) {
        Query<Asset> query = getQuery();
        query.field(SPACE_REF_ID).equal(spaceRef.getId());
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPACE_REF, spaceRef);
        return this.update(query, op);
    }

    public void deleteZoneRef(String assetId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(ZONE_REF);

        findOneAndUpdate(query, op);
    }

    public Integer updateZoneRef(ZoneRef zoneRef) {
        return updateRefs(ZONE_REF, zoneRef);
    }

    public Integer updateAssetManagedByOrgRef(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION_REF, organizationRef);
    }

    public Asset updateIsActive(String id, boolean isActive) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACTIVE, isActive);

        return findOneAndUpdate(query, op);
    }

    public int bulkUpdateActiveStatus(List<String> assetIds, boolean isActive) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACTIVE, isActive);

        return this.update(query, op);
    }

    public List<Asset> bulkUpdateRemoveRecords(List<String> assetIds) {
        Query<Asset> query = getQueryByIds(assetIds);
        return query.asList();
    }

    public List<Asset> bulkUpdateSpaceRef(List<String> assetIds, SpaceRef spaceRef) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPACE_REF_PATH, spaceRef);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateOtherLocation(List<String> assetIds, String otherLocation) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(OTHER_LOCATION_PATH, otherLocation);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> saveBulkUpdateZone(List<String> assetIds, ZoneRef zoneRef) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ZONE_REF, zoneRef);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateAcquisitionCost(List<String> assetIds, MonetaryValue acquisitionCost) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACQUISITION_COST_PATH, acquisitionCost);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateNomenclatureRef(List<String> assetIds, NomenclatureRef nomenclatureRef) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(NOMENCLATURE_REF, nomenclatureRef);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateRealPropertyEquipmentSpare(List<String> assetIds, String realPropertyEquipmentSpare) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_EQUIPMENT_SPARE, realPropertyEquipmentSpare);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateRealPropertyEquipmentGroup(List<String> assetIds, AssetGroupRef realPropertyEquipmentGroup) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSET_GROUP_REF, realPropertyEquipmentGroup);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateMaintenanceContractNumber(List<String> assetIds, String maintenanceContractNumber) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACT_NUMBER_PATH, maintenanceContractNumber);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateMaintenanceContractor(List<String> assetIds, String maintenanceContractor) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACTOR_PATH, maintenanceContractor);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateMaintenanceContractStartDate(List<String> assetIds, Date maintenanceContractStartDate) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACT_START_DATE_PATH, maintenanceContractStartDate);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateMaintenanceContractTitle(List<String> assetIds, String maintenanceContractTitle) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACT_TITLE_PATH, maintenanceContractTitle);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateMaintenanceContractEndDate(List<String> assetIds, Date maintenanceContractEndDate) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(MAINTENANCE_CONTRACT_END_DATE_PATH, maintenanceContractEndDate);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateProductManufacturerName(List<String> assetIds, BusinessContactRef productManufacturerName) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_ASSET_MANUFACTURER_NAME_PATH, productManufacturerName);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateProductManufacturerSerialNumber(List<String> assetIds, String productManufacturerSerialNumber) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_ASSET_MANUFACTURER_SERIAL_NUMBER_PATH, productManufacturerSerialNumber);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateProductModelNumber(List<String> assetIds, String productModelNumber) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_ASSET_MODEL_NUMBER_PATH, productModelNumber);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateProductCatalogNumber(List<String> assetIds, String productCatalogNumber) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REAL_PROPERTY_ASSET_CATALOG_NUMBER_PATH, productCatalogNumber);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateSectionName(List<String> assetIds, SectionRef sectionRef) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SECTION_REF, sectionRef);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateParentAssetRef(List<String> assetIds, AssetRef parentAssetRef) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(PARENT_ASSET_REF, parentAssetRef);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateBarcode(List<String> assetIds, String barcode) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(BARCODE_PATH, barcode);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateEngineeringRpeId(List<String> assetIds, String rpssEngineeringId) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ASSEMBLY_ENGINEERING_RPE_ID_PATH, rpssEngineeringId);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> saveBulkUpdatePmScheduleRequired(List<String> assetIds, Boolean pmScheduleRequired) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set("maintenanceInformation.isMaintenanceScheduleRequired", pmScheduleRequired);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> saveBulkUpdatePmPerformedOnPrimeComponent(List<String> assetIds, Boolean pmPerformedOnPrimeComponent) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set("maintenanceInformation.isMaintenancePerformedOnParentAsset", pmPerformedOnPrimeComponent);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateRiskFactor(List<String> assetIds, ERiskFactor riskFactor) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(RISK_FACTOR_PATH, riskFactor.name());

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateAuditBy(List<String> assetIds, String auditBy) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(AUDIT_BY_PATH, auditBy);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateAuditDate(List<String> assetIds, Date auditDate) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(AUDIT_DATE_PATH, auditDate);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateQaInspectionMethod(List<String> assetIds, EQaQcInspectionMethod qaInspectionMethod) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(QA_INSPECTION_METHOD, qaInspectionMethod.name());

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateQcInspectionMethod(List<String> assetIds, EQaQcInspectionMethod qcInspectionMethod) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(QC_INSPECTION_METHOD, qcInspectionMethod.name());

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateInstallDate(List<String> assetIds, Date installDate) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_INSTALL_DATE_PATH, installDate);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateLifeExpectancyInYears(List<String> assetIds, Integer lifeExpectancy) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_LIFE_EXPECTANCY_PATH, lifeExpectancy);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateAssessmentRequired(List<String> assetIds, Boolean assessmentRequired) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_ASSESSMENT_REQUIRED_PATH, assessmentRequired);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateEquipmentIdentifier(List<String> assetIds, String equipmentIdentifier) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(IDENTIFIER, equipmentIdentifier);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateCostInformationReplacementCost(List<String> assetIds, MonetaryValue replacementCost) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACQUISITION_REPLACEMENT_COST_PATH, replacementCost);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateWarrantyPurchaseOrderNumber(List<String> assetIds, String warrantyPurchaseOrderNumber) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(PURCHASE_ORDER_NUMBER, warrantyPurchaseOrderNumber);

        this.update(query, op);
        return query.asList();
    }

    public List<Asset> bulkUpdateWarrantyVendorContact(List<String> assetIds, String warrantyVendorId, String contact) {
        Query<Asset> query = getQueryByIds(assetIds);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(WARRANTY_VENDOR_ID, warrantyVendorId);
        op.set(WARRANTY_CONTACT, contact);

        this.update(query, op);
        return query.asList();
    }

    public Asset bulkUpdateWarrantyStartDate(String assetId, Warranty warranty) {
        Query<Asset> query = getQueryForId(assetId);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(WARRANTY_START_DATE, warranty.warrantyBeginDate);
        op.set(WARRANTY_LABOR_END_DATE, warranty.warrantyLaborEndDate);
        op.set(WARRANTY_PARTS_END_DATE, warranty.warrantyPartsEndDate);

        this.update(query, op);
        return this.findById(assetId);
    }

    public Asset bulkUpdateWarrantyLaborDuration(String assetId, Warranty warranty) {
        Query<Asset> query = getQueryForId(assetId);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(WARRANTY_LABOR_DURATION, warranty.warrantyLaborDuration);
        op.set(WARRANTY_LABOR_CALENDAR_TYPE, warranty.warrantyLaborCalendarType.name());
        op.set(WARRANTY_LABOR_END_DATE, warranty.warrantyLaborEndDate);

        return findOneAndUpdate(query, op);
    }

    public Asset bulkUpdateWarrantyPartsDuration(String assetId, Warranty warranty) {
        Query<Asset> query = getQueryForId(assetId);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(WARRANTY_PARTS_DURATION, warranty.warrantyPartsDuration);
        op.set(WARRANTY_PARTS_CALENDAR_TYPE, warranty.warrantyPartsCalendarType.name());
        op.set(WARRANTY_PARTS_END_DATE, warranty.warrantyPartsEndDate);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateConditionAssessments(String assetId, List<Assessment> assessments) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CONDITION_ASSESSMENTS_PATH, assessments);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateHazards(String assetId, Set<String> hazards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(HAZARDS_PATH, hazards);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateCustomFields(String assetId, List<CustomFieldValue> customFieldValues) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES_PATH, customFieldValues);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateCapacities(String assetId, List<Capacity> capacities) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(FEATURES_CAPACITIES_PATH, capacities);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateSpecifications(String assetId, List<Specification> specifications) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPECIFICATIONS_PATH, specifications);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateReferenceDocuments(String assetId, List<ReferenceDocument> referenceDocuments) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(REFERENCE_DOCUMENTS, referenceDocuments);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateStandards(String assetId, List<Standards> standards) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(assetId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(STANDARDS, standards);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateSpaceRooms(String id, List<SpaceRef> spaceRefList) {
        Query<Asset> query = getQueryForId(id);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SPACE_REF_LIST, spaceRefList);

        return findOneAndUpdate(query, op);
    }

    public Asset saveBulkUpdateSpaceZones(String id, List<ZoneRef> zoneRefList) {
        Query<Asset> query = getQueryForId(id);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ZONE_REF_LIST, zoneRefList);

        return findOneAndUpdate(query, op);
    }

    public long countAssetsInSpace(String spaceId, String spaceIdentifier, String managedByNodeId) {
        Query<Asset> query = getQuery();
        query.filter("locationInformation.spaceRef.id", spaceId);
        query.filter("locationInformation.spaceRef.identifier", spaceIdentifier);
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(ORGANIZATION_ANCESTRY).contains(managedByNodeId);
        }
        return query.count();
    }

    public long getAssetCountByUniqueIndex(Asset asset) {
        Query<Asset> query = getQuery();
        if (!StringUtil.isEmptyOrNull(asset.getId())) {
            query.field(ID_FIELD).notEqual(new ObjectId(asset.getId()));
        }

        query.field(IDENTIFIER).equalIgnoreCase(asset.identifier);
        query.field("locationInformation.facilityRef.id").equal(asset.locationInformation.facilityRef.id);

        return query.count();
    }

    public Asset getAssetByIdentifier(String facilityId, String identifier) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.or(
                query.field(IDENTIFIER).equal(identifier),
                query.field(ASSEMBLY_ENGINEERING_RPE_ID_PATH).equal(identifier)
        );
        return query.get();
    }

    public long setAssetsActiveByFacilityIds(List<String> facilityIds) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).in(facilityIds);
        query.field(ACTIVE).equal(false);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACTIVE, true);

        return update(query, op);
    }

    public long getAssetStatusCountByFacilityId(String facilityId, Boolean isActive) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        query.field(ACTIVE).equal(isActive);
        return query.count();
    }

    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef managedBy) {
        Query<Asset> query = getQuery();
        query.field(FACILITY_ID).equal(facilityId);
        UpdateOperations<Asset> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(ORGANIZATION_REF, managedBy);
        return update(query, organizationRefOps);
    }

    public List<AssetRef> getMedicalAssetRefsByNomenclatureId(String nomenclatureId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());

        if (!StringUtil.isEmptyOrNull(nomenclatureId)) {
            query.field(NOMENCLATURE_ID).equal(nomenclatureId);
        }

        return query.asList();
    }

    public List<AssetRef> getMedicalAssetRefsByItemId(String itemId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());

        if (!StringUtil.isEmptyOrNull(itemId)) {
            query.field(ASSET_ITEM_REF_ID).equal(itemId);
        }

        return query.asList();
    }

    public void saveAssetAttachment(String assetId, Attachment attachment) {
        if (StringUtil.isBlankOrNull(assetId) || attachment == null || attachment.fileRef == null || attachment.fileRef.getId() == null) {
            throw new ValidationException("Invalid file attachment parameters");
        }

        Query<Asset> query = getQuery();
        query.field("_id").equal(new ObjectId(assetId));
        UpdateOperations<Asset> updateOperations = getDatabaseOperation();

        Asset asset = findById(assetId);

        if (attachmentAlreadyExists(assetId, attachment, asset)) {
            updateOperations.set("attachments", asset.attachments);
        } else {
            updateOperations.push("attachments", attachment);
        }
        findOneAndUpdate(query, updateOperations);
    }

    private boolean attachmentAlreadyExists(String assetId, Attachment attachment, Asset asset) {
        if (asset == null) {
            throw new ValidationException(String.format("Asset %s not found", assetId));
        }

        if (!ListUtil.isEmpty(asset.attachments)) {
            for (Attachment a : asset.attachments) {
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

    public int updateMedicalEquipmentAssetCustomerRef(OrganizationRef organizationRef) {
        return updateRefs(MEDICAL_EQUIPMENT_ASSET_CUSTOMER_REF, organizationRef);
    }

    public int updateAssetProductNomenclatureManagedByRef(OrganizationRef organizationRef) {
        return updateRefs(ASSET_PRODUCT_NOMENCLATURE_REF_MANAGED_BY_REF, organizationRef);
    }

    public int updateRegulatoryComplianceCodeRefManagedByNodeRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Asset> query = getQuery();
        query.field(STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_MANAGED_BY_NODE_REF_ID).equal(refId);

        UpdateOperations<Asset> operations = getDatabaseOperation();
        operations.set(STANDARDS_REGULATORY_COMPLIANCE_CODE_REF_MANAGED_BY_NODE_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

}
