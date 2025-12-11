package logicole.servers.equipment.business;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.SiteEquipment;
import logicole.common.datamodels.abi.DmlssLink;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentProduct;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentRecord;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentSynchronizationSearchResult;
import logicole.common.datamodels.ehr.equipment.EquipmentCatalogItem;
import logicole.common.datamodels.ehr.equipment.EEquipmentCatalogType;
import logicole.common.datamodels.ehr.equipment.EquipmentItemSiteInfo;
import logicole.common.datamodels.ehr.equipment.EEquipmentItemSiteInfoDeltaType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.equipment.record.AbiCountAdjustment;
import logicole.common.datamodels.equipment.record.EquipRecordDashboardInfo;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.record.EquipmentRecordResponseWrapper;
import logicole.common.datamodels.equipment.record.Product;
import logicole.common.datamodels.equipment.record.SearchInputEquipmentRecord;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.DmlesSearchSource;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.nifi.NifiManager;
import logicole.servers.equipment.dao.EquipmentRecordDao;
import org.json.simple.JSONObject;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@ApplicationScoped
public class EquipmentRecordManager extends BaseManager {

    @Inject
    EquipmentRecordAggregations equipmentRecordAggregations;
    @Inject
    private EquipmentRecordDao equipmentRecordDao;
    @Inject
    private EhrUtility ehrUtility;
    @Inject
    private NifiManager nifiManager;
    @Inject
    JmsClient jmsClient;
    @Inject
    private JSONUtil jsonUtil;

    static final String[] RESPONSE_FIELDS = {
            "id",
            "deviceText",
            "orgID",
            "meId",
            "meEcnId",
            "meGuid",
            "manufOrgName",
            "equipmentManufacturer",
            "manufacturer",
            "commonModel",
            "nameplateModel",
            "nameplateModel",
            "meMfgSerialId",
            "itemId",
            "mtfOrgID",
            "mtfOrgNM",
            "siteDodaac",
            "deleteInd",
            "custOrgNM",
            "custOrgId",
            "pltPermntLocTx",
            "eqptOwnershipDesc",
            "eqpmtOwnerTypCd",
            "assmDescrDetail",
            "assmNumDetail",
            "acquisitionDate",
            "maOrgNm",
            "schedTeamName",
            "unschedTeamName",
            "contractor",
            "eiAccntblCd",
            "eiMaintReqrCd",
            "isSentToEhr",
            "acquisitionCost",
            "custodianName",
            "notes",
            "locationInventory",
            "maintenance",
            "product",
            "maintenance",
            "maintActivityOrgNm",
            "isEhrEnabled",
            "_id"
    };

    static final String[] SEARCH_FIELDS = {
            "_searchall"
    };

    static final List<String> NUMERIC_FIELDS;
    static final List<SortField> SORT_FIELDS;

