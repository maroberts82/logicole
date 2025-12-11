package logicole.servers.asset.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.management.AccountingStatus;
import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetBusinessEvent;
import logicole.common.datamodels.asset.management.AssetLossBusinessEvent;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetTransferBusinessEvent;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.asset.management.DurableItemRenewalInformation;
import logicole.common.datamodels.asset.management.DurableItemsOnLoan;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.asset.management.ELossFormNumber;
import logicole.common.datamodels.asset.management.EquipmentItemRenewalInformation;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.asset.management.MEEquipmentType;
import logicole.common.datamodels.asset.management.MELossRequest;
import logicole.common.datamodels.asset.management.MedicalEquipmentGainDTO;
import logicole.common.datamodels.asset.management.MedicalEquipmentSearchResults;
import logicole.common.datamodels.asset.management.METransferRequest;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoan;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoanRef;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoanSearchResults;
import logicole.common.datamodels.asset.management.MedicalEquipmentItemsOnLoan;
import logicole.common.datamodels.asset.management.Ownership;
import logicole.common.datamodels.asset.management.TransactionReason;
import logicole.common.datamodels.asset.management.TransactionReasonRef;
import logicole.common.datamodels.asset.management.dropDownFeeders.MEConditionEntry;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.asset.dao.*;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@ApplicationScoped
public class MedicalEquipmentManager extends BaseAssetManager {

    private static final String ASSET_DATABASE = "asset";

    @Inject
    private SearchHelper searchHelper;
    @Inject
    private AssetHelper assetHelper;
    @Inject
    private AssetDao assetDao;
    @Inject
    private AccountingStatusDao accountingStatusDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private DurableItemsOnLoanDao durableItemsOnLoanDao;
    @Inject
    private ManufacturerDao manufacturerDao;
    @Inject
    private MedicalEquipmentAssetLoanDao medicalEquipmentAssetLoanDao;
    @Inject
    private MEConditionDao meConditionDao;
    @Inject
    private MedicalEquipmentDao medicalEquipmentDao;
    @Inject
    private MedicalEquipmentSoftwareDao medicalEquipmentSoftwareDao;
    @Inject
    private MedicalEquipmentItemsOnLoanDao medicalEquipmentItemsOnLoanDao;
    @Inject
    private MEEquipmentTypeDao meEquipmentTypeDao;
    @Inject
    private OwnershipDao ownershipDao;
    @Inject
    private CustodianDao custodianDao;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private TransactionReasonDao transactionReasonDao;

    @Override
    @PostConstruct
    public void postConstruct() {
        setDatabaseProperties(ASSET_DATABASE);
    }

    public MedicalEquipmentAssetLoan addDurableItemsToLoan(String loanId, List<DurableItemsOnLoan> durableItemsList) {
        MedicalEquipmentAssetLoanRef loanRef = medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRefById(loanId);

        for (DurableItemsOnLoan durableItem : durableItemsList) {
            durableItem.equipmentLoanRef = loanRef;
            durableItemsOnLoanDao.save(durableItem);
        }

        return medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRecordById(loanId);
    }

    public MedicalEquipmentAssetLoan addEquipmentItemsToLoan(String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsList) {
        MedicalEquipmentAssetLoanRef loanRef = medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRefById(loanId);

        for (MedicalEquipmentItemsOnLoan equipmentItem : equipmentItemsList) {
            medicalEquipmentDao.updateMedicalEquipmentAssetLoanRef(equipmentItem.assetRef.id, loanRef);
            equipmentItem.equipmentLoanRef = loanRef;
            medicalEquipmentItemsOnLoanDao.save(equipmentItem);
        }

        return medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRecordById(loanId);
    }

