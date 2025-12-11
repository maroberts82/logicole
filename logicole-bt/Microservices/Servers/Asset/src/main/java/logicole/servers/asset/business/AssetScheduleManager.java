package logicole.servers.asset.business;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.BusinessContactBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.FundingSourceBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.QualityBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.Review;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleBusinessContact;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.asset.schedule.ScheduleSummary;
import logicole.common.datamodels.asset.schedule.bulk.BulkResponse;
import logicole.common.datamodels.asset.schedule.bulk.FailedItem;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.AssetConfigurationDao;
import logicole.servers.asset.dao.ScheduleDao;
import logicole.servers.asset.dao.ScheduleSummaryDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetScheduleManager extends BaseManager {

    private static final String OPEN_WORK_ORDER_FUTURE_DAYS_THRESHOLD = "openWorkOrderFutureDaysThreshold";
    private static final String NO_SCHEDULE_WITH_ID_FOUND = "Could not find Schedule with id of %s to update";
    private static final String UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE = "Unable to determine Data Reference event type (Delete or Update)";
    private static final String CONCAT_PERSONNEL_FULL_NAME = "{$concat: [\"$scheduleBusinessContact.personnel.contact.firstName\", \" \", \"$scheduleBusinessContact.personnel.contact.lastName\"]}";

    @Inject
    private ScheduleSummaryDao scheduleSummaryDao;
    @Inject
    private ScheduleDao scheduleDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    protected AssetConfigurationDao configurationDao;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;

    public SearchResult<ScheduleSummary> findSchedules(SearchInput searchInput) {
        SearchResult<ScheduleSummary> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceScheduleSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("maintenanceScheduleSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("maintenanceScheduleSearchTextFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("maintenanceScheduleSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("maintenanceScheduleSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        applyPersonnelFullNameFacetAndFilter(criteriaMap, facetCategoryMap);
        List<Document> returnDocuments = scheduleSummaryDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, ScheduleSummary.class, searchResult);

        return searchResult;
    }

    private void applyPersonnelFullNameFacetAndFilter(Map<String, SearchCategory> criteriaMap, Map<String, SearchCategory> facetCategoryMap) {
        SearchCategory facetCategory = facetCategoryMap.get("scheduleBusinessPersonnelFullName");
        SearchCategory criteria = criteriaMap.get("scheduleBusinessPersonnelFullName");

        if (facetCategory != null) {
            facetCategory.customizedBson = "{$project: {\"scheduleBusinessContact.personnel.contact\":  " +
                    CONCAT_PERSONNEL_FULL_NAME + "}}, {$sortByCount:\"$scheduleBusinessContact.personnel.contact\"}";
        }

        if (criteria != null) {
            criteria.customizedBson = "$expr: {$in: [" + CONCAT_PERSONNEL_FULL_NAME + ",[%s]]}";
        }
    }

    public ESearchEngine getScheduleSearchEngine() {
        String scheduleSearchEngine = getConfigValue("maintenanceScheduleSearchEngine");

        if (scheduleSearchEngine != null) {
            return searchHelper.getSearchEngine(scheduleSearchEngine);
        } else {
            return null;
        }
    }

    public Schedule findScheduleById(String id) {
        return scheduleDao.findById(id);
    }

    public ScheduleRef findScheduleRefById(String id) {
        return scheduleDao.findScheduleRefbyId(id);
    }

    public List<Schedule> findSchedulesByIds(List<String> ids) {
        return scheduleDao.findByIds(ids);
    }

    public Schedule saveNewSchedule(Schedule schedule) {
        calculateEstimatedCost(schedule);
        return scheduleDao.insert(schedule);
    }

    public List<Schedule> findBySiteDodaacAndDmlssScheduleSerial(String siteDodaac, Integer dmlssScheduleSerial) {
        return scheduleDao.findBySiteDodaacAndDmlssScheduleSerial(siteDodaac, dmlssScheduleSerial);
    }

    public List<Schedule> getSchedulesByBusinessContact(BusinessContact businessContact) {
        return scheduleDao.getSchedulesByBusinessContact(businessContact);
    }

    public Schedule updateScheduleDetail(Schedule s) {
        Schedule schedule = scheduleDao.findById(s.getId());
        if (schedule == null) {
            throw new ApplicationException(String.format(NO_SCHEDULE_WITH_ID_FOUND, s.getId()));
        }

        boolean needToRecalcEstimatedCost = checkIfCostRecalculationNeeded(schedule, s);
        schedule.maintenanceProcedureRef = s.maintenanceProcedureRef;
        schedule.scheduleBusinessContact = s.scheduleBusinessContact;
        if (needToRecalcEstimatedCost) {
            calculateEstimatedCost(schedule);
        }

        schedule.isQualityAssuranceRequired = s.isQualityAssuranceRequired;
        schedule.isQualityControlRequired = s.isQualityControlRequired;
        schedule.startDate = s.startDate;
        schedule.endDate = s.endDate;
        schedule.recurrence = s.recurrence;
        schedule.remarks = s.remarks;
        schedule.rosterInfoLocation = s.rosterInfoLocation;
        schedule.siteRef = s.siteRef;
        schedule.facilityRef = s.facilityRef;
        schedule.spaceRefs = s.spaceRefs;
        schedule.otherLocation = s.otherLocation;
        schedule.assetRefs = s.assetRefs;
        schedule.laborFunding = s.laborFunding;
        schedule.materialFunding = s.materialFunding;
        
        return scheduleDao.update(schedule);
    }

    public Schedule updateScheduleAssetRefs(Schedule s) {
        Schedule schedule = scheduleDao.findById(s.getId());

        if (schedule == null) {
            throw new ApplicationException(String.format(NO_SCHEDULE_WITH_ID_FOUND, s.getId()));
        }

        schedule.assetRefs = s.assetRefs;

        calculateEstimatedCost(schedule);
        return scheduleDao.update(schedule);
    }

    public boolean shouldWorkOrdersBeReplaced(Schedule s) {
        Schedule schedule = scheduleDao.findById(s.getId());

        if (schedule == null) {
            throw new ApplicationException(String.format(NO_SCHEDULE_WITH_ID_FOUND, s.getId()));
        }

        Date originalStartDate = schedule.startDate;
        Date originalEndDate = schedule.endDate;
        ERecurrenceType originalRecurrenceType = schedule.recurrence.recurrenceType;
        List<DayOfWeek> originalDaySelections = schedule.recurrence.selectedDaysOfWeek;

        return !Objects.equals(originalStartDate, s.startDate) || !Objects.equals(originalEndDate, s.endDate)
                || !Objects.equals(originalRecurrenceType, s.recurrence.recurrenceType)
                || !Objects.equals(originalDaySelections, s.recurrence.selectedDaysOfWeek);
    }

    public void deleteSchedule(String id) {
        scheduleDao.deleteById(id);
    }

    public List<Schedule> getSchedulesByAssetId(String assetId) {
        return scheduleDao.getSchedulesByAssetId(assetId);
    }

    public List<Schedule> getSchedulesByAssetGroupId(String assetGroupId) {
        return scheduleDao.getSchedulesByAssetGroupId(assetGroupId);
    }

    public List<Schedule> getSchedulesByAssetIds(List<String> assetIds) {
        return scheduleDao.getSchedulesByAssetIds(assetIds);
    }

    public boolean schedulesExistForMaintenanceProcedure(String maintenanceProcedureId) {
        return scheduleDao.schedulesExistForMaintenanceProcedure(maintenanceProcedureId);
    }

    public Schedule addNote(String id, Note note) {
        return scheduleDao.addNote(id, note);
    }

    public Schedule saveNote(String id, Note note) {
        return scheduleDao.saveNote(id, note);
    }

    public Schedule removeNote(String id, Note note) {
        return scheduleDao.removeNote(id, note);
    }

    public List<String> getScheduleIdsByMaintenanceProcedureId(String maintenanceProcedureId) {
        return scheduleDao.getScheduleIdsByMaintenanceProcedureId(maintenanceProcedureId);
    }

    public Schedule updateMaintenanceProcedureRef(String scheduleId, MaintenanceProcedureRef newMaintProcRef) {
        Schedule schedule = scheduleDao.findById(scheduleId);

        if (schedule == null) {
            throw new ApplicationException(String.format(NO_SCHEDULE_WITH_ID_FOUND, scheduleId));
        }

        schedule.maintenanceProcedureRef = newMaintProcRef;
        calculateEstimatedCost(schedule);
        return scheduleDao.update(schedule);
    }

    public void calculateEstimatedCost(Schedule schedule) {
        BigDecimal totalEstimatedLaborCost = getEstimatedLaborCost(schedule);
        BigDecimal totalEstimatedMaterialCost = getEstimatedMaterialCost(schedule);
        schedule.estimatedCost = new MonetaryValue(totalEstimatedLaborCost.add(totalEstimatedMaterialCost));
    }

    protected BigDecimal getEstimatedLaborCost(Schedule schedule) {
        BigDecimal totalEstimatedLaborCost;
        Float estimatedLaborCostPerAsset = schedule.maintenanceProcedureRef.estimatedLaborHours;
        if (estimatedLaborCostPerAsset != null && !ListUtil.isEmpty(schedule.assetRefs)) {
            MonetaryValue effectiveLaborRate = getEffectiveLaborRate(schedule.scheduleBusinessContact);
            if (effectiveLaborRate != null) {
                totalEstimatedLaborCost = BigDecimal.valueOf(estimatedLaborCostPerAsset.doubleValue())
                        .multiply(effectiveLaborRate.getBigDecimalVal())
                        .multiply(BigDecimal.valueOf(schedule.assetRefs.size()));
            } else {
                totalEstimatedLaborCost = BigDecimal.valueOf(0);
            }
        } else {
            totalEstimatedLaborCost = BigDecimal.valueOf(0);
        }
        return totalEstimatedLaborCost;
    }

    protected BigDecimal getEstimatedMaterialCost(Schedule schedule) {
        BigDecimal totalEstimatedMaterialCost;
        MonetaryValue estimatedMaterialCostPerAsset = schedule.maintenanceProcedureRef.estimatedMaterialCost;
        if (estimatedMaterialCostPerAsset != null && !ListUtil.isEmpty(schedule.assetRefs)) {
            totalEstimatedMaterialCost = BigDecimal.valueOf(estimatedMaterialCostPerAsset.getDoubleVal()).multiply(BigDecimal.valueOf(schedule.assetRefs.size()));
        } else {
            totalEstimatedMaterialCost = BigDecimal.valueOf(0);
        }
        return totalEstimatedMaterialCost;
    }

    private boolean checkIfCostRecalculationNeeded(Schedule schedule, Schedule updatedSchedule) {
        boolean retVal = false;
        if (schedule.estimatedCost == null) {
            retVal = true;
        } else {
            if (materialCostDifferent(schedule.maintenanceProcedureRef, updatedSchedule.maintenanceProcedureRef) ||
                    laborHoursDifferent(schedule.maintenanceProcedureRef, updatedSchedule.maintenanceProcedureRef) ||
                    laborRateDifferent(schedule.scheduleBusinessContact, updatedSchedule.scheduleBusinessContact)) {
                retVal = true;
            }
        }
        return retVal;
    }

    private boolean laborHoursDifferent(MaintenanceProcedureRef oldMaintProcRef, MaintenanceProcedureRef newMaintProcRef) {
        boolean retVal = true;
        Float oldHours = (oldMaintProcRef != null ? oldMaintProcRef.estimatedLaborHours : null);
        Float newHours = (newMaintProcRef != null ? newMaintProcRef.estimatedLaborHours : null);
        if ((oldHours == null && newHours == null) ||
                (oldHours != null && newHours != null && oldHours.compareTo(newHours) == 0)) {
            retVal = false;
        }
        return retVal;
    }

    private boolean materialCostDifferent(MaintenanceProcedureRef oldMaintProcRef, MaintenanceProcedureRef newMaintProcRef) {
        boolean retVal = true;
        MonetaryValue oldCost = (oldMaintProcRef != null ? oldMaintProcRef.estimatedMaterialCost : null);
        MonetaryValue newCost = (newMaintProcRef != null ? newMaintProcRef.estimatedMaterialCost : null);
        if ((oldCost == null && newCost == null) ||
                (oldCost != null && newCost != null && oldCost.compareTo(newCost) == 0)) {
            retVal = false;
        }
        return retVal;
    }

    boolean laborRateDifferent(ScheduleBusinessContact originalScheduleBusinessContact, ScheduleBusinessContact newScheduleBusinessContact) {
        MonetaryValue originalEffectiveLaborRate = getEffectiveLaborRate(originalScheduleBusinessContact);
        MonetaryValue newEffectiveLaborRate = getEffectiveLaborRate(newScheduleBusinessContact);
        return !Objects.equals(originalEffectiveLaborRate, newEffectiveLaborRate);
    }

    private MonetaryValue getEffectiveLaborRate(ScheduleBusinessContact scheduleBusinessContact) {
        MonetaryValue effectiveLaborRate = new MonetaryValue();
        if (scheduleBusinessContact != null) {
            effectiveLaborRate = scheduleBusinessContact.service.defaultLaborRate;

            if (scheduleBusinessContact.personnel != null && scheduleBusinessContact.personnel.laborRate != null) {
                effectiveLaborRate = scheduleBusinessContact.personnel.laborRate;
            }
        }
        return effectiveLaborRate;
    }

    public List<Schedule> getYearlyAndMonthlySchedulesByAssetAndSkill(String assetId,
                                                                      String skillId,
                                                                      String scheduleIdToExclude) {
        return scheduleDao.getYearlyAndMonthlySchedulesByAssetAndSkill(assetId, skillId, scheduleIdToExclude);
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public int getOpenWorkOrderFutureDaysThresholdConfig() {
        return Integer.parseInt(getConfigValue(OPEN_WORK_ORDER_FUTURE_DAYS_THRESHOLD));
    }

    public BulkResponse bulkUpdateBusinessContact(BusinessContactBulkUpdateWrapper wrapper) {
        List<Schedule> schedules = scheduleDao.findByIds(wrapper.ids);
        ScheduleBusinessContact scheduleBusinessContact = wrapper.scheduleBusinessContact;
        BulkResponse bulkResponse = new BulkResponse();
        List<FailedItem> failedItems = new ArrayList<>();
        List<String> idsToBeUpdated = new ArrayList<>();

        for (Schedule schedule : schedules) {
            if (scheduleBusinessContact != null
                    && schedule.maintenanceProcedureRef != null && schedule.maintenanceProcedureRef.skillRef != null
                    && scheduleBusinessContact.service != null && scheduleBusinessContact.service.skillRef != null
                    && schedule.maintenanceProcedureRef.skillRef.id.equals(scheduleBusinessContact.service.skillRef.id)) {
                idsToBeUpdated.add(schedule.getId());
            } else {
                FailedItem failedItem = new FailedItem();
                failedItem.errorMsg = "The business contact is not within the same shop as the schedule.";
                failedItem.scheduleIdentifier = schedule.scheduleIdentifier;
                failedItems.add(failedItem);
            }
        }

        scheduleDao.bulkUpdateBusinessContact(persistedEntityUtil.getObjectIdsFromStrings(idsToBeUpdated), wrapper.scheduleBusinessContact);
        if (idsToBeUpdated.size() > 0) {
            bulkResponse.successfulItems = scheduleDao.findByIds(idsToBeUpdated);
        }
        bulkResponse.failedItems = failedItems;
        return bulkResponse;
    }

    public int bulkUpdateQualityAssurance(QualityBulkUpdateWrapper wrapper) {
        List<ObjectId> ids = persistedEntityUtil.getObjectIdsFromStrings(wrapper.ids);
        return scheduleDao.bulkUpdateQualityAssurance(ids, wrapper.isQuality);
    }

    public int bulkUpdateQualityControl(QualityBulkUpdateWrapper wrapper) {
        List<ObjectId> ids = persistedEntityUtil.getObjectIdsFromStrings(wrapper.ids);
        return scheduleDao.bulkUpdateQualityControl(ids, wrapper.isQuality);
    }

    public BulkUpdateResult bulkUpdateFundingSource(FundingSourceBulkUpdateWrapper wrapper) {
        BulkUpdateResult bulkUpdateResult = new BulkUpdateResult();
        List<logicole.common.datamodels.general.FailedItem> failedItems = new ArrayList<>();

        List<String> idsToUpdate = new ArrayList<>();

        List<Schedule> schedules = scheduleDao.findByIds(wrapper.ids);

        wrapper.ids.stream()
                .filter(id -> schedules.stream().noneMatch(foundItem -> id.equals(foundItem.getId())))
                .forEach(notFoundId -> {
                    logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                    failedItem.id = notFoundId;
                    failedItem.errorMsg = String.format("id %s not found in database", notFoundId);
                    failedItems.add(failedItem);
                });

        wrapper.laborFunding = nullSafeRealPropertyFunding(wrapper.laborFunding);
        wrapper.materialFunding = nullSafeRealPropertyFunding(wrapper.materialFunding);

        if (wrapper.materialFunding.projectFundingNodeRef.getId() == null ||
            wrapper.laborFunding.projectFundingNodeRef.getId() == null) {

            for (Schedule schedule : schedules) {
                schedule.materialFunding = nullSafeRealPropertyFunding(schedule.materialFunding);
                if (wrapper.laborFunding.projectFundingNodeRef.getId() == null) {
                    wrapper.laborFunding = schedule.laborFunding;
                    if (wrapper.laborFunding.projectFundingNodeRef.getId().equals(wrapper.materialFunding.projectFundingNodeRef.getId())
                            && wrapper.laborFunding.expenseFundingNodeRef.getId().equals(wrapper.materialFunding.expenseFundingNodeRef.getId())
                            && wrapper.laborFunding.commodityCodeRef.getId().equals(wrapper.materialFunding.commodityCodeRef.getId())) {
                        logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                        failedItem.id = schedule.scheduleIdentifier;
                        failedItem.errorMsg = String.format("Labor Project/Expense/Commodity and Material Project/Expense/Commodity must be different for Schedule %s", schedule.scheduleIdentifier);
                        failedItems.add(failedItem);
                    } else {
                        idsToUpdate.add(schedule.getId());
                    }
                } else {
                    if (wrapper.laborFunding.projectFundingNodeRef.getId().equals(schedule.materialFunding.projectFundingNodeRef.getId())
                            && wrapper.laborFunding.expenseFundingNodeRef.getId().equals(schedule.materialFunding.expenseFundingNodeRef.getId())
                            && wrapper.laborFunding.commodityCodeRef.getId().equals(schedule.materialFunding.commodityCodeRef.getId())) {
                        logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                        failedItem.id = schedule.scheduleIdentifier;
                        failedItem.errorMsg = String.format("Labor Project/Expense/Commodity and Material Project/Expense/Commodity must be different for Schedule %s", schedule.scheduleIdentifier);
                        failedItems.add(failedItem);
                    } else {
                        idsToUpdate.add(schedule.getId());
                    }
                }
            }
        } else {
            idsToUpdate.addAll(schedules.stream().map(PersistedEntity::getId).collect(Collectors.toList()));
        }

        int count = 0;
        if (!idsToUpdate.isEmpty()) {
            count = scheduleDao.bulkUpdateFundingSource(persistedEntityUtil.getObjectIdsFromStrings(idsToUpdate), wrapper.laborFunding, wrapper.materialFunding);
        }

        if (count != idsToUpdate.size()) {
            throw new ApplicationException(String.format("Partial update failure - %d records could not be updated.", (idsToUpdate.size() - count)));
        }

        bulkUpdateResult.failedItems.addAll(failedItems);
        bulkUpdateResult.succeedItems.addAll(idsToUpdate);

        return bulkUpdateResult;
    }

    public BulkUpdateResult bulkDeleteMaterialFundingSource(FundingSourceBulkUpdateWrapper wrapper) {
        BulkUpdateResult bulkUpdateResult = new BulkUpdateResult();
        List<logicole.common.datamodels.general.FailedItem> failedItems = new ArrayList<>();

        List<String> idsToUpdate = new ArrayList<>();

        List<Schedule> schedules = scheduleDao.findByIds(wrapper.ids);

        wrapper.ids.stream()
                .filter(id -> schedules.stream().noneMatch(foundItem -> id.equals(foundItem.getId())))
                .forEach(notFoundId -> {
                    logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                    failedItem.id = notFoundId;
                    failedItem.errorMsg = String.format("id %s not found in database", notFoundId);
                    failedItems.add(failedItem);
                });

        wrapper.materialFunding = nullSafeRealPropertyFunding(wrapper.materialFunding);

        for (Schedule schedule : schedules) {
            if (this.schedulesMatchesFundingSource(schedule, wrapper.materialFunding.projectFundingNodeRef.getId(),
                    wrapper.materialFunding.expenseFundingNodeRef.getId(), wrapper.materialFunding.commodityCodeRef.getId())) {
                if (schedule.maintenanceProcedureRef != null && schedule.maintenanceProcedureRef.estimatedMaterialCost != null
                        && schedule.maintenanceProcedureRef.estimatedMaterialCost.getFloatVal() > 0.0) {

                    logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                    failedItem.id = schedule.scheduleIdentifier;
                    failedItem.errorMsg = String.format("Estimated Material Cost for Schedule %s, Procedure %s, is greater than $0.00", schedule.scheduleIdentifier, schedule.maintenanceProcedureRef.procedureIdentifier);
                    failedItems.add(failedItem);

                } else {
                    idsToUpdate.add(schedule.getId());
                }
            } else {
                logicole.common.datamodels.general.FailedItem failedItem = new logicole.common.datamodels.general.FailedItem();
                failedItem.id = schedule.scheduleIdentifier;
                failedItem.errorMsg = String.format("Schedule id %s does not match Project Center, Expense Center and Commodity Class id", schedule.scheduleIdentifier);
                failedItems.add(failedItem);
            }
        }

        int count = 0;
        if (!idsToUpdate.isEmpty()) {
            count = scheduleDao.bulkDeleteMaterialFundingSource(persistedEntityUtil.getObjectIdsFromStrings(idsToUpdate));
        }

        if (count != idsToUpdate.size()) {
            throw new ApplicationException(String.format("Partial update failure - %d records could not be updated.", (wrapper.ids.size() - count)));
        }

        bulkUpdateResult.failedItems.addAll(failedItems);
        bulkUpdateResult.succeedItems.addAll(idsToUpdate);

        return bulkUpdateResult;
    }

    private RealPropertyFunding nullSafeRealPropertyFunding(RealPropertyFunding realPropertyFunding) {
        if (realPropertyFunding == null) {
            realPropertyFunding = new RealPropertyFunding();
        }
        if (realPropertyFunding.projectFundingNodeRef == null) {
            realPropertyFunding.projectFundingNodeRef = new FundingNodeRef();
        }
        if (realPropertyFunding.expenseFundingNodeRef == null) {
            realPropertyFunding.expenseFundingNodeRef = new FundingNodeRef();
        }
        if (realPropertyFunding.commodityCodeRef == null) {
            realPropertyFunding.commodityCodeRef = new CommodityCodeRef();
        }
        return realPropertyFunding;
    }

    private boolean schedulesMatchesFundingSource(Schedule schedule, String projectCenterId, String expenseCenterId, String commodityClassId) {
        boolean projectCenterMatch = false;
        if ((schedule.materialFunding != null
                && schedule.materialFunding.projectFundingNodeRef != null
                && schedule.materialFunding.projectFundingNodeRef.getId().equals(projectCenterId))
            || projectCenterId == null) {
            projectCenterMatch = true;
        }

        boolean expenseCenterMatch = false;
        if (
                (schedule.materialFunding != null
                        && schedule.materialFunding.expenseFundingNodeRef != null
                        && schedule.materialFunding.expenseFundingNodeRef.getId().equals(expenseCenterId)
                )
                || expenseCenterId == null) {
            expenseCenterMatch = true;
        }

        boolean commodityClassMatch = false;
        if (
                (schedule.materialFunding != null
                        && schedule.materialFunding.commodityCodeRef != null
                        && schedule.materialFunding.commodityCodeRef.getId().equals(commodityClassId)
                )
                        || commodityClassId == null) {
            commodityClassMatch = true;
        }

        return projectCenterMatch && expenseCenterMatch && commodityClassMatch;
    }

    public Schedule saveReview(String id, Review review) {
        return scheduleDao.setReview(id, review);
    }

    public void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        AssetRef assetRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssetRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = scheduleDao.deleteAssetRef(assetRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = scheduleDao.updateAssetRef(assetRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE);
        }

        logger.info("Processed {} Schedule records for {} of assetRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, assetRef.getId());
    }

    public void processFacilityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        FacilityRef facilityRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            affectedRecords = scheduleDao.deleteFacilityRef(facilityRef);
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = scheduleDao.updateFacilityRef(facilityRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE);
        }

        logger.info("Processed {} Schedule records for {} of facilityRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, facilityRef.getId());
    }

    public void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        SpaceRef spaceRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SpaceRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE);
        }

        affectedRecords = scheduleDao.updateSpaceRef(spaceRef, eDataReferenceEventType);
        logger.info("Processed {} Schedule records for {} of spaceRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, spaceRef.getId());
    }

    public void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        AssetGroupRef assetGroupRef =
                jsonUtil.deserialize(dataReferenceUpdate.getObject(), AssetGroupRef.class);
        EDataReferenceEventType eDataReferenceEventType;
        int affectedRecords = 0;

        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.DELETE;
            // Deletes are handled elsewhere
        } else if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            eDataReferenceEventType = EDataReferenceEventType.UPDATE;
            affectedRecords = scheduleDao.updateAssetGroupRef(assetGroupRef);
        } else {
            throw new ApplicationException(UNABLE_TO_DETERMINE_DATA_REFERENCE_EVENT_TYPE);
        }

        logger.info("Processed {} Schedule records for {} of assetGroupRef, id {}",
                affectedRecords, eDataReferenceEventType.displayText, assetGroupRef.getId());
    }

    public List<String> findIdsByScheduleIdentifier(String scheduleIdentifier) {
        return scheduleDao.findIdsByScheduleIdentifier(scheduleIdentifier);
    }

    public long getActiveScheduleCountByAssetId(String assetId) {
        return scheduleDao.getActiveScheduleCountByAssetId(assetId);
    }

    public void addAssetToSchedule(AssetRef ref, String id) {
        scheduleDao.addAssetToSchedule(ref, id);
    }

    public void removeAssetFromSchedule(AssetRef ref, String id) {
        scheduleDao.removeAssetFromSchedule(ref, id);
    }

    public int getBulkUpdateRecordLimit() {
        int limit = 100;
        String rawValue = getConfigValue("bulkUpdateRecordLimit");
        if (rawValue != null && !StringUtil.isEmptyOrNull(rawValue)) {
            limit = Integer.parseInt(rawValue);
        }
        return limit;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = scheduleDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Schedule(s)", refObjectName, id, count);

                count = scheduleSummaryDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ScheduleSummary(ies)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }

}