    static {
        SORT_FIELDS = new ArrayList<>();

        NUMERIC_FIELDS = new ArrayList<>();
        NUMERIC_FIELDS.add("acquisitionCost");
        NUMERIC_FIELDS.add("eqpmtOwnerTypCd");
        NUMERIC_FIELDS.add("isEhrEnabled");
    }

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = equipmentRecordDao;
    }

    public DmlesSearchRequest buildEquipmentSearchRequest(SearchInputEquipmentRecord searchInputEquipmentRecord) {
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();

        if (searchInputEquipmentRecord != null) {
            List<RequestFilter> filters = new ArrayList<>();
            if (searchInputEquipmentRecord.filters != null) {
                for (RequestFilter f : searchInputEquipmentRecord.filters) {
                    filters.add(f);
                }
            }

            // append the appropriate filters for orgId/dodaac
            if (!filters.isEmpty()) {
                // see if there is already a filter for orgId/siteDodaac passed in from the user (if so, search for that specific orgId)
                boolean filterExists = this.doesFilterExist(filters, "siteDodaac");
                if (!filterExists) {
                    // there is no search clause for siteDodaac/orgId, so append all of the orgIds that this user can see
                    createDodaacFilter(filters, searchInputEquipmentRecord.orgIds);
                }
            } else {
                // there is no search clause for siteDodaac/orgId, append all that apply to this user
                createDodaacFilter(filters, searchInputEquipmentRecord.orgIds);
            }

            searchRequest.queryString = searchInputEquipmentRecord.queryString;
            searchRequest.filters = filters;
            searchRequest.searchWithinResults = searchInputEquipmentRecord.searchWithinResults;
            searchRequest.numericSearchSortFields = NUMERIC_FIELDS;
            searchRequest.responseFields = Arrays.asList(RESPONSE_FIELDS);
            searchRequest.aggregations = equipmentRecordAggregations.getAggregations();
            searchRequest.source = new DmlesSearchSource("equipmentrecords");
            if (searchInputEquipmentRecord.searchFields != null && searchInputEquipmentRecord.searchFields.size() > 0) {
                searchRequest.searchFields = searchInputEquipmentRecord.searchFields;
            } else {
                searchRequest.searchFields = Arrays.asList(SEARCH_FIELDS);
            }
            searchRequest.sortFields = SORT_FIELDS;
            if (searchInputEquipmentRecord.operator == null) {
                searchRequest.searchOperator = ESearchOperator.AND;
            } else {
                searchRequest.searchOperator = ESearchOperator.getValue(searchInputEquipmentRecord.operator);
            }
            searchRequest.wholeWordsOnly = false;
            searchRequest.trailingWildcardOnly = true;
            searchRequest.escapeSpecialCharacters = false;
            searchRequest.resultSetOffset = 0;
            searchRequest.resultSetSize = 500;
        }
        return searchRequest;
    }

    boolean doesFilterExist(List<RequestFilter> filters, String field) {
        boolean found = false;
        if (filters != null && !filters.isEmpty()) {
            for (RequestFilter filter : filters) {
                if (filter.fieldValues != null) {
                    for (FilterElement element : filter.fieldValues) {
                        if (element.field.equalsIgnoreCase(field)) {
                            found = true;
                            break;
                        }
                    }
                }
            }
        }
        return found;
    }

    void createDodaacFilter(List<RequestFilter> filters, List<String> orgIds) {
        if (orgIds != null && !orgIds.isEmpty() && filters != null) {
            filters.add(createRequestFilter("siteDodaac", orgIds, "or"));
        }
    }

    RequestFilter createRequestFilter(String field, List<String> values, String operator) {
        RequestFilter filter = new RequestFilter();
        filter.operator = operator;
        filter.fieldValues = new ArrayList<>();
        for (String value : values) {
            FilterElement filterElement = new FilterElement();
            filterElement.field = field;
            filterElement.value = value;
            filter.fieldValues.add(filterElement);
        }
        return filter;
    }

    public EquipmentRecord getDmlssEquipmentRecord(String dodaac, int meId) {
        List<EquipmentRecord> recordsFound = equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId);
        EquipmentRecord returnRecord = new EquipmentRecord();
        if (!recordsFound.isEmpty()) {
            returnRecord = recordsFound.get(0);
        } else {
            logger.error("Mongo and Elastic DB's are out of sync. Doddac: " + dodaac + " meId: " + meId);
        }
        return returnRecord;
    }

    String getEcnByMeId(String dodaac, int meId) {
        String ecn = "";
        List<EquipmentRecord> recordsFoundSystemId = equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId);
        if (!recordsFoundSystemId.isEmpty()) {
            EquipmentRecord returnRecordSystemId = recordsFoundSystemId.get(0);
            ecn = returnRecordSystemId.meEcnId;
        }

        return ecn;
    }

    public EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats(List<String> siteDodaacs) {
        return equipmentRecordDao.getDmlssEquipRecordDashboardStats(siteDodaacs);
    }

    public EquipmentRecord getSiteEquipmentRecordByEcnAndCustomerId(String ecn, String customerId, String organizationId) {
        EquipmentRecord result = null;

        List<EquipmentRecord> recordsFound = equipmentRecordDao.findRecordByEcnAndCustomerId(organizationId, ecn, customerId);

        if (!recordsFound.isEmpty()) {
            EquipmentRecord returnRecord = recordsFound.get(0);
            result = returnRecord;
        }
        return result;
    }

    public EhrEquipmentSynchronizationSearchResult searchDmlssEquipmentRecords(String siteOrgId,
                                                                               String customerOrgId,
                                                                               String enterpriseProductIdentifierFilter,
                                                                               String descriptionFilter,
                                                                               String manufacturerFilter,
                                                                               String modelNumberFilter) {
        EhrEquipmentSynchronizationSearchResult result = new EhrEquipmentSynchronizationSearchResult();

        List<EquipmentRecord> recordList = equipmentRecordDao.search(siteOrgId,
                customerOrgId,
                enterpriseProductIdentifierFilter,
                descriptionFilter,
                manufacturerFilter,
                modelNumberFilter);
        if ((recordList != null) && (!recordList.isEmpty())) {
            result.equipmentSyncRecords = recordList;
        }
        return result;
    }

    protected List<EhrEquipmentRecord> convert(List<EquipmentRecord> equipmentRecordList) {
        List<EhrEquipmentRecord> results = new ArrayList<>();

        for (EquipmentRecord equipmentRecord : equipmentRecordList) {
            EhrEquipmentRecord convertedRecord = convert(equipmentRecord);
            results.add(convertedRecord);
        }
        return results;
    }

    protected EhrEquipmentRecord convert(EquipmentRecord equipmentRecord) {
        EhrEquipmentRecord convertedRec = null;

        if (equipmentRecord != null) {
            convertedRec = new EhrEquipmentRecord();

            convertedRec.id = equipmentRecord.getId();
            convertedRec.itemId = equipmentRecord.itemId;
            convertedRec.siteDoDDAC = equipmentRecord.siteDodaac;
            convertedRec.mtfOrgID = equipmentRecord.mtfOrgID;
            convertedRec.orgID = equipmentRecord.orgID;
            convertedRec.deviceText = equipmentRecord.deviceText;
            convertedRec.meMfgSerialId = equipmentRecord.meMfgSerialId;
            convertedRec.meDownStatusCd = equipmentRecord.meDownStatusCd;
            convertedRec.equipAccountingStatusCd = equipmentRecord.equipAccountingStatusCd;
            convertedRec.meAtsStatusCd = equipmentRecord.meAtsStatusCd;
            convertedRec.meAtsStatusTx = equipmentRecord.meAtsStatusTx;
            convertedRec.meEcnId = equipmentRecord.meEcnId;
            convertedRec.meGuid = equipmentRecord.meGuid;

            convertedRec.product = new ArrayList<>();
            for (Product prod : equipmentRecord.product) {
                EhrEquipmentProduct convertedProd = new EhrEquipmentProduct();
//                convertedProd.meId = prod.meId;
//                convertedProd.ecn = prod.ecn;
//                convertedProd.nameplateModel = prod.nameplateModel;
                convertedProd.commonModel = prod.commonModel;
                convertedProd.deviceCode = prod.deviceCode;
                convertedProd.deviceText = prod.deviceText;
                convertedProd.deviceClassCode = prod.deviceClassCode;
                convertedProd.deviceClassText = prod.deviceClassText;
                convertedProd.shortItemDescription = prod.shortItemDescription;
                convertedProd.longItemDescription = prod.longItemDescription;
//                convertedProd.itemId = prod.itemId;
//                convertedProd.nsn = prod.nsn;
                convertedProd.manufacturer = prod.manufacturer;
//                convertedProd.productSeqId = prod.productSeqId;
                convertedRec.product.add(convertedProd);
            }
        }
        return convertedRec;
    }

    public List<EquipmentRecord> getDmlssEquipmentByEntProdId(String enterpriseProductIdentifier) {
        return equipmentRecordDao.getDmlssEquipmentByEntProdId(enterpriseProductIdentifier);
    }

    public EquipmentRecord findById(String id) {
        return equipmentRecordDao.findById(id);
    }

    public List<EquipmentRecord> addRecords(List<EquipmentRecord> recordsToAdd) {
        List<EquipmentRecord> addedRecords = new ArrayList<>();
        for (EquipmentRecord record : recordsToAdd) {
            EquipmentRecord addedRecord = addRecord(record);
            addedRecords.add(addedRecord);
        }
        return addedRecords;
    }

    public EquipmentRecord addRecord(EquipmentRecord rec) {
        rec.ehrAddedDate = new Date();
        return equipmentRecordDao.insert(rec);
    }

    public EquipmentRecord updateRecord(EquipmentRecord recordToUpdate) {
        // TODO: This comented line needs to be research such that it can be removed or corrected.
        // The "modifiedDate" referenced here would have been the _metadata modified date and shouldn't be manually set.
//        recordToUpdate.modifiedDate = convertUpdateDate(recordToUpdate.dmlesModifiedDate);

        return equipmentRecordDao.update(recordToUpdate);
    }

    public List<EquipmentCatalogItem> getEquipmentCatalogItems(EhrSiteCustomer customer,
                                                               EEquipmentCatalogType type) {
        List<EquipmentRecord> records = equipmentRecordDao.findBySiteCustOrg(customer.siteOrgId, customer.customerOrgId);
        List<EquipmentCatalogItem> items = convertEquipmentCatalogItems(records, type, customer);
        return items;
    }


    public List<EquipmentCatalogItem> getEquipmentMasterSupplyCatalogDelta(EhrSiteCustomer customer,
                                                                           EEquipmentCatalogType catType) {

        Date lastDate = customer.ehrLastEquipmentSyncDate;
        List<EquipmentRecord> records =
                equipmentRecordDao.findDeltaBySiteCustOrg(customer.siteOrgId, customer.customerOrgId, lastDate);
        List<EquipmentCatalogItem> items = convertEquipmentCatalogItems(records, catType, customer);

        return items;
    }

    List<EquipmentCatalogItem> convertEquipmentCatalogItems(List<EquipmentRecord> records,
                                                            EEquipmentCatalogType catType,
                                                            EhrSiteCustomer customer) {

        List<EquipmentCatalogItem> items = new ArrayList<>();
        for (EquipmentRecord record : records) {
            EquipmentCatalogItem item = new EquipmentCatalogItem();
            if (StringUtil.isEmptyOrNull(record.enterpriseProductIdentifier)) {
                item.itemID = record.itemId + " " + record.siteDodaac;
            } else {
                item.itemID = record.enterpriseProductIdentifier;
            }
            item.unspscCode = null;
            item.siteInfoList = getSiteInfoList(record);

            if (StringUtil.isEmptyOrNull(record.ehrPreviousEnterpriseProductIdentifier)) {
                if (StringUtil.isEmptyOrNull(record.enterpriseProductIdentifier)) {
                    item.previousItemID = item.itemID;
                } else {
                    item.previousItemID = record.enterpriseProductIdentifier;
                }
            } else {
                item.previousItemID = record.ehrPreviousEnterpriseProductIdentifier;
            }

            if (record.abiCatalogRecordRef != null) {
                item.manufacturer = record.abiCatalogRecordRef.manufacturer;
                item.manufacturerPartNo = record.abiCatalogRecordRef.manufacturerCatalogNumber;
                item.modelNumber = record.abiCatalogRecordRef.commonModel;
                item.shortDescription = record.abiCatalogRecordRef.shortItemDescription;
                item.longDescription = record.abiCatalogRecordRef.longItemDescription;
                item.equipmentDescription = record.abiCatalogRecordRef.deviceText;
                item.deviceCode = record.abiCatalogRecordRef.deviceCode;
                item.deviceClassCode = record.abiCatalogRecordRef.deviceClassCode;
                item.deviceClassText = record.abiCatalogRecordRef.deviceClassText;
            } else if (record.product != null && record.product.size() > 0) {
                Product product = record.product.get(0);
                item.manufacturer = product.manufacturer;

                if (StringUtil.isEmptyOrNull(product.nameplateModel)) {
                    item.manufacturerPartNo = "UNKNOWN";
                } else {
                    item.manufacturerPartNo = product.nameplateModel;
                }

                item.modelNumber = product.commonModel;
                item.shortDescription = product.shortItemDescription;
                item.longDescription = product.longItemDescription;
                item.equipmentDescription = product.deviceText;
                item.deviceCode = product.deviceCode;
                item.deviceClassCode = product.deviceClassCode;
                item.deviceClassText = product.deviceClassText;
            }
            item.deltaType = ehrUtility.determineEquipmentItmeDeltaType(record, customer.ehrLastEquipmentSyncDate);
            EquipmentItemSiteInfo siteInfo = getSiteInfo(record, customer, catType);
            item.siteInfoList.add(siteInfo);
            items.add(item);
        }
        return items;
    }

    EquipmentItemSiteInfo getSiteInfo(EquipmentRecord record, EhrSiteCustomer customer, EEquipmentCatalogType catType) {
        EquipmentItemSiteInfo siteInfo = new EquipmentItemSiteInfo();
        siteInfo.equipmentSiteDodaac = customer.siteOrgId;
        siteInfo.customerAccountId = customer.customerOrgId;
        siteInfo.controlNumber = record.meGuid;
        siteInfo.serialNumber = record.meMfgSerialId;
        siteInfo.availableForService = "S".equals(record.equipAccountingStatusCd);
        if (EEquipmentCatalogType.EQUIPMENT_DELTA.equals(catType)) {
            siteInfo.siteInfoDeltaType = ehrUtility.determineSiteInfoDeltaType(record, customer.ehrLastEquipmentSyncDate);
        } else {
            siteInfo.siteInfoDeltaType = EEquipmentItemSiteInfoDeltaType.FULL;
        }
        return siteInfo;
    }

    List<EquipmentItemSiteInfo> getSiteInfoList(EquipmentRecord record) {
        List<EquipmentItemSiteInfo> list = new ArrayList<>();

        return list;
    }

    Date convertUpdateDate(String dateIn) {
        String[] split1 = dateIn.split(" ");
        String dateStr = split1[0];
        String dateFields[] = dateStr.split("/");

        String timeStr = split1[2];
        String timeFields[] = timeStr.split(":");

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, new Integer(dateFields[0]) - 1);
        cal.set(Calendar.DAY_OF_MONTH, new Integer(dateFields[1]));
        cal.set(Calendar.YEAR, new Integer(dateFields[2]));

        cal.set(Calendar.HOUR_OF_DAY, new Integer(timeFields[0]));
        cal.set(Calendar.MINUTE, new Integer(timeFields[1]));
        cal.set(Calendar.SECOND, new Integer(timeFields[2]));

        return cal.getTime();
    }

    public AbiCountAdjustment processEquipmentRecordEvent(EquipmentRecordResponseWrapper wrapper) {

        EquipmentRecord record = wrapper.record;
        Integer meId = record.meId;
        String siteDodaac = record.siteDodaac;

        List<EquipmentRecord> persistedEquipmentRecords = equipmentRecordDao.findBySiteMeId(siteDodaac, meId);

        AbiCountAdjustment response = wrapper.response;

        if (persistedEquipmentRecords.isEmpty()) {
            response = buildUpdateResponse(response, null, record);
            equipmentRecordDao.insert(record);
        } else {
            EquipmentRecord existing = persistedEquipmentRecords.get(0);
            populateEhrData(existing, record);
            populateEquipmentRecordData(existing, record);
            response = buildUpdateResponse(response, existing, record);
            equipmentRecordDao.update(record);
        }

        return response;
    }

    void populateEquipmentRecordData(EquipmentRecord existing, EquipmentRecord record) {
        record.setId(existing.getId());
        if (StringUtil.safeStringCompare(record.equipAccountingStatusCd, "S") == 0) {
            record.availableForService = true;
        }
        if (record.enterpriseProductIdentifier != null && !record.enterpriseProductIdentifier.equals(existing.enterpriseProductIdentifier)) {
            record.ehrPreviousEnterpriseProductIdentifier = existing.enterpriseProductIdentifier;
        }
    }

    void populateEhrData(EquipmentRecord existing, EquipmentRecord record) {

        if (existing != null &&
                existing.isEhrEnabled &&
                hasChanges(existing, record)) {
            handleAddedDeletedDates(existing, record);
            record.ehrPreviousEnterpriseProductIdentifier = existing.enterpriseProductIdentifier;
            // TODO:  this commented line needs addressed.  This would have been modified metadata which is not permitted.
            // If a separate field is required, it needs created.
            record.ehrModifiedDate = new Date();

        }
        if (existing != null &&
                existing.isEhrEnabled ){
            record.isEhrEnabled = existing.isEhrEnabled;
        }
    }

    void handleAddedDeletedDates(EquipmentRecord existing, EquipmentRecord record) {

        boolean isNewDeleted = StringUtil.isEmptyOrNull(record.deleteInd);
        boolean isExistingDeleted = existing.ehrDeletedDate != null;

        // carry existing addedDate unless it needs to be changed below
        record.ehrAddedDate = existing.ehrAddedDate;

        if (isNewDeleted) {
            if (isExistingDeleted) {
                record.ehrDeletedDate = existing.ehrDeletedDate;
            } else {
                record.ehrDeletedDate = new Date();
            }
        } else {
            if (isExistingDeleted) {
                record.ehrDeletedDate = null;
                record.ehrAddedDate = new Date();
            } else {
                record.ehrDeletedDate = null; // redundant but added for clarity
            }
        }
    }

    AbiCountAdjustment buildUpdateResponse(AbiCountAdjustment adj, EquipmentRecord existing, EquipmentRecord newRecord) {
        String newEcriGuid = newRecord.ecriProductId;
        boolean isNewRecordDeleted = "Y".equalsIgnoreCase(newRecord.deleteInd);

        String oldEcriGuid = null;
        boolean isOldRecordDeleted = false;

        if (existing != null) {
            oldEcriGuid = existing.ecriProductId;
            isOldRecordDeleted = "Y".equalsIgnoreCase(existing.deleteInd);
        }

        boolean incrementNewRecordCount = !StringUtil.isEmptyOrNull(newEcriGuid) && !isNewRecordDeleted;
        boolean decrementOldRecordCount = !StringUtil.isEmptyOrNull(oldEcriGuid) && isOldRecordDeleted;

        if (!(newEcriGuid != null && newEcriGuid.equals(oldEcriGuid)
                && incrementNewRecordCount == decrementOldRecordCount)) {
            if (incrementNewRecordCount) {
                adj.add(newEcriGuid, 1);
            }
            if (decrementOldRecordCount) {
                adj.add(oldEcriGuid, -1);
            }
        }

        return adj;
    }

    protected boolean hasChanges(EquipmentRecord existing, EquipmentRecord record) {
        boolean hasChanges = false;

        if (areDifferent(existing.meMfgSerialId, record.meMfgSerialId)) {
            hasChanges = true;
        }

        if (existing.availableForService != record.availableForService) {
            hasChanges = true;
        }

        Product prod = existing.product.get(0);
        Product recordProd = record.product.get(0);

        if (areDifferent(prod.longItemDescription, recordProd.longItemDescription)) {
            hasChanges = true;
        }

        if (areDifferent(prod.shortItemDescription, recordProd.shortItemDescription)) {
            hasChanges = true;
        }

        if (areDifferent(prod.deviceText, recordProd.deviceText)) {
            hasChanges = true;
        }

        if (areDifferent(prod.manufacturer, recordProd.manufacturer)) {
            hasChanges = true;
        }

        if (areDifferent(prod.nameplateModel, recordProd.nameplateModel)) {
            hasChanges = true;
        }

        if (areDifferent(prod.commonModel, recordProd.commonModel)) {
            hasChanges = true;
        }
        if (areDifferent(existing.ehrPreviousEnterpriseProductIdentifier, record.ehrPreviousEnterpriseProductIdentifier)) {
            hasChanges = true;
        }

        if (areDifferent(existing.enterpriseProductIdentifier, record.enterpriseProductIdentifier)) {
            hasChanges = true;
        }

        return hasChanges;
    }

    protected Boolean areDifferent(String left, String right) {
        int result = StringUtil.safeStringCompare(left, right);
        return (result != 0);
    }


    public Long getSiteEquipmentRecordByMeId(String siteDoDAAC, String meID) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("DODAAC", siteDoDAAC);
        jsonObject.put("MEID", meID);
        String jsonString = jsonObject.toString();

        nifiManager.getEquipmentRecordFromDmlss(jsonString);

        return null;
    }

    public Long getSiteEquipmentRecordByItemId(String siteDoDAAC, String itemId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("DODAAC", siteDoDAAC);
        jsonObject.put("ItemID", itemId);
        String jsonString = jsonObject.toString();

        nifiManager.getEquipmentRecordFromDmlss(jsonString);

        return null;
    }

    public Long getSiteEquipmentRecordAfterDate(String siteDoDAAC, Date modifiedDate) {
        String dateString = DateUtil.getFriendlyDateString(modifiedDate);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("DODAAC", siteDoDAAC);
        jsonObject.put("ModifiedDate", dateString);
        String jsonString = jsonObject.toString();

        nifiManager.getEquipmentRecordFromDmlss(jsonString);
        return null;
    }

    public Map<String, Integer> syncEquipmentRecordCounts() {
        Map<String, Integer> ecriProductCounts = equipmentRecordDao.getEcriProductCounts();
        return ecriProductCounts;
    }

    public List<EquipmentRecord> getEquipmentRecordsForSiteCustomer(String siteId, String customerId) {
        return equipmentRecordDao.findBySiteCustOrg(siteId, customerId);
    }

    public List<EquipmentRecord> getEhrEquipmentRecords(EhrSearchCriteria ehrSearchCriteria) {
        return equipmentRecordDao.getEhrEquipmentRecords(ehrSearchCriteria);
    }

    public EquipmentRecord setEquipmentEhrEnabled(String id, boolean isEhrEnabled) {
        CurrentUserBtRef cu = getCurrentUser();
        equipmentRecordDao.setEquipmentEhrEnabled(id, isEhrEnabled, cu.fullName);
        return findById(id);

    }

    public List<SiteEquipment> getSiteEquipmentByEcriGuid(String ecriGuid) {
        List<EquipmentRecord> results = equipmentRecordDao.getByEcriGuid(ecriGuid);
        List<SiteEquipment> siteEquipmentList = results.stream().map(er->convertEquipmentRecordToSiteEquipment(er)).collect(Collectors.toList());
        return siteEquipmentList;
    }

    private SiteEquipment convertEquipmentRecordToSiteEquipment(EquipmentRecord equipmentRecord){
        SiteEquipment siteEquipment = new SiteEquipment();

        siteEquipment.siteDodaac = equipmentRecord.siteDodaac;
        siteEquipment.siteName = equipmentRecord.mtfOrgNM;
        siteEquipment.guid = equipmentRecord.meGuid;
        siteEquipment.systemId = equipmentRecord.systemId;
        siteEquipment.systemType = equipmentRecord.systemType;
        siteEquipment.accessControlNumber = equipmentRecord.accessControlNumber;
        siteEquipment.ehrIndicator = equipmentRecord.sendToEhr;
        siteEquipment.acquisitionCost = equipmentRecord.totalAqcCost;
        siteEquipment.acquisitionDate = equipmentRecord.acquisitionDate;

        if (equipmentRecord.product != null && equipmentRecord.product.size() > 0){
            Product product = equipmentRecord.product.get(0);
            siteEquipment.equipmentManufacturer = product.equipmentManufacturer;
            siteEquipment.commonModel = product.commonModel;
            siteEquipment.federalSupplyClass = product.federalSupplyClass;
            siteEquipment.shortItemDescription = product.shortItemDescription;
            siteEquipment.longItemDescription = product.longItemDescription;
            siteEquipment.nsn = product.nsn;
            siteEquipment.manufacturer = product.manufacturer;
            siteEquipment.commodityClass = product.commodityClass;
            siteEquipment.supplierName = product.supplierName;
            siteEquipment.sosTypeCode = product.sosTypeCode;
            siteEquipment.networkConnectionType = product.networkConnectionType;
            siteEquipment.networkConnected = product.networkConnected;
            siteEquipment.meId = product.meId;
            siteEquipment.ecn = product.ecn;
            siteEquipment.nameplateModel = product.nameplateModel;
        }
        siteEquipment.deviceCode = equipmentRecord.deviceCode;
        siteEquipment.deviceText = equipmentRecord.deviceText;
        siteEquipment.deviceClassCode = equipmentRecord.deviceClassCode;
        siteEquipment.deviceClassText = equipmentRecord.deviceClassText;
        siteEquipment.itemSerial = equipmentRecord.itemSerial;
        siteEquipment.itemId = equipmentRecord.itemId;
        siteEquipment.productSeqId = ""; //?
        siteEquipment.preferredProductSeqId = 0 ; //?
        siteEquipment.enterpriseProductIdentifier = equipmentRecord.enterpriseProductIdentifier;
        siteEquipment.manufacturerCatalogNumber = equipmentRecord.ecriManufCatNum;

        return siteEquipment;
    }

    public void updateAbiCatalogRefs(ABiCatalogRecordRef aBiCatalogRecordRef) {
        List<EquipmentRecord> equipmentRecords = equipmentRecordDao.findByAbiCatalogRef(aBiCatalogRecordRef.getId());
        for (EquipmentRecord equipmentRecord : equipmentRecords) {
            equipmentRecord.abiCatalogRecordRef = aBiCatalogRecordRef;
            if (equipmentRecord.isEhrEnabled) {
                equipmentRecord.ehrModifiedDate = new Date();
            }
            equipmentRecordDao.update(equipmentRecord);
        }
    }

    public List<DmlssLink> getECRIEquipItems(String dodaac) {
        List<EquipmentRecord> equipmentRecords = equipmentRecordDao.getEquipItemDetails(dodaac);
        List<DmlssLink> dmlssLinkList = new ArrayList<>();
        for (EquipmentRecord equipmentRecord:equipmentRecords){
            DmlssLink dmlssLink = new DmlssLink();
            dmlssLink.itemSerial = equipmentRecord.itemSerial;
            dmlssLink.enterpriseItemIdentifier = equipmentRecord.siteDodaac+equipmentRecord.itemId;
            dmlssLink.enterpriseProductIdentifier = equipmentRecord.abiCatalogRecordRef.enterpriseProductIdentifier;

            if (dmlssLinkList.stream().noneMatch(c -> c.itemSerial.equals(dmlssLink.itemSerial) && c.enterpriseItemIdentifier.equals(dmlssLink.enterpriseItemIdentifier))) {
                dmlssLinkList.add(dmlssLink);
            }
        }
        return dmlssLinkList;
    }
}