    public MedicalEquipmentAssetLoan addMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentAssetLoanDao.addMedicalEquipmentAssetLoanNote(loanId, note);
    }

    public boolean doesCustomerHaveAccountableEquipment(String customerId) {
        return medicalEquipmentDao.doesCustomerHaveAccountableEquipment(customerId);
    }

    public List<DurableItemsOnLoan> getDurableItemsByLoanId(String loanId) {
        return durableItemsOnLoanDao.getDurableItemsByLoanId(loanId);
    }

    public List<MedicalEquipmentItemsOnLoan> getEquipmentItemsByLoanId(String loanId) {
        return medicalEquipmentItemsOnLoanDao.getEquipmentItemsByLoanId(loanId);
    }

    public List<Asset> getEquipmentItemsWithNoLoanId(String customerId) {
        return medicalEquipmentDao.getEquipmentItemsWithNoLoanId(customerId);
    }

    public List<Manufacturer> getManufacturersByOrgIds(List<String> organizationIds) {
        return manufacturerDao.getManufacturersByOrgIds(organizationIds);
    }

    public SearchResult<MedicalEquipmentAssetLoanSearchResults> getMedicalEquipmentLoanSearchResults(SearchInput searchInput) {
        SearchResult<MedicalEquipmentAssetLoanSearchResults> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("medicalEquipmentAssetLoanTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("medicalEquipmentAssetLoanTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("medicalEquipmentAssetLoanTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("medicalEquipmentAssetLoanTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("medicalEquipmentAssetLoanTextSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(assetHelper.getConfigValue("searchResultLimit"));

        List<Document> returnDocuments = medicalEquipmentAssetLoanDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MedicalEquipmentAssetLoanSearchResults.class, searchResult);

        return searchResult;
    }

    public SearchResult<MedicalEquipmentSearchResults> getMEAssetSearchResults(SearchInput searchInput) {
        SearchResult<MedicalEquipmentSearchResults> searchResult = new SearchResult<>();
        AtomicBoolean includesAcquisitionCostSearch = new AtomicBoolean(false);

        if (!searchInput.searchCriteria.isEmpty()) {
            for (SearchCriterion criteria : searchInput.searchCriteria) {
                if (criteria.propName.equals("acquisitionCost")) {
                    includesAcquisitionCostSearch.set(true);
                    break;
                }
            }
        }

        if ( StringUtil.isEmptyOrNull( searchInput.searchText) && !includesAcquisitionCostSearch.get())
            return searchResult;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("meAssetTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("meAssetTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("meAssetTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("meAssetTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("meAssetTextSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(assetHelper.getConfigValue("searchResultLimit"));

        searchInput.searchCriteria.add(assetHelper.createSearchCriterionForAssetType(EAssetType.MEDICAL_EQUIPMENT));

        List<Document> returnDocuments = assetDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MedicalEquipmentSearchResults.class, searchResult);

        return searchResult;
    }

    public List<Asset> gainMedicalEquipment(MedicalEquipmentGainDTO medicalEquipmentGainDTO) {
        TransactionReason transactionReason = transactionReasonDao.findById(medicalEquipmentGainDTO.transactionReasonId);
        if (transactionReason == null) {
            throw new ApplicationException("Transaction reason is invalid");
        }
        // TODO: Create 1 transaction record for all ECNs gained instead of creating separate ones
        List<Asset> gainedAssets = new ArrayList<>();
        medicalEquipmentGainDTO.assetList.forEach(asset -> {
            asset.identifier = generateEcn(asset.managedByNodeRef.getId());
            createBusinessEvent(asset, EBusinessEventType.GAIN, transactionReason, medicalEquipmentGainDTO.remarks);
            gainedAssets.add(medicalEquipmentDao.save(asset));
        });
        return gainedAssets;
    }

    public String generateEcn(String siteOrgId) {
        List<Asset> assets = medicalEquipmentDao.getMEWithHighestEcnBySite(siteOrgId);
        Integer ecn = 0;
        if (!assets.isEmpty()) {
            ecn = Integer.valueOf(assets.get(0).identifier); // TODO: Handle ecns with characters
        }
        return String.format("%06d", ecn + 1);
    }

    public String generateMedicalEquipmentLoanIdentifier(String siteOrgId) {
        List<MedicalEquipmentAssetLoan> loans = medicalEquipmentAssetLoanDao.getMELoanWithHighestIdentifierBySite(siteOrgId);
        Integer loanIdentifier = 0;
        if (!loans.isEmpty()) {
            loanIdentifier = Integer.valueOf(loans.get(0).loanIdentifier);
        }
        return String.format("%06d", loanIdentifier + 1);
    }

    public List<AccountingStatus> getAccountingStatus() {
        return accountingStatusDao.getAllAccountingStatusRecords();
    }

    public Custodian getCustodianByCustomerId(String customerId) {
        return custodianDao.getCustodianByCustomerId(customerId);
    }

    public MedicalEquipmentAssetLoan getMedicalEquipmentAssetLoanRecordById(String id) {
        return this.medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRecordById(id);
    }

    public Asset getMedicalEquipmentByECN(String ecn, String siteOrgId) {
        return this.medicalEquipmentDao.getMEByECNAndSite(ecn, siteOrgId);
    }

    public Asset getMedicalEquipmentBySerial(String serialNumber, String siteOrgId, String nameplateModel, String manufactureId) {
        return medicalEquipmentDao.getMedicalEquipmentBySerial(serialNumber, siteOrgId, nameplateModel, manufactureId);
    }

    public List<MEConditionEntry> getMEConditions() {
        return meConditionDao.getAllMEConditionRecords();
    }

    public List<String> getLossFormNumbers() {
        return ELossFormNumber.getDisplayTextList();
    }

    public List<MEEquipmentType> getMEEquipmentTypes() {
        return meEquipmentTypeDao.getAllMEEquipmentTypeRecords();
    }

    public List<Ownership> getOwnership() {
        return ownershipDao.getAllOwnershipRecords();
    }

    public List<AssetRef> getSystemECNList(String siteOrgId) {
        return medicalEquipmentDao.getSystemECNList(siteOrgId);
    }

    public MedicalEquipmentAssetLoan removeMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentAssetLoanDao.removeMedicalEquipmentAssetLoanNote(loanId, note);
    }

    public void renewDurableItemsOnLoan(DurableItemRenewalInformation durableItemRenewalInformation) {
        Integer additionalRenewalDays = durableItemRenewalInformation.additionalRenewalDays;
        Date currentRenewalDate;

        for (String durableItemId : durableItemRenewalInformation.durableItemIdsToRenewList) {
            currentRenewalDate = getDurableItemRenewalDateById(durableItemId);
            durableItemsOnLoanDao.renewDurableItemsOnLoan(durableItemId, additionalRenewalDays, currentRenewalDate);
        }
    }

    public MedicalEquipmentAssetLoan returnDurableItemsFromLoan(String loanId, List<DurableItemsOnLoan> durableItemsOnLoanList) {
        for (DurableItemsOnLoan durableItem : durableItemsOnLoanList) {
            durableItemsOnLoanDao.deleteById(durableItem.getId());
        }

        return medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRecordById(loanId);
    }

    public void renewEquipmentItemsOnLoan(EquipmentItemRenewalInformation equipmentItemRenewalInformation) {
        Integer additionalRenewalDays = equipmentItemRenewalInformation.additionalRenewalDays;
        Date currentRenewalDate;

        for (String equipmentId : equipmentItemRenewalInformation.equipmentItemsIdsToRenewList) {
            currentRenewalDate = getEquipmentItemRenewalDateById(equipmentId);
            medicalEquipmentItemsOnLoanDao.renewEquipmentItemsOnLoan(equipmentId, additionalRenewalDays, currentRenewalDate);
        }
    }

    public MedicalEquipmentAssetLoan returnEquipmentItemsFromLoan(String loanId, List<MedicalEquipmentItemsOnLoan> equipmentItemsToReturnList) {
        for (MedicalEquipmentItemsOnLoan equipmentItem : equipmentItemsToReturnList) {
            medicalEquipmentDao.deleteMedicalEquipmentAssetLoanRef(equipmentItem.assetRef.id);
            medicalEquipmentItemsOnLoanDao.deleteById(equipmentItem.getId());
        }

        return medicalEquipmentAssetLoanDao.getMedicalEquipmentAssetLoanRecordById(loanId);
    }

    public Asset saveGeneralInformation(Asset asset) {
       return medicalEquipmentDao.saveGeneralInformation(asset);
    }

    public Asset saveLocationInformation(String id, LocationInformation locationInformation) {
        return assetDao.saveLocationInformation(id, locationInformation);
    }

    public Asset saveMEAssetWarranty(String id, AcquisitionInformation acquisitionInformation) {
        int partsCalendarType = getCalendarType(acquisitionInformation.warranty.warrantyPartsCalendarType);
        int laborCalendarType = getCalendarType(acquisitionInformation.warranty.warrantyLaborCalendarType);
        if (partsCalendarType > 0
                && acquisitionInformation.warranty.warrantyBeginDate != null
                && acquisitionInformation.warranty.warrantyPartsDuration != null) {
            acquisitionInformation.warranty.warrantyPartsEndDate = dateUtil.manipulateDate(
                    acquisitionInformation.warranty.warrantyBeginDate,
                    partsCalendarType,
                    acquisitionInformation.warranty.warrantyPartsDuration);
        } else {
            acquisitionInformation.warranty.warrantyPartsEndDate = null;
        }
        if (laborCalendarType > 0
                && acquisitionInformation.warranty.warrantyBeginDate != null
                && acquisitionInformation.warranty.warrantyLaborDuration != null) {
            acquisitionInformation.warranty.warrantyLaborEndDate = dateUtil.manipulateDate(
                    acquisitionInformation.warranty.warrantyBeginDate,
                    laborCalendarType,
                    acquisitionInformation.warranty.warrantyLaborDuration);
        } else {
            acquisitionInformation.warranty.warrantyLaborEndDate = null;
        }

        return assetDao.saveAssetWarranty(id, acquisitionInformation);
    }

    public Asset saveMedicalEquipment(Asset asset) {
        return assetDao.save(asset);
    }

    public MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoan(MedicalEquipmentAssetLoan loan) {
        return medicalEquipmentAssetLoanDao.save(loan);
    }

    public MedicalEquipmentAssetLoan saveMedicalEquipmentAssetLoanNote(String loanId, Note note) {
        return medicalEquipmentAssetLoanDao.saveMedicalEquipmentAssetLoanNote(loanId, note);
    }

    public MedicalEquipmentAssetLoan saveMedicalEquipmentLoanFromInformation(MedicalEquipmentAssetLoan loan) {
        return medicalEquipmentAssetLoanDao.update(loan);
    }

    public MedicalEquipmentAssetLoan saveMedicalEquipmentLoanToInformation(MedicalEquipmentAssetLoan loan) {
        return medicalEquipmentAssetLoanDao.update(loan);
    }

    public Asset saveOwnerCustodianInformation(Asset asset) {
        return assetDao.update(asset);
    }

    public Asset setMEAssetActive(String assetId) { return assetDao.updateIsActive(assetId, true); }

    public Asset setMEAssetInactive(String assetId) { return assetDao.updateIsActive(assetId, false); }

    public List<Asset> saveTransfer(METransferRequest meTransferRequest) {
        this.createTransferBusinessEvent(meTransferRequest);
        return medicalEquipmentDao.saveTransfer(meTransferRequest.ids, meTransferRequest.organizationRef, meTransferRequest.customerRef);
    }

    public List<Asset> saveLoss(MELossRequest meLossRequest) {
        this.createLossBusinessEvent(meLossRequest);
        return medicalEquipmentDao.saveActiveStatus(meLossRequest.ids, false);
    }

    private int getCalendarType(ECalendarType calendarType) {
        int type = 0;
        if (ECalendarType.DAYS.equals(calendarType)) {
            type = Calendar.DATE;
        } else if (ECalendarType.MONTHS.equals(calendarType)) {
            type = Calendar.MONTH;
        } else if (ECalendarType.YEARS.equals(calendarType)) {
            type = Calendar.YEAR;
        } else {
            type = -1;
        }
        return type;
    }

    private Asset createBusinessEvent(Asset asset, EBusinessEventType eventType, TransactionReason transactionReason, String remarks) {
        return businessEventProcessor.handleEvent(this, businessEventHistory -> {
            businessEventHistory.microservice = EMicroservice.Asset;
            businessEventHistory.businessEventType = eventType;
            businessEventHistory.documentId = asset.identifier; // TODO: Add document number generation
            businessEventHistory.itemRef = asset.itemRef;
            businessEventHistory.managedByNodeRef = asset.managedByNodeRef;

            AssetBusinessEvent event = new AssetBusinessEvent();
            event.customerRef = asset.medicalEquipmentAsset.customerRef;
            event.acquisitionCost = asset.acquisitionInformation.acquisitionCost;
            event.acquisitionDate = asset.acquisitionInformation.acquisitionDate;
            event.transactionReasonRef = transactionReason.getRef();
            event.remarks = remarks;
            businessEventHistory.assetBusinessEvent = event;
            return asset;
        });
    }

    private void createLossBusinessEvent(MELossRequest meLossRequest) {
        List<Asset> assets = assetDao.findByIds(meLossRequest.ids);
        for (Asset asset : assets) {
            businessEventProcessor.handleEvent(this, businessEventHistory -> {
                businessEventHistory.microservice = EMicroservice.Asset;
                businessEventHistory.businessEventType = EBusinessEventType.LOSS;
                businessEventHistory.documentId = asset.identifier;
                businessEventHistory.itemRef = asset.itemRef;
                businessEventHistory.managedByNodeRef = asset.managedByNodeRef;

                AssetBusinessEvent event = new AssetBusinessEvent();
                event.assetLossBusinessEvent = new AssetLossBusinessEvent();
                event.transactionReasonRef = meLossRequest.transactionReasonRef;
                event.assetLossBusinessEvent.formNumber = meLossRequest.formNumber;
                event.assetLossBusinessEvent.isTransportationRequired = meLossRequest.isTransportationRequired;
                event.assetLossBusinessEvent.receivingAgency = meLossRequest.receivingAgency;
                event.assetLossBusinessEvent.remarks = meLossRequest.remarks;
                event.assetLossBusinessEvent.routingIdentifierCode = meLossRequest.routingIdentifierCode;
                businessEventHistory.assetBusinessEvent = event;
                return asset;
            });
        }
    }

    private void createTransferBusinessEvent(METransferRequest meTransferRequest) {
        List<Asset> assets = assetDao.findByIds(meTransferRequest.ids);
        for (Asset asset : assets) {
            businessEventProcessor.handleEvent(this, businessEventHistory -> {
                businessEventHistory.microservice = EMicroservice.Asset;
                businessEventHistory.businessEventType = EBusinessEventType.TRANSFER;
                businessEventHistory.documentId = asset.identifier;
                businessEventHistory.itemRef = asset.itemRef;
                businessEventHistory.managedByNodeRef = asset.managedByNodeRef;

                AssetBusinessEvent event = new AssetBusinessEvent();
                event.assetTransferBusinessEvent = new AssetTransferBusinessEvent();
                event.transactionReasonRef = meTransferRequest.transactionReasonRef;
                event.assetTransferBusinessEvent.customer = meTransferRequest.customerRef;
                event.assetTransferBusinessEvent.organization = meTransferRequest.organizationRef;
                businessEventHistory.assetBusinessEvent = event;
                return asset;
            });
        }
    }

    public List<TransactionReasonRef> getTransactionReasonsByCode(String code) {
        List<TransactionReason> reasons = transactionReasonDao.getTransactionReasonsByCode(code);
        return reasons.stream().map(TransactionReason::getRef).collect(Collectors.toList());
    }

    public TransactionReasonRef getTransactionReasonByReasonCode(String reasonCode) {
        final var transactionReason =  transactionReasonDao.getTransactionReasonByReasonCode(reasonCode);
        return (transactionReason != null)
                ? transactionReason.getRef()
                : null;
    }

    public TransactionReason getTransactionReasonById(String id) {
        return transactionReasonDao.findById(id);
    }

    private Date getDurableItemRenewalDateById(String durableItemId) {
        return durableItemsOnLoanDao.getDurableItemRenewalDateById(durableItemId);
    }

    private Date getEquipmentItemRenewalDateById(String equipmentId) {
        return medicalEquipmentItemsOnLoanDao.getEquipmentItemRenewalDateById(equipmentId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch(refObjectName) {
            case "CustodianRef":
                CustodianRef custodianRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustodianRef.class);
                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    medicalEquipmentDao.removeCustodianRefs(custodianRef);
                } else {
                    medicalEquipmentDao.updateCustodianRefs(custodianRef);
                }
                break;
            case "ItemRef":
                ItemRef itemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ItemRef.class);
                id = itemRef.getId();
                count = medicalEquipmentDao.updateItemRefs(itemRef);
                logger.info("Updated {} {} in {} MedicalEquipment(s)", refObjectName, id, count);
                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = medicalEquipmentSoftwareDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MedicalEquipmentSoftware(s)", refObjectName, id, count);

                count = medicalEquipmentAssetLoanDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MedicalEquipmentAssetLoan(s)", refObjectName, id, count);

                count = medicalEquipmentDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MedicalEquipment(s)", refObjectName, id, count);

                break;
            case "UserProfileRef":
                UserProfileRef userProfileRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), UserProfileRef.class);
                id = userProfileRef.getId();
                count = custodianDao.updateUserProfileRefs(userProfileRef);
                logger.info("Updated {} {} in {} Consultant", refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }

    public List<Asset> getAvailableEquipment(String customerId) {
        return medicalEquipmentDao.getAvailableEquipment(getCurrentUser().currentOrgId, customerId);
    }
}