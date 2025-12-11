package logicole.servers.abi.business.delta;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.ABiConfigurationSettings;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.delta.*;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.FieldValidationStatus;
import logicole.common.datamodels.abi.staging.RecordStatusType;
import logicole.common.datamodels.abi.types.CatalogSourceType;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiConfigurationManager;
import logicole.servers.abi.business.DataModelManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.business.staging.FindRecordManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.delta.ABiDeltaRecordDao;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.*;

@ApplicationScoped
public class ABiDeltaManager extends BaseManager {

    @Inject
    private ABiDeltaRecordDao aBiDeltaRecordDao;
    @Inject
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private FindRecordManager findRecordManager;
    @Inject
    private UpdateManager updateManager;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private DeltaRequestTaskHistoryManager deltaRequestTaskHistoryManager;
    @Inject
    private DataModelManager dataModelManager;
    @Inject
    private ABiConfigurationManager aBiConfigurationManager;
    @Inject
    private ApprovalManager approvalManager;

    private static List<String> descriptiveAttributes;

    static {
        descriptiveAttributes = new ArrayList<>();
        descriptiveAttributes.add("productNoun");
        descriptiveAttributes.add("productType");
        descriptiveAttributes.add("productComposition");
        descriptiveAttributes.add("trademarkBrandnames");
        descriptiveAttributes.add("age");
        descriptiveAttributes.add("gender");
        descriptiveAttributes.add("sizeShape");
        descriptiveAttributes.add("color");
        descriptiveAttributes.add("flavor");
        descriptiveAttributes.add("fragrance");
        descriptiveAttributes.add("sterileNonsterile");
        descriptiveAttributes.add("hazardCode");
        descriptiveAttributes.add("latexCode");
        descriptiveAttributes.add("disposableReusable");
        descriptiveAttributes.add("diameter");
        descriptiveAttributes.add("volume");
        descriptiveAttributes.add("weight");
        descriptiveAttributes.add("lengthWidthHeight");
        descriptiveAttributes.add("lengthWidthHeight2");
        descriptiveAttributes.add("productProperties");
        descriptiveAttributes.add("locations");
        descriptiveAttributes.add("miscellaneous");
    }

    private static final String FIELD = "Field ";
    private static final String NOT_RETRIEVED = " could not be retrieved from Record ";
    private static final String ID_OF = " with object id of ";
    private static final String ENTERPRISE_ID = "  (Enterprise Product ID: ";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String MMC_PRODUCT_IDENTIFIERS = "mmcProductIdentifiers";
    private static final String CATALOG_SOURCE = "catalogSource";

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  aBiDeltaRecordDao;
    }

    public DeltaUpdateInformation getDeltaUpdateInformation(String deltaRecordId) {
        DeltaUpdateInformation result = new DeltaUpdateInformation();
        result.nullDeltaValuesWereOverridden = false;

        DeltaRecord delta = aBiDeltaRecordDao.findById(deltaRecordId);
        result.uploadedDeltaRecord = new DeltaRecord(delta);
        AbiCatalogStaging staging = findRecordManager.findExistingStagingRecord(delta);
        if (staging != null) {
            result.deltaFieldsThatWereNull = fixNullDeltaValues(delta, staging);
            result.nullDeltaValuesWereOverridden = (result.deltaFieldsThatWereNull != null);
            processUnspscRedundantFields(result, delta, staging);
            processHcpcsRedundantFields(result, delta, staging);
            processGhxPackaging(delta, staging);
            applyUpdateOverrides(result.deltaFieldsThatWereOverridden, delta, staging);
            result.stagingRecord = staging;
            //force retaining of staging site count
            delta.siteCount = staging.siteCount;
        }
        result.suggestedDeltaRecord = delta;

        return result;
    }

    private void processGhxPackaging(DeltaRecord deltaDO, AbiCatalogStaging stagingDO) {
        if ((deltaDO.catalogSource != null) &&
                (deltaDO.catalogSource.equalsIgnoreCase("GHX"))) {
            List<PackagingDetail> stagingPackaging = stagingDO.packaging;
            if ((stagingPackaging != null) && (!stagingPackaging.isEmpty())) {
                deltaDO.packaging = stagingPackaging;
            }
        }
    }

    private void processHcpcsRedundantFields(DeltaUpdateInformation result,
                                             DeltaRecord deltaDO,
                                             AbiCatalogStaging stagingDO) {
        if ((result.deltaFieldsThatWereNull != null) &&
                (result.deltaFieldsThatWereNull.contains("hcpcsCode"))) {
            deltaDO.hcpcsDescription = (stagingDO.hcpcsDescription);
            deltaDO.hcpcsStatus = stagingDO.hcpcsStatus;
        }
    }

    private void processUnspscRedundantFields(DeltaUpdateInformation result,
                                              DeltaRecord deltaDO,
                                              AbiCatalogStaging stagingDO) {
        if ((result.deltaFieldsThatWereNull != null) &&
                (result.deltaFieldsThatWereNull.contains("unspscCode"))) {
            deltaDO.unspscSegment = stagingDO.unspscSegment;
            deltaDO.unspscFamily = stagingDO.unspscFamily;
            deltaDO.unspscCommodity = stagingDO.unspscCommodity;
            deltaDO.unspscClass = stagingDO.unspscClass;
        }
    }

    private List<String> fixNullDeltaValues(DeltaRecord deltaDO, AbiCatalogStaging stagingDO) {
        List<String> changedFields = new ArrayList<>();

        try {
            for (Field currentField : updateManager.getAllModelFields(AbiCatalogStaging.class)) {
                String fieldName = currentField.getName();
                if (isGhxDescriptiveAttributeField(currentField, deltaDO)) {
                    continue;
                }
                currentField.setAccessible(true);
                if (isFieldCollectionType(currentField)) {
                    Collection<?> deltaCollVal = getCollectionFieldFromObject(currentField, deltaDO);
                    Collection<?> stagingCollVal = getCollectionFieldFromObject(currentField, stagingDO);
                    if (((deltaCollVal == null) || (deltaCollVal.isEmpty())) &&
                            ((stagingCollVal != null) && (!stagingCollVal.isEmpty()))) {
                        currentField.set(deltaDO, stagingCollVal);
                        changedFields.add(fieldName);
                    }
                } else {
                    Object deltaVal = getFieldFromObject(currentField, deltaDO);
                    Object stagingVal = getFieldFromObject(currentField, stagingDO);
                    if ((deltaVal == null) && (stagingVal != null)) {
                        currentField.set(deltaDO, stagingVal);
                        changedFields.add(fieldName);
                    }
                }
            }
        } catch (SecurityException | IllegalArgumentException | IllegalAccessException ex) {
            logger.error("Error in ABiDeltaManager.fixNullDeltaValues().", ex);
        }

        if (changedFields.isEmpty()) {
            changedFields = null;
        }
        return changedFields;
    }

    private Object getFieldFromObject(Field currentField, AbiCatalogBase object) {
        Object value = null;
        if ((currentField != null) && (object != null)) {
            try {
                value = currentField.get(object);
            } catch (IllegalAccessException | IllegalArgumentException | ExceptionInInitializerError ex) {
                this.logger.debug(FIELD + currentField.getName() +
                        NOT_RETRIEVED + object.getClass().getName() + ID_OF +
                        object.getId());
                value = null;
            }
        }
        return value;
    }

    private Collection<?> getCollectionFieldFromObject(Field currentField, AbiCatalogBase object) {
        Collection<?> value = null;

        try {
            value = (Collection<?>) currentField.get(object);
        } catch (IllegalAccessException e) {
            this.logger.debug(FIELD + currentField.getName() +
                    NOT_RETRIEVED + object.getClass().getName() + ID_OF +
                    object.getId());
            value = null;
        }
        return value;
    }

    private boolean isFieldCollectionType(Field field) {
        return Collection.class.isAssignableFrom(field.getType());
    }

    private boolean isGhxDescriptiveAttributeField(Field currentField, DeltaRecord deltaDO) {
        String fieldName = currentField.getName();
        String catalogSource = deltaDO.catalogSource;
        return ((!StringUtil.isEmptyOrNull(catalogSource)) &&
                (catalogSource.equalsIgnoreCase("GHX")) &&
                (descriptiveAttributes.contains(fieldName)));
    }

    private void applyUpdateOverrides(List<String> deltaFieldsThatWereOverridden, DeltaRecord delta, AbiCatalogStaging staging) {
        if (Objects.nonNull(staging.enterpriseProductIdentifier)) {
            if ((Objects.isNull(delta.enterpriseProductIdentifier)) ||
                    (delta.enterpriseProductIdentifier.compareTo(staging.enterpriseProductIdentifier) != 0)) {
                delta.enterpriseProductIdentifier = staging.enterpriseProductIdentifier;
                if (!deltaFieldsThatWereOverridden.contains(ENTERPRISE_PRODUCT_IDENTIFIER)) {
                    deltaFieldsThatWereOverridden.add(ENTERPRISE_PRODUCT_IDENTIFIER);
                }
            }
        }

        if (Objects.nonNull(staging.mmcProductIdentifiers)) {
            if ((Objects.isNull(delta.mmcProductIdentifiers)) || (listsAreDifferent(delta.mmcProductIdentifiers, staging.mmcProductIdentifiers))) {
                delta.mmcProductIdentifiers = staging.mmcProductIdentifiers;
                if (!deltaFieldsThatWereOverridden.contains(MMC_PRODUCT_IDENTIFIERS)) {
                    deltaFieldsThatWereOverridden.add(MMC_PRODUCT_IDENTIFIERS);
                }
            }
        }

        if ((Objects.nonNull(staging.catalogSource)) && (!staging.catalogSource.equalsIgnoreCase(CatalogSourceType.RESEARCH))) {
            if ((Objects.isNull(delta.catalogSource)) || (staging.catalogSource.compareTo(delta.catalogSource) != 0)) {
                delta.catalogSource = staging.catalogSource;
                if (!deltaFieldsThatWereOverridden.contains(CATALOG_SOURCE)) {
                    deltaFieldsThatWereOverridden.add(CATALOG_SOURCE);
                }
            }
        }
    }

    private boolean listsAreDifferent(List<Integer> intList1, List<Integer> intList2) {
        boolean listsAreSame = false;
        if ((Objects.isNull(intList1)) && (Objects.isNull(intList2))) {
            listsAreSame = true;
        } else if ((Objects.nonNull(intList1)) && (Objects.nonNull(intList2))) {
            listsAreSame = (intList1.containsAll(intList2) && intList2.containsAll(intList1));
        }
        return !listsAreSame;
    }

    public DeltaRecord updateRecord(DeltaRecord recordToUpdate) throws ObjectNotFoundException {
        DeltaRecord existingRecord = null;
        if (recordToUpdate.getId() != null) {
            existingRecord = aBiDeltaRecordDao.findById(recordToUpdate.getId());
        }
        recordToUpdate.updatedDate = new Date();

        if (existingRecord == null) {
            this.logger.error("ERROR: Record does not exist in Delta collection.");
            throw new ObjectNotFoundException("Error: Record does not exist in Delta Collection.");
        } else {
            this.logger.debug("ABiDeltaRecordDao.updateRecord: UPDATING RECORD...");
            List<String> fieldsToIgnore = Arrays.asList("logger", "_id");
            Integer numRecordsUpdated = aBiDeltaRecordDao.updateRecord(recordToUpdate, existingRecord, fieldsToIgnore);
            this.logger.debug("*** Saved Delta Record. Num Records Changed: " + numRecordsUpdated);
            existingRecord = aBiDeltaRecordDao.findById(recordToUpdate.getId());
        }

        return existingRecord;
    }

    public boolean insertStagingRecord(DeltaRecord deltaRecord) {
        String deltaRecordId = deltaRecord.getId();
        deltaRecord.setId(null);
        AbiCatalogStaging recordToInsert = objectMapper.getObject(AbiCatalogStaging.class, deltaRecord);
        abiCatalogStagingDao.insert(recordToInsert);
        aBiDeltaRecordDao.deleteById(deltaRecordId);
        return true;
    }

    public boolean updateStagingRecord(String stagingRecordId, DeltaRecord updatedRecord) {
        AbiCatalogStaging stagingRecord = abiCatalogStagingDao.findById(stagingRecordId);

        //preserve staging record packing information
        if (!stagingRecord.packaging.isEmpty()) {
            updatedRecord.packaging = stagingRecord.packaging;
        }
        List<String> fieldsToIgnore = null;

        if (CatalogSourceType.RESEARCH.equalsIgnoreCase(stagingRecord.catalogSource)){
            fieldsToIgnore = Arrays.asList( "siteCount", "criticalItemCategoryRef");
        } else {
            fieldsToIgnore = Arrays.asList("catalogSource", "siteCount", "inUseIndicator", "secondaryProductIdentifiers",
            "mmcProductIdentifiers", "mmcPreferredProductIdentifier", "preferredProductIndicator", "criticalItemCategoryRef");
        }
        abiStagingManager.updateRecordIgnoreFields(stagingRecord, updatedRecord, fieldsToIgnore, false);

        aBiDeltaRecordDao.deleteById(updatedRecord.getId());
        return true;
    }

    public boolean discardDeltaRecord(String deltaRecordId) {
        aBiDeltaRecordDao.deleteById(deltaRecordId);
        return true;
    }

    public DeltaRecordCounts getDeltaRecordCounts() {
        DeltaRecordCounts result = new DeltaRecordCounts();
        result.abiDeltaStagingRecordCount = abiDeltaStagingRecordDao.countAll();
        result.abiDeltaRecordCount = aBiDeltaRecordDao.countAll();
        return result;
    }

    public List<DeltaRecord> searchDeltaRecords(String filterData) {
        return aBiDeltaRecordDao.searchRecords(filterData);
    }

    public void insertRecord(DeltaStagingRecord processedRecord) {
        DeltaRecord newRecord = new DeltaRecord(processedRecord);
        newRecord.setId(processedRecord.getId());
        aBiDeltaRecordDao.insertNewRecord(newRecord, false);
    }


    public String processMoveToStaging(DeltaRequestQueueRecord requestRecord) {
        boolean moveDeltaRecord = true;
        boolean deleteDeltaRecord = true;

        String requestId = requestRecord.requestId;
        String deltaRecordId = requestRecord.deltaRecordId;

        deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId, "processMoveToStaging Starting: requestId=" + requestId + ", deltaRecordId=" + deltaRecordId);

        DeltaRecord deltaRecordDO = aBiDeltaRecordDao.findById(deltaRecordId);

        if (deltaRecordDO == null) {
            return DeltaRequestStatusType.POST_PROCESSING_ERROR;
        }
        AbiCatalogStaging stagingRecordDO = findRecordManager.findExistingStagingRecord(deltaRecordDO);

        List<String> deltaFieldsThatWereNull = null;
        if (stagingRecordDO != null) {
            deltaFieldsThatWereNull = fixNullDeltaValues(deltaRecordDO, stagingRecordDO);
        }

        List<String> fieldsToIgnore = Arrays.asList("approvedBy", "approvalNote", "updatedDate", "recordStatus", "logger", "_id", "inUseIndicator");
        if ((stagingRecordDO != null) && (dataModelManager.dataObjectsAreEqual(stagingRecordDO, deltaRecordDO, fieldsToIgnore))) {
            deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId,
                    "  Record exists in staging and delta record has no changes.  Delta record will not be moved to staging and will be deleted." +
                            ENTERPRISE_ID + stagingRecordDO.enterpriseProductIdentifier + ")");
            moveDeltaRecord = false;
        }

        if (moveDeltaRecord && !deleteDeltaRecord) {
            if ((stagingRecordDO != null) && (isInUse(stagingRecordDO)) && (!isUnverifiedOrIncomplete(stagingRecordDO))) {
                deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId,
                        "   Record exists in staging and is in use. Delta record will not be moved to staging and will NOT be deleted." +
                                ENTERPRISE_ID + stagingRecordDO.enterpriseProductIdentifier + ")");
                moveDeltaRecord = false;
                deleteDeltaRecord = false;
            }
        }

        if (stagingRecordDO != null) {
            ABiConfigurationSettings settings = aBiConfigurationManager.getABiConfigurationSettings();

            switch (deltaRecordDO.catalogSource) {
                case "SCRIPTPRO":
                    if (!isTrue(settings.ScriptProAutomoveIsEnabled.value)) {
                        deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId,
                                "Auto Move Processing is DISABLED for ScriptPro records.  " +
                                        "Enterprise Record ID: " +
                                        deltaRecordDO.enterpriseProductIdentifier +
                                        ", SP Drug Code: " + deltaRecordDO.spDrugCode + ".");
                        moveDeltaRecord = false;
                        deleteDeltaRecord = false;
                    }
                    break;
                case "GHX":
                    if (!isTrue(settings.GhxAutomoveIsEnabled.value)) {
                        deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId,
                                "Auto Move Processing is DISABLED for GHX records.  " +
                                        "Enterprise Record ID: " +
                                        deltaRecordDO.enterpriseProductIdentifier +
                                        ", GHX Standardized Catalog Number: " +
                                        deltaRecordDO.ghxStandardizedCatalogNumber +
                                        ", GHX Product Identifier: " +
                                        deltaRecordDO.ghxProductIdentifier +
                                        ".");
                        moveDeltaRecord = false;
                        deleteDeltaRecord = false;
                    }
                    break;
                default:
                    break;
            }
        }

        if (moveDeltaRecord) {

            deltaRecordDO.recordStatus = determineDeltaRecordStatus(deltaRecordDO);
            deltaRecordDO.updatedDate = new Date();
            if (stagingRecordDO == null) {
                deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId, "  Record does not exist in staging.  Delta record will be INSERTED into staging." +
                        ENTERPRISE_ID + deltaRecordDO.enterpriseProductIdentifier + ")");
                AbiCatalogStaging insertStagingRecordDO = new AbiCatalogStaging(deltaRecordDO);
                approvalManager.prependApprovalNote(deltaRecordDO, "Record created from Delta Record.");
                abiCatalogStagingDao.insertNewRecord(insertStagingRecordDO);
            } else {
                deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId, "  Record exists in staging.  Delta record changes will be applied and UPDATED in staging." +
                        ENTERPRISE_ID + stagingRecordDO.enterpriseProductIdentifier + ")");
                approvalManager.prependApprovalNote(deltaRecordDO, "Record updated from Delta Record.");
                if (deltaFieldsThatWereNull != null) {
                    deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId, "The following delta fields were NULL and were overridden by existing values in staging: { " +
                            String.join(", ", deltaFieldsThatWereNull) + " } (Enterprise Product ID: " + stagingRecordDO.enterpriseProductIdentifier + ")");
                }
                List<String> fieldsToIgnoreForUpdate = Arrays.asList("catalogSource","criticalItemCategoryRef");

                abiStagingManager.updateRecordIgnoreFields(stagingRecordDO, deltaRecordDO, fieldsToIgnoreForUpdate, false);
            }
            deleteDeltaRecord = true;
        }

        if (deleteDeltaRecord) {
            aBiDeltaRecordDao.delete(deltaRecordDO);
        }

        String returnStatus;
        if (moveDeltaRecord) {
            returnStatus = DeltaRequestStatusType.COMPLETE_MOVED;
        } else if (deleteDeltaRecord) {
            returnStatus = DeltaRequestStatusType.COMPLETE_ALREADY_EXISTS;
        } else {
            returnStatus = DeltaRequestStatusType.COMPLETE_NOT_MOVED;
        }

        return returnStatus;
    }

    private boolean isInUse(AbiCatalogStaging stagingRecordDO) {
        boolean isInUse = false;
        if (stagingRecordDO != null) {
            String inUseIndicator = stagingRecordDO.inUseIndicator;
            if (inUseIndicator != null) {
                inUseIndicator = inUseIndicator.toUpperCase();
                if ("Y".equalsIgnoreCase(inUseIndicator) || "YES".equalsIgnoreCase(inUseIndicator)) {
                    isInUse = true;
                }
            }
        }
        return isInUse;
    }

    private boolean isUnverifiedOrIncomplete(AbiCatalogStaging stagingRecordDO) {
        boolean isUnverifedOrIncomplete = false;
        if (stagingRecordDO != null) {
            String recordStatus = stagingRecordDO.recordStatus;
            if (recordStatus != null) {
                if (recordStatus.equalsIgnoreCase(RecordStatusType.UNVERIFIED) ||
                        recordStatus.equalsIgnoreCase(RecordStatusType.INCOMPLETE)) {
                    isUnverifedOrIncomplete = true;
                }
            }
        }
        return isUnverifedOrIncomplete;
    }

    private boolean isTrue(String value) {
        boolean result = false;
        if (!StringUtil.isEmptyOrNull(value)) {
            result = value.equals("true");
        }
        return result;
    }

    private String determineDeltaRecordStatus(DeltaRecord deltaRecord) {
        String recordStatus = RecordStatusType.UNVERIFIED;

        FieldValidationStatus fieldValidationStatus = approvalManager.getApprovalStatus(deltaRecord);
        if (!fieldValidationStatus.recordHasValidationErrors) {
            recordStatus = RecordStatusType.PENDING_APPROVAL;
        }
        return recordStatus;
    }

    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        abiDeltaStagingRecordDao.updateCriticalItemCategoryRefs(ref);
        aBiDeltaRecordDao.updateCriticalItemCategoryRefs(ref);
    }
}
