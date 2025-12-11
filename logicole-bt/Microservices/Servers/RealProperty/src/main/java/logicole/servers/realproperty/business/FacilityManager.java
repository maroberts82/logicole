package logicole.servers.realproperty.business;

import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.RealPropertyConfig;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FCMarketInfo;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAcquisition;
import logicole.common.datamodels.realproperty.facility.FacilityAdditional;
import logicole.common.datamodels.realproperty.facility.FacilityAddress;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityClassification;
import logicole.common.datamodels.realproperty.facility.FacilityCondition;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityEmailWrapper;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityFunding;
import logicole.common.datamodels.realproperty.facility.FacilityGeoLocation;
import logicole.common.datamodels.realproperty.facility.FacilityGrant;
import logicole.common.datamodels.realproperty.facility.FacilityHeader;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.facility.FacilityStructural;
import logicole.common.datamodels.realproperty.facility.FacilitySummary;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityDashboardInfo;
import logicole.common.datamodels.realproperty.staging.EFacilityMigrationContent;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.realproperty.dao.ConfigurationDao;
import logicole.servers.realproperty.dao.RealPropertyConfigDao;
import logicole.servers.realproperty.dao.facility.FacilityAllocationDao;
import logicole.servers.realproperty.dao.facility.FacilityConfigurationDao;
import logicole.servers.realproperty.dao.facility.FacilityDao;
import logicole.servers.realproperty.dao.facility.FacilityFunctionDao;
import logicole.servers.realproperty.dao.facility.FacilityGrantDao;
import logicole.servers.realproperty.dao.facility.FacilityMeasurementDao;
import logicole.servers.realproperty.dao.facility.FacilityOccupancyDao;
import logicole.servers.realproperty.dao.facility.FacilityPermitDao;
import logicole.servers.realproperty.dao.facility.FacilityReviewDao;
import logicole.servers.realproperty.dao.lookupdata.facility.CategoryCodeDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class FacilityManager extends BaseManager {

    private static final String COULD_NOT_LOAD = "Could not load ";
    private static final String STR_ERR_FACILITY_NOT_EXISTS = "The facility doesn't exist.";
    private static final Integer PERMIT_EXPIRED_MONTH = 1;            // 1 Month
    private static final Integer PERMIT_3_MONTHS_EXPIRING_MONTHS = 3;  // 3 Months
    private static final Integer HISTORIC_EVAL_REQ_YEARS = 45;  // 45 years
    private static final Integer INVENTORY_DUE_YEARS = 5;       // 5 years
    private static final Double MIN_VALUE = 0.01;
    private static final Double MAX_VALUE = 999999999.99;

    @Inject
    private StringUtil stringUtil;
    @Inject
    private FacilityDao facilityDao;
    @Inject
    private FacilityAllocationDao facilityAllocationDao;
    @Inject
    private FacilityFunctionDao facilityFunctionDao;
    @Inject
    private FacilityConfigurationDao facilityConfigurationDao;
    @Inject
    private FacilityMeasurementDao facilityMeasurementDao;
    @Inject
    private FacilityReviewDao facilityReviewDao;
    @Inject
    private FacilityOccupancyDao facilityOccupancyDao;
    @Inject
    private CategoryCodeDao categoryCodeDao;
    @Inject
    private FacilityPermitDao facilityPermitDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private RealPropertyConfigDao realPropertyConfigDao;
    @Inject
    private InstallationManager installationManager;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;
    @Inject
    private FacilityGrantDao facilityGrantDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = facilityDao;
    }

    public Facility getFacilityById(String id) {
        return facilityDao.findById(id);
    }

    public List<Facility> getFacilitiesBySearch(SearchInput searchInput){
    	return getFacilitiesBySearch(searchInput, null );
    }
    
    public List<Facility> getFacilitiesBySearch(SearchInput searchInput, List<FCMarketInfo> markets){

        SearchResult<Facility> searchResult = new SearchResult<>();
        FacilityAggregationCallback callback = null;
        if(!ListUtil.isEmpty(markets)) {
        	callback = new FacilityAggregationCallback(markets);
        }
        
        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("facilityTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = new HashMap<>();

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("facilityTextSearchFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("facilitySearchProjectFields"));
        List<String> sort = new ArrayList<>();

        List<Document> rtnDocs = facilityDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort,  null, false, callback);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Facility.class, searchResult);

        List<Facility> facilities = new ArrayList<>();
        if(searchResult.results != null && searchResult.results.size() > 0){
            facilities.addAll(searchResult.results);
        }

        // Search by 4 digit year starts here
        if (!StringUtil.isEmptyOrNull(searchInput.searchText)) {
            String el = searchInput.searchText.trim();
            if (el.length() == 4 && NumberUtil.canParseInteger(el)) {
                try {
                    int year = Integer.parseInt(el);
                    if (year > 1850 && year < 2080) {
                        LocalDate dtLow = LocalDate.parse(Integer.toString(year) + "-01-01");
                        LocalDate dtHigh = LocalDate.parse(Integer.toString(year) + "-12-31");
                        List<Facility> yearFacilities = facilityDao.getFacilitiesByDateRange(dtLow, dtHigh);
                        if (yearFacilities != null) {
                            facilities.addAll(yearFacilities);
                        }
                    }
                } catch (DateTimeParseException e) {
                    logger.error("Error occurred parsing the date: "+e.getMessage());
              }
            }
        }

        return facilities;
    }
 

    public List<String> getFacilityIdListByUserOrgId(String userOrgId, String selectedStatus) {
        return facilityDao.getFacilityIdListByUserOrgId(userOrgId, selectedStatus);
    }

    public List<FacilitySummary> getFacilitySummariesBySearch(SearchInput searchInput, List<FCMarketInfo> markets) {
        List<Facility> facilities = getFacilitiesBySearch(searchInput, markets);
        //This call modifies the results to only return the fields we need to the PT
        return setFacilitySummaryFields(facilities, markets);
    }

    private List<FacilitySummary> setFacilitySummaryFields(List<Facility> facilities) {
    	return setFacilitySummaryFields(facilities, null);
    }
    
    private List<FacilitySummary> setFacilitySummaryFields(List<Facility> facilities, List<FCMarketInfo> markets) {
        List<FacilitySummary> resultFacilitySummaries = new ArrayList<>();

        for (Facility facility : facilities) {
            FacilitySummary facilitySummary = convertFacilityToFacilitySummary(facility, markets);
            if (facilitySummary.siteRef != null) {
                resultFacilitySummaries.add(facilitySummary);
            }
        }
        return resultFacilitySummaries;
    }

    
    private FacilitySummary convertFacilityToFacilitySummary(Facility facility, List<FCMarketInfo> markets) {
        FacilitySummary facilitySummary = new FacilitySummary();
        facilitySummary.setId(facility.getId());
        facilitySummary.siteRef = facility.siteRef;
        facilitySummary.name = facility.name;
        facilitySummary.facilityNumber = facility.facilityNumber;
        facilitySummary.facilityRpuid = facility.facilityRpuid;
        facilitySummary.yearBuilt = facility.yearBuilt;
        if (facility.facilityTypeRef != null) {
            facilitySummary.facilityType = facility.facilityTypeRef.name;
        }
        if (facility.rpaTypeRef != null) {
            facilitySummary.assetType = facility.rpaTypeRef.title;
        }
        if (facility.constructionTypeRef != null) {
            facilitySummary.constructionType = facility.constructionTypeRef.title;
        }
        if (facility.rpaCommandClaimantRef != null) {
            facilitySummary.commandClaimantCode = facility.rpaCommandClaimantRef.description;
        }
        facilitySummary.isFacilityActive = facility.isFacilityActive;

        facilitySummary.serviceAgencyCode = facility.categoryCodeRef == null ? "" : facility.categoryCodeRef.name;

        FacilityMeasurement measurement = facilityMeasurementDao.getFacilityMeasurementByFacilityIdType(facility.getId(), "Primary");
        if (measurement != null) {
            facilitySummary.primaryUnitOfMeasureValue = measurement.value;
            facilitySummary.primaryUnitOfMeasurEuomCode = measurement.uomCode;
        }
        if (facility.rpaInterestTypeRef != null) {
            facilitySummary.interestType = facility.rpaInterestTypeRef.title;
        }
        if (facility.managedByNodeRef != null) {
            facilitySummary.managedByNodeRef = facility.managedByNodeRef;
            String ancestry = facilitySummary.managedByNodeRef.ancestry;
            if(!ListUtil.isEmpty(markets) && !StringUtil.isEmptyOrNull(ancestry)) {
            	FCMarketInfo marketInfo = findFacilityMarketInfo(markets, ancestry);
            	if (marketInfo != null ) {
            		facilitySummary.marketName = marketInfo.name;
            		facilitySummary.facilitiesEnterpriseRegion = marketInfo.facilitiesEnterpriseRegion;
            	}
            } 
        }
        
        return facilitySummary;
    }
    
    private FCMarketInfo findFacilityMarketInfo(List<FCMarketInfo> markets, String ancestry) {
        List<String> ancestryIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
        Collections.reverse(ancestryIds);
        for(String id : ancestryIds ) {
        	Optional<FCMarketInfo> matched =  markets.stream().filter(market -> market.orgId.equals(id)).findFirst();
        	if ( matched.isPresent() ) {
        		return matched.get();
        	}
        }
    	return null;
    }

    public List<FacilitySummary> getFacilitiesBySiteUid(String rpsuid, Boolean isActive) {
        String userNodeId = getCurrentUser().currentOrgId;
        List<Facility> facilities = facilityDao.findByRpsuid(rpsuid, userNodeId, isActive);
        return setFacilitySummaryFields(facilities);
    }
    
    public List<FacilitySummary> getFacilitiesBySiteId(String siteId, Boolean isActive) {
        String userNodeId = getCurrentUser().currentOrgId;
        List<Facility> facilities = facilityDao.findBySiteId(siteId, userNodeId, isActive);
        return setFacilitySummaryFields(facilities);
    }

    public List<Facility> getFacilitiesByIds(List<String> ids) {
        return facilityDao.findByIds(ids);
    }

    public List<Facility> getActiveFacilitiesBySiteUid(String rpsuid) {
        return facilityDao.findActiveFacilityByRpsuid(rpsuid);
    }

    public Facility getFacilityByRpuid(String rpuid) {
        return facilityDao.findByUID(rpuid);
    }

    public Integer getdmlssFacilitySerial(String sitedodaac) {
        Integer dmlssNextFacilitySerial = 0;
        Facility dmlssFacility = facilityDao.getdmlssFacility(sitedodaac);
        if (dmlssFacility != null) {
            dmlssNextFacilitySerial = dmlssFacility.dmlssFacilitySerial + 1;
        }
        return dmlssNextFacilitySerial;
    }

    public Integer getdmlssAllocSerial(String sitedodaac) {
        Integer dmlssNextAllocSerial = 1;
        FacilityAllocation facilityAllocation = facilityAllocationDao.getdmlssAllocation(sitedodaac);
        if (facilityAllocation != null) {
            dmlssNextAllocSerial = facilityAllocation.dmlssAllocSerial + 1;
        }
        return dmlssNextAllocSerial;
    }

    public Integer getdmlssConfigSerial(String sitedodaac) {
        Integer dmlssNextConfigSerial = 1;
        FacilityConfiguration facilityConfiguration = facilityConfigurationDao.getdmlssConfiguration(sitedodaac);
        if (facilityConfiguration != null) {
            dmlssNextConfigSerial = facilityConfiguration.dmlssConfigSerial + 1;
        }

        return dmlssNextConfigSerial;
    }

    public Integer getdmlssOccupySerial(String sitedodaac) {
        Integer dmlssnextOccupSerial = 1;
        FacilityOccupancy facilityOccupancy = facilityOccupancyDao.getdmlssOccupancy(sitedodaac);
        if (facilityOccupancy != null) {
            dmlssnextOccupSerial = facilityOccupancy.dmlssOccupancySerial + 1;
        }
        return dmlssnextOccupSerial;
    }

    public Facility setFacilityActive(String id) {
        Facility facility = facilityDao.findById(id);
        facility.isFacilityActive = true;
        return facilityDao.update(facility);
    }

    public Facility setFacilityInactive(String id) {
        Facility facility = facilityDao.findById(id);
        facility.isFacilityActive = false;
        return facilityDao.update(facility);
    }

    public Facility createFacility(String siteUid, Facility facility) {
        Integer dmlssFacilitySerial = 0;
        String siteDodaac = facility.siteDodaac;

        CategoryCode categoryCode = categoryCodeDao.findById(facility.categoryCodeId);
        facility.categoryCodeRef = (CategoryCodeRef) categoryCode.getRef();

        if (!siteDodaac.isEmpty()) {
            dmlssFacilitySerial = getdmlssFacilitySerial(siteDodaac);
            if (dmlssFacilitySerial > 0) {
                facility.dmlssFacilitySerial = dmlssFacilitySerial;
            }
        }

        Site site = installationManager.getSiteByUid(siteUid);
        if (null != site) {
            facility.siteRef = (SiteRef) site.getRef();
        }

        if (!StringUtil.isEmptyOrNull(facility.facilityNumber)) {
            Facility duplicateNumberCheck = facilityDao.findByFacilityNumber(facility.siteRef.id, facility.facilityNumber);

            if (null != duplicateNumberCheck) {
                throw new ApplicationException("A Facility with this Facility Number already exists.");
            }
        }

        return facilityDao.insert(facility);
    }

    public Facility updateFacility(Facility facility) {
        return facilityDao.update(facility);
    }

    public Facility updateFacilityAddress(FacilityAddress facilityAddress) {
        Facility facility = facilityDao.findById(facilityAddress.facilityId);

        if (facility != null) {
            facility.facilityAddress = facilityAddress.facilityAddress;

            facility = facilityDao.update(facility);
        }
        return facility;
    }

    public Facility updateFacilityGeoLocation(FacilityGeoLocation facilityGeoLocation) {
        Facility facility = facilityDao.findById(facilityGeoLocation.facilityId);

        if (facility != null) {
            facility.geoLocation = facilityGeoLocation.geoLocation;

            facility = facilityDao.update(facility);
        }
        return facility;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String updateMessage = "Updated {} {} in {} Facility(ies)";

        switch (refObjectName) {
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = facilityAllocationDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Allocations", refObjectName, id, count);

                count = facilityConfigurationDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Configurations", refObjectName, id, count);

                count = facilityFunctionDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Functions", refObjectName, id, count);

                count = facilityGrantDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Grants", refObjectName, id, count);

                count = facilityMeasurementDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Measurements", refObjectName, id, count);

                count = facilityOccupancyDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Occupancies", refObjectName, id, count);

                count = facilityPermitDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Permits", refObjectName, id, count);

                count = facilityReviewDao.updateFacilityRefs(facilityRef);
                logger.info("Updated {} {} in {} Facility Reviews", refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = facilityDao.updateManagedByNodeRef(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = facilityDao.updateManagedByNodeRef(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "SiteRef":
                var siteRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SiteRef.class);
                id = siteRef.getId();

                count = facilityDao.updateSiteRefs(siteRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "DmisIdRef":
                var dmisIdRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), DmisIdRef.class);
                id = dmisIdRef.getId();

                count = facilityAllocationDao.updateDmisIdRefs(dmisIdRef);
                logger.info("Updated {} {} in {} Facility Allocations", refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update Facility data reference", refObjectName);
                break;
        }
    }

    public List<FacilityAllocation> getFacilityAllocationByFacilityId(String facilityId) {
        return facilityAllocationDao.getFacilityAllocationByFacilityId(facilityId);
    }

    public FacilityAllocation addFacilityAllocation(FacilityAllocation allocation) {
        Integer dmlssAllocSerial = 0;
        String siteDodaac = allocation.facilityRef.siteDodaac;

        boolean isPrecisionValidated = NumberUtil.validatePrecision(allocation.sizeQty, 2);
        boolean isValidMinMax = NumberUtil.validateMinMax(allocation.sizeQty, MIN_VALUE, MAX_VALUE);
        if (!isValidMinMax || !isPrecisionValidated) {
            throw new ValidationException("Current Use Size must be between 0.01 and 999999999.99");
        }

        if (!siteDodaac.isEmpty()) {
            dmlssAllocSerial = getdmlssAllocSerial(siteDodaac);
            if (dmlssAllocSerial > 0) {
                allocation.dmlssAllocSerial = dmlssAllocSerial;
            }
        }
        return facilityAllocationDao.insert(allocation);
    }

    public FacilityAllocation updateFacilityAllocation(FacilityAllocation allocation) {
        boolean isPrecisionValidated = NumberUtil.validatePrecision(allocation.sizeQty, 2);
        boolean isValidMinMax = NumberUtil.validateMinMax(allocation.sizeQty, MIN_VALUE, MAX_VALUE);
        if (!isValidMinMax || !isPrecisionValidated) {
            throw new ValidationException("Current Use Size must be between 0.01 and 999999999.99");
        }

        return facilityAllocationDao.update(allocation);
    }

    public FacilityAllocation deleteFacilityAllocation(String id) {
        FacilityAllocation facilityAllocation = facilityAllocationDao.findById(id);
        facilityAllocationDao.delete(facilityAllocation);
        return facilityAllocation;
    }

    public List<FacilityFunction> getFacilityFunctionByFacilityId(String facilityId) {
        return facilityFunctionDao.findByFacilityId(facilityId);
    }

    public FacilityFunction addFacilityFunction(FacilityFunction facilityFunction) {
        if (facilityFunction.functionalGrossAreaValue < 0) {
            throw new ValidationException("Size must be greater than 0.");
        }
        return facilityFunctionDao.insert(facilityFunction);
    }

    public FacilityFunction updateFacilityFunction(FacilityFunction facilityFunction) {
        if (facilityFunction.functionalGrossAreaValue < 0) {
            throw new ValidationException("Size must be greater than 0.");
        }
        return facilityFunctionDao.update(facilityFunction);
    }

    public FacilityFunction deleteFacilityFunction(String id) {
        FacilityFunction facilityFunction = facilityFunctionDao.findById(id);
        facilityFunctionDao.delete(facilityFunction);
        return facilityFunction;
    }

    public List<FacilityConfiguration> getFacilityConfigurationByFacilityId(String facilityId) {
        return facilityConfigurationDao.findByFacilityId(facilityId);
    }

    public FacilityConfiguration addFacilityConfiguration(FacilityConfiguration facilityConfiguration) {
        Integer dmlssConfigSerial = 0;
        String siteDodaac = facilityConfiguration.facilityRef.siteDodaac;

        boolean isPrecisionValidated = NumberUtil.validatePrecision(facilityConfiguration.designSizeQty, 2);
        boolean isValidMinMax = NumberUtil.validateMinMax(facilityConfiguration.designSizeQty, MIN_VALUE, MAX_VALUE);
        if (!isValidMinMax || !isPrecisionValidated) {
            throw new ValidationException("Design Use Size must be between 0.01 and 999999999.99");
        }

        if (!siteDodaac.isEmpty()) {
            dmlssConfigSerial = getdmlssConfigSerial(siteDodaac);
            if (dmlssConfigSerial > 0) {
                facilityConfiguration.dmlssConfigSerial = dmlssConfigSerial;
            }
        }
        return facilityConfigurationDao.insert(facilityConfiguration);
    }

    public FacilityConfiguration updateFacilityConfiguration(FacilityConfiguration facilityConfiguration) {
        boolean isPrecisionValidated = NumberUtil.validatePrecision(facilityConfiguration.designSizeQty, 2);
        boolean isValidMinMax = NumberUtil.validateMinMax(facilityConfiguration.designSizeQty, MIN_VALUE, MAX_VALUE);
        if (!isValidMinMax || !isPrecisionValidated) {
            throw new ValidationException("Design Use Size must be between 0.01 and 999999999.99");
        }

        return facilityConfigurationDao.update(facilityConfiguration);
    }

    public FacilityConfiguration deleteFacilityConfiguration(String id) {
        FacilityConfiguration facilityConfiguration = facilityConfigurationDao.findById(id);
        facilityConfigurationDao.delete(facilityConfiguration);
        return facilityConfiguration;
    }

    public List<FacilityMeasurement> getFacilityMeasurementByFacilityId(String facilityId) {
        return facilityMeasurementDao.findByFacilityId(facilityId);
    }

    public FacilityMeasurement addFacilityMeasurement(FacilityMeasurement measurement) throws ValidationException {
        if (measurement.value < 0) {
            throw new ValidationException("Measurement Value must be greater than or equal to 0.");
        } else {
            facilityMeasurementDao.insert(measurement);
        }
        return measurement;
    }

    public FacilityMeasurement updateFacilityMeasurement(FacilityMeasurement measurement) throws ValidationException {
        if (measurement.value < 0) {
            throw new ValidationException("Measurement Value must be greater than or equal to 0.");
        } else {
            return facilityMeasurementDao.update(measurement);
        }
    }

    public FacilityMeasurement deleteFacilityMeasurement(String id) {
        FacilityMeasurement facilityMeasurement = facilityMeasurementDao.findById(id);

        if (null != facilityMeasurement) {
            facilityMeasurementDao.delete(facilityMeasurement);
        }

        return facilityMeasurement;
    }

    public FacilityCondition getFacilityConditionByFacilityId(String facilityId) {
        Facility facility = facilityDao.findById(facilityId);
        if (null == facility) {
            throw new ApplicationException("Cannot get facility condition due to: the facility doesn't exist.");
        }
        
        return getFacilityCondition(facility);
    }
    
    private  FacilityCondition getFacilityCondition(Facility facility) {
    	FacilityCondition condition = new FacilityCondition();
    	
    	condition.facilityId = facility.getId();
    	condition.conditionCodeRef = facility.conditionCodeRef;
    	condition.bciIndexValue = facility.bciIndexValue;
    	condition.bfiIndexValue = facility.bfiIndexValue;
    	condition.bpiIndexValue = facility.bpiIndexValue;
    	condition.fciIndexValue = facility.fciIndexValue;
    	condition.isLinkedToSMS = facility.isLinkedToSMS;
    	condition.isRequiredInSMS = facility.isRequiredInSMS;
    	
    	return condition;
    }
    

    public Facility updateFacilityCondition(FacilityCondition condition){
    	Facility facility = facilityDao.findById(condition.facilityId);

        if (null == facility) {
            throw new ApplicationException("Cannot update facility condition due to: the facility doesn't exist.");
        }
        
        updateFacilityCondition(facility, condition);
    
        return facilityDao.update(facility);
    }

    private void updateFacilityCondition(Facility facility, FacilityCondition condition) {
    	facility.conditionCodeRef = condition.conditionCodeRef;
    	facility.bciIndexValue = condition.bciIndexValue;
    	facility.bfiIndexValue = condition.bfiIndexValue;
    	facility.bpiIndexValue = condition.bpiIndexValue;
    	facility.fciIndexValue = condition.fciIndexValue;
    	facility.isLinkedToSMS = condition.isLinkedToSMS;
    	facility.isRequiredInSMS = condition.isRequiredInSMS;
    }
    
    public List<Note> getFacilityNotes(String facilityId) {
        Facility facility = getFacilityById(facilityId);
        List<Note> notes = null;

        if (null != facility) {
            notes = facility.notes;
        }

        return notes;
    }

    void addOrUpdateFacilityNote(List<Note> notes, Note note) {
        boolean noteExists = false;

        if (null != note.noteId) {
            for (Note rNote : notes) {
                if (note.noteId.equals(rNote.noteId)) {
                    rNote.noteText = note.noteText;
                    rNote.section = note.section;
                    rNote.firstName = note.firstName;
                    rNote.lastName = note.lastName;
                    rNote.userId = note.userId;
                    rNote.dateModified = new Date();
                    noteExists = true;
                    break;
                }
            }
        }

        if (!noteExists) {
            note.noteId = stringUtil.getUUID();
            note.dateCreated = new Date();
            notes.add(note);
        }
    }

    public Facility saveFacilityNote(String facilityId, Note note) {
        Facility facility = getFacilityById(facilityId);

        if (null != facility && !StringUtil.isBlankOrNull(note.noteText)) {
            addOrUpdateFacilityNote(facility.notes, note);
            facility = facilityDao.update(facility);
        }

        return facility;
    }

    public Facility saveFacilityNotes(String facilityId, List<Note> notes) {
        Facility facility = getFacilityById(facilityId);

        if (null != facility) {
            for (Note note : notes) {
                if (!StringUtil.isBlankOrNull(note.noteText)) {
                    addOrUpdateFacilityNote(facility.notes, note);
                }
            }
            facility = facilityDao.update(facility);
        }

        return facility;
    }

    private void removeFacilityNote(List<Note> notes, String noteId) {
        for (Note note : notes) {
            if (note.noteId.equals(noteId)) {
                notes.remove(note);
                break;
            }
        }
    }

    public Facility deleteFacilityNote(String facilityId, String noteId) {
        Facility facility = getFacilityById(facilityId);

        if (null != facility) {
            removeFacilityNote(facility.notes, noteId);
            facility = facilityDao.update(facility);
        }

        return facility;
    }

    public Facility deleteFacilityNotes(String facilityId, List<String> noteIds) {
        Facility facility = getFacilityById(facilityId);

        if (null != facility) {
            for (String noteId : noteIds) {
                removeFacilityNote(facility.notes, noteId);
            }
            facility = facilityDao.update(facility);
        }

        return facility;
    }

    public List<FacilityReview> getFacilityReviewByFacilityId(String facilityId) {
        return facilityReviewDao.findByFacilityId(facilityId);
    }

    public FacilityReview addFacilityReview(FacilityReview facilityReview) {
        return facilityReviewDao.insert(facilityReview);
    }

    public FacilityReview updateFacilityReview(FacilityReview facilityReview) {
        return facilityReviewDao.save(facilityReview);
    }

    public FacilityReview deleteFacilityReview(String id) {
        FacilityReview facilityReview = facilityReviewDao.findById(id);

        if (null != facilityReview) {
            facilityReviewDao.delete(facilityReview);
        }

        return facilityReview;
    }

    public List<SiteRef> getSiteRefsByFacilityIds(List<String> facilityIds, boolean isActive) {
        List<Facility> facilities = facilityDao.findByIds(facilityIds);
        List<SiteRef> siteRefs = new ArrayList<>();
        for (Facility facility : facilities) {
            if (facility.isFacilityActive) {
                siteRefs.add(facility.siteRef);
            }
        }
        return siteRefs;
    }

    public List<FacilityOccupancy> getFacilityOccupancyByFacilityId(String facilityId) {
        return facilityOccupancyDao.findByFacilityId(facilityId);
    }

    public FacilityOccupancy addFacilityOccupancy(FacilityOccupancy occupancy) {
        Integer dmlssOccupySerial = 0;
        String siteDodaac = occupancy.facilityRef.siteDodaac;

        if (!siteDodaac.isEmpty()) {
            dmlssOccupySerial = getdmlssOccupySerial(siteDodaac);
            if (dmlssOccupySerial > 0) {
                occupancy.dmlssOccupancySerial = dmlssOccupySerial;
            }
        }
        return facilityOccupancyDao.insert(occupancy);
    }

    public FacilityOccupancy updateFacilityOccupancy(FacilityOccupancy occupancy) {
        return facilityOccupancyDao.update(occupancy);
    }

    public FacilityOccupancy deleteFacilityOccupancy(String id) {
        FacilityOccupancy facilityOccupancy = facilityOccupancyDao.findById(id);

        if (null != facilityOccupancy) {
            facilityOccupancyDao.delete(facilityOccupancy);
        }

        return facilityOccupancy;
    }

    public List<FacilityPermit> getFacilityPermitByFacilityId(String id) {
        return facilityPermitDao.findByFacilityId(id);
    }

    public FacilityPermit addFacilityPermit(FacilityPermit facilityPermit) {
        return facilityPermitDao.insert(facilityPermit);
    }

    public FacilityPermit updateFacilityPermit(FacilityPermit facilityPermit) {
        return facilityPermitDao.save(facilityPermit);
    }

    public FacilityPermit deleteFacilityPermit(String id) {
        FacilityPermit facilityPermit = facilityPermitDao.findById(id);
        facilityPermitDao.delete(facilityPermit);
        return facilityPermit;
    }


    public Integer getMaxUploadSize() {
        RealPropertyConfig config = realPropertyConfigDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public Attachment saveAttachment(String facilityId, Attachment attachmentToSave) {
        Facility facility = Objects.requireNonNull(getFacilityById(facilityId), "Facility was not found");

        boolean attachmentFound = false;
        if (facility.attachments != null) {
            for (Attachment attachment : facility.attachments) {
                if (attachment.fileRef.fileId.equals(attachmentToSave.fileRef.fileId)) {
                    attachment.description = attachmentToSave.description;
                    attachment.category = attachmentToSave.category;
                    attachment.section = attachmentToSave.section;
                    attachmentFound = true;
                    break;
                }
            }
        } else {
            facility.attachments = new ArrayList<>();
        }

        if (!attachmentFound) {
            attachmentToSave.source = "Real Property";
            facility.attachments.add(attachmentToSave);
        }
        facilityDao.saveAttachments(facility);
        return attachmentToSave;
    }

    public boolean removeAttachment(String facilityId, String fileId) {

        Facility facility = getFacilityById(facilityId);

        boolean attachmentFound = false;
        if (null != facility) {
            for (int i = 0; i < facility.attachments.size(); i++) {
                if (fileId.equals(facility.attachments.get(i).fileRef.fileId)) {
                    facility.attachments.remove(i);
                    attachmentFound = true;
                    break;
                }
            }
            facilityDao.update(facility);
        }

        return attachmentFound;

    }

    public Integer activeFacilityCountBySiteId(String siteId) {
        return facilityDao.activeFacilityCountBySiteId(siteId);
    }

    public List<FacilityReview> saveAssetReviews(List<FacilityReview> assetReviews) {
        List<FacilityReview> returnList = new ArrayList<FacilityReview>();

        for (FacilityReview review : assetReviews) {
            FacilityReview returnReview = updateFacilityReview(review);
            returnList.add(returnReview);
        }
        return returnList;
    }

    public List<FacilityPermit> savePermits(List<FacilityPermit> permits) {
        List<FacilityPermit> returnList = new ArrayList<FacilityPermit>();

        for (FacilityPermit p : permits) {
            FacilityPermit returnPermit = updateFacilityPermit(p);
            returnList.add(returnPermit);
        }
        return returnList;
    }

    public Facility updateFacilityAcquisition(FacilityAcquisition facilityAcquisition) {
        Facility facility = facilityDao.findById(facilityAcquisition.facilityId);

        if (null != facility) {
            facility.acquisitionBasicCost = facilityAcquisition.acquisitionBasicCost;
            facility.acquisitionCost = facilityAcquisition.acquisitionCost;
            facility.acquisitionFundingOrgRef = facilityAcquisition.acquisitionFundingOrgRef;
            facility.acquisitionFundRef = facilityAcquisition.acquisitionFundRef;
            facility.acquisitionRecordedCost = facilityAcquisition.acquisitionRecordedCost;
            facility.acquisitionDate = facilityAcquisition.acquisitionDate;

            facility = facilityDao.update(facility);
        }

        return facility;
    }

    public Facility updateFacilityFunding(FacilityFunding facilityFunding) {
        Facility facility = facilityDao.findById(facilityFunding.facilityId);

        if (null != facility) {
            facility.estimatedUsefulQty = facilityFunding.estimatedUsefulQty;
            facility.replacementFundRef = facilityFunding.replacementFundRef;
            facility.replacementFundingOrgRef = facilityFunding.replacementFundingOrgRef;
            facility.modernizationFundRef = facilityFunding.modernizationFundRef;
            facility.modernFundingOrgRef = facilityFunding.modernFundingOrgRef;
            facility.financialReportingOrgRef = facilityFunding.financialReportingOrgRef;
            facility.currentDepreciation = facilityFunding.currentDepreciation;
            facility.totalDepreciation = facilityFunding.totalDepreciation;
            facility.plantReplacementValue = facilityFunding.plantReplacementValue;
            facility.annualOperatingCost = facilityFunding.annualOperatingCost;
            facility.rpaPlacedInServiceDate = facilityFunding.rpaPlacedInServiceDate;
            facility.hasCipPhase = facilityFunding.hasCipPhase;

            facility = facilityDao.update(facility);
        }

        return facility;
    }

    public FacilityClassification updateFacilityClassification(FacilityClassification facilityClassification) {
        Facility facility = facilityDao.findById(facilityClassification.facilityId);

        if (null != facility) {
            facility.facilityTypeRef = facilityClassification.facilityTypeRef;
            facility.rpaTypeRef = facilityClassification.rpaTypeRef;
            facility.categoryCodeId = facilityClassification.categoryCodeId;
            CategoryCode categoryCode = categoryCodeDao.findById(facilityClassification.categoryCodeId);
            facility.categoryCodeRef = (CategoryCodeRef) categoryCode.getRef();
            facility.rpaDesignCategoryId = facilityClassification.rpaDesignCategoryId;
            facilityDao.update(facility);
        }

        return facilityClassification;
    }

    public FacilityStructural updateFacilityStructural(FacilityStructural facilityStructural) throws ValidationException {
        Facility facility = facilityDao.findById(facilityStructural.facilityId);

        if (null != facility) {
            if (facilityStructural.floorsAboveGroundQty < 0) {
                throw new ValidationException("Floors Above Ground must be greater than or equal to 0.");
            }
            if (facilityStructural.floorsBelowGroundQty < 0) {
                throw new ValidationException("Floors Below Ground must be greater than or equal to 0.");
            }
            facility.rpaConstructMaterialRef = facilityStructural.rpaConstructMaterialRef;
            facility.constructionTypeRef = facilityStructural.constructionTypeRef;
            facility.floorsAboveGroundQty = facilityStructural.floorsAboveGroundQty;
            facility.floorsBelowGroundQty = facilityStructural.floorsBelowGroundQty;
            facility.rpaHistoricStatusDate = facilityStructural.rpaHistoricStatusDate;
            facility.rpaHistoricStatusRef = facilityStructural.rpaHistoricStatusRef;
            facility.adaComplianceRef = facilityStructural.adaComplianceRef;
            facility.isHandicappedAccessible = facilityStructural.isHandicappedAccessible;
            facilityDao.update(facility);
        }

        return facilityStructural;
    }

    public FacilityAdditional updateFacilityAdditional(FacilityAdditional facilityAdditional) {
        Facility facility = facilityDao.findById(facilityAdditional.facilityId);

        if (null != facility) {
            facility.rpaSustainabilityRef = facilityAdditional.rpaSustainabilityRef;
            facility.propertyRecord = facilityAdditional.propertyRecord;
            facility.recordTypeRef = facilityAdditional.recordTypeRef;
            facility.rpaCommandClaimantRef = facilityAdditional.rpaCommandClaimantRef;
            facility.rpaCurrentUseFunctionRef = facilityAdditional.rpaCurrentUseFunctionRef;
            facility.rpaUtilizationRate = facilityAdditional.rpaUtilizationRate;
            facility.isIncludedInMajorRangeTest = facilityAdditional.isIncludedInMajorRangeTest;
            facility.rpaNeigborhoodName = facilityAdditional.rpaNeigborhoodName;
            facility.rpaDescription = facilityAdditional.rpaDescription;
            facilityDao.update(facility);
        }

        return facilityAdditional;
    }

    public EmailMessage getEmailNotification(String installName, FacilityEmailWrapper facilityEmailWrapper) {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString = "";

        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        try {
            emailBodyString = fileUtil.getClasspathFileString(facilityEmailWrapper.notificationType.fileName);

            //Concern: There are many more ENotificationTypes that listed here - and there is no default case.
            switch(facilityEmailWrapper.notificationType){
                case FACILITY_CREATE:
                    emailBodyString = emailBodyString.replaceAll("@CREATED_DATE", dateFormat.format(new Date()));
                    break;
                case FACILITY_SET_ACTIVE:
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                case FACILITY_SET_INACTIVE:
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    break;
                case FACILITY_STATUS_CHANGE:
                    emailBodyString = emailBodyString.replaceAll("@UPDATED_DATE", dateFormat.format(new Date()));
                    String statusTitle = facilityEmailWrapper.facility.rpaOperationalStatusRef.code + " - " + facilityEmailWrapper.facility.rpaOperationalStatusRef.definition;
                    emailBodyString = emailBodyString.replaceAll("@OPERATIONAL_STATUS", statusTitle);
                    break;
            }

            emailMessage.bcc.addAll(facilityEmailWrapper.emails);
            emailMessage.subject = facilityEmailWrapper.notificationType.subject;

            emailBodyString = emailBodyString.replaceAll("@NAME", facilityEmailWrapper.name);
            emailBodyString = emailBodyString.replaceAll("@FACILITY_NAME", facilityEmailWrapper.facility.name);
            emailBodyString = emailBodyString.replaceAll("@FACILITY_NUM", facilityEmailWrapper.facility.facilityNumber);
            emailBodyString = emailBodyString.replaceAll("@INSTALL_NAME", installName);
            emailBodyString = emailBodyString.replaceAll("@SITE_NAME", facilityEmailWrapper.facility.siteRef.name);

            emailMessage.body = updateEmailBody(emailBodyString);
        } catch (IOException e) {
            throw new ApplicationException(COULD_NOT_LOAD + facilityEmailWrapper.notificationType.fileName + " from class path", e);
        }
        return emailMessage;
    }

    private String updateEmailBody(String emailBodyString) {
        String val;
        if (getCurrentUser() == null) {
            val = emailBodyString.replaceAll("@USER_NAME", "Logicole User");
        } else {
            String[] names = getCurrentUser().fullName.split(",");
            val = emailBodyString.replaceAll("@USER_NAME", names[1] + " " + names[0]);
        }
        return val;
    }

    public Facility updateFacilityHeader(FacilityHeader facilityHeader) {
        Facility facility = Objects.requireNonNull(facilityDao.findById(facilityHeader.facilityId), "Facility was null");
        String originalNumber = facility.facilityNumber;


        // If current facility rpuid is null
        if (null == facility.facilityRpuid) {
            // if new facility rpuid is not empty string, do check for duplicate using new rpuid

            if (StringUtil.isEmptyOrNull(facilityHeader.facilityRpuid) == false) {
                Facility duplicateCheck = facilityDao.findByUID(facilityHeader.facilityRpuid);

                if (null != duplicateCheck) {
                    throw new ApplicationException("A Facility with this RPUID already exists.");
                }
            }
        } else { // current facility is not null
            // If new facility rpuid is not an empty string and rpuid changed,
            // check if the new rpuid value is unique

            if ((StringUtil.isEmptyOrNull(facilityHeader.facilityRpuid) == false)
                    && (StringUtil.safeEquals(facility.facilityRpuid, facilityHeader.facilityRpuid) == false)) {

                Facility duplicateCheck = facilityDao.findByUID(facilityHeader.facilityRpuid);

                if (null != duplicateCheck) {
                    throw new ApplicationException("A Facility with this RPUID already exists.");
                }
            }
        }

        if ((!StringUtil.isEmptyOrNull(facilityHeader.facilityNumber)) && (!StringUtil.isEmptyOrNull(facility.siteRef.id)) &&
                (!StringUtil.isEmptyOrNull(originalNumber)) && (!facilityHeader.facilityNumber.equals(originalNumber))) {
            Facility duplicateNumberCheck = facilityDao.findByFacilityNumber(facility.siteRef.id, facilityHeader.facilityNumber);

            if (null != duplicateNumberCheck) {
                throw new ApplicationException("A Facility with this Facility Number already exists.");
            }
        }

        Site site = installationManager.getSiteByUid(facilityHeader.siteRef.rpsuid);
        if (null != site) {
            facility.siteRef = (SiteRef) site.getRef();
        }
        facility.name = facilityHeader.name;
        facility.facilityNumber = facilityHeader.facilityNumber;
        facility.yearBuilt = facilityHeader.yearBuilt;
        facility.facilityRpuid = facilityHeader.facilityRpuid;
        facility.rpaInterestTypeRef = facilityHeader.rpaInterestTypeRef;
        facility.rpaOperationalStatusRef = facilityHeader.rpaOperationalStatusRef;
        facility.isFacilityActive = facilityHeader.isFacilityActive;
        facility.isPrimaryFacility = facilityHeader.isPrimaryFacility;
        facility.managedByNodeRef = facilityHeader.managedByNodeRef;
        facility = facilityDao.update(facility);


        return facility;
    }

    public boolean isFacilityRpuidUnique(String rpuid) {
        return isFacilityFieldUnique(rpuid, "facilityRpuid");
    }

    private boolean isFacilityFieldUnique(String fieldValue, String fieldName) {
        boolean isUnique = true;
        List<String> values = facilityDao.getDistinct(fieldName);
        for (String value : values) {
            if (value.equalsIgnoreCase(fieldValue)) {
                isUnique = false;
                break;
            }
        }
        return isUnique;
    }

    ///////////////////////////
    // Dashboard methods....
    ///////////////////////////
    public FacilityDashboardInfo getFacilityDashboardCounts() {
        EDateFormat dateFormat = EDateFormat.FRIENDLY;
        Date currentDate = null;
        try {
            currentDate = dateFormat.parse(dateFormat.format(new Date()));
        } catch (ParseException e) {
            currentDate = null;
        }
        Date historicDueDate = dateUtil.subtractYears(dateUtil.getCurrentUTCDate(), HISTORIC_EVAL_REQ_YEARS);
        Date inventoryDueDate = dateUtil.subtractYears(dateUtil.getCurrentUTCDate(), INVENTORY_DUE_YEARS);
        Date permitExpiringDate = null;
        try {
            permitExpiringDate = dateFormat.parse(dateFormat.format(dateUtil.addMonths(dateUtil.getCurrentUTCDate(), PERMIT_3_MONTHS_EXPIRING_MONTHS)));
        } catch (ParseException e) {
            permitExpiringDate = null;
        }

        Date permitExpiredDate;
        try {
            permitExpiredDate = dateFormat.parse(dateFormat.format(dateUtil.subtractMonths(dateUtil.getCurrentUTCDate(), PERMIT_EXPIRED_MONTH)));
        } catch (ParseException e) {
            permitExpiredDate = null;
        }

        FacilityDashboardInfo facilityDashboardInfo = new FacilityDashboardInfo();

        List<String> siteIds = getSiteIdsByUserCurrentOrgId(getCurrentUser().currentOrgId, true);
        List<Facility> facilities = facilityDao.findActiveFacilityBySiteIds(siteIds, true, 0);
        List<String> facilityIds = persistedEntityUtil.getIds(facilities);

        facilityDashboardInfo.activeFacilities = facilityDao.activeFacilityCountBySiteIds(siteIds);

        facilityDashboardInfo.historicEvalReq = facilityDao.facilityHistoricEvalReqCount(siteIds, historicDueDate);
        facilityDashboardInfo.inventoryDue = facilityDao.facilityInventoryDueCount(siteIds, inventoryDueDate);

        facilityDashboardInfo.permitsExpired = facilityPermitDao.getPermitsExpired(facilityIds, permitExpiredDate, currentDate);

        facilityDashboardInfo.permitsExpiring = facilityPermitDao.getPermitExpiring(facilityIds, permitExpiringDate, currentDate);

        return facilityDashboardInfo;
    }

    private List<String> getSiteIdsByUserCurrentOrgId(String userCurrentOrgId, Boolean isActive) {
        if (OrganizationConstants.isRootOrDevUser(userCurrentOrgId)) {
            return installationManager.getSiteIdsByActiveStatus(isActive);
        } else {
            return installationManager.getSiteIdsByOrganization(getCurrentUser().currentOrgId, isActive);
        }
    }

    public Integer getMaxFacilityAttachmentSize() {
        RealPropertyConfig config = realPropertyConfigDao.getMaxFacilityAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public List<Facility> findBySiteId(String id) {
        return facilityDao.findBySiteId(id);
    }

    public void createFacilitySyncResponse(String facilityId, RealPropertyDataSyncResponse response) {
        facilityDao.createFacilitySyncResponse(facilityId, response);
    }

    public void createFacilityAllocationSyncResponse(String facilityAllocationId, RealPropertyDataSyncResponse response) {
        facilityAllocationDao.createFacilityAllocationSyncResponse(facilityAllocationId, response);
    }

    public void createFacilityFunctionSyncResponse(String facilityFunctionId, RealPropertyDataSyncResponse response) {
        facilityFunctionDao.createFacilityFunctionSyncResponse(facilityFunctionId, response);
    }

    public void createFacilityConfigurationSyncResponse(String facilityConfigurationId, RealPropertyDataSyncResponse response) {
        facilityConfigurationDao.createFacilityConfigurationSyncResponse(facilityConfigurationId, response);
    }

    public void createFacilityMeasurementSyncResponse(String facilityMeasurementId, RealPropertyDataSyncResponse response) {
        facilityMeasurementDao.createFacilityMeasurementSyncResponse(facilityMeasurementId, response);
    }

    public void createFacilityOccupancySyncResponse(String facilityOccupancyId, RealPropertyDataSyncResponse response) {
        facilityOccupancyDao.createFacilityOccupancySyncResponse(facilityOccupancyId, response);
    }

    public void createFacilityPermitSyncResponse(String facilityPermitId, RealPropertyDataSyncResponse response) {
        facilityPermitDao.createFacilityPermitSyncResponse(facilityPermitId, response);
    }

    public void createFacilityReviewSyncResponse(String facilityReviewId, RealPropertyDataSyncResponse response) {
        facilityReviewDao.createFacilityReviewSyncResponse(facilityReviewId, response);
    }

    public void updateFacilitySyncResponse(RealPropertyDataSyncResponse response) {
        facilityDao.updateFacilitySyncResponse(response);
    }

    public void updateFacilityAllocationSyncResponse(RealPropertyDataSyncResponse response) {
        facilityAllocationDao.updateFacilityAllocationSyncResponse(response);
    }

    public void updateFacilityConfigurationSyncResponse(RealPropertyDataSyncResponse response) {
        facilityConfigurationDao.updateFacilityConfigurationSyncResponse(response);
    }

    public void updateFacilityFunctionSyncResponse(RealPropertyDataSyncResponse response) {
        facilityFunctionDao.updateFacilityFunctionSyncResponse(response);
    }

    public void updateFacilityMeasurementSyncResponse(RealPropertyDataSyncResponse response) {
        facilityMeasurementDao.updateFacilityMeasurementSyncResponse(response);
    }

    public void updateFacilityOccupancySyncResponse(RealPropertyDataSyncResponse response) {
        facilityOccupancyDao.updateFacilityOccupancySyncResponse(response);
    }

    public void updateFacilityPermitSyncResponse(RealPropertyDataSyncResponse response) {
        facilityPermitDao.updateFacilityPermitSyncResponse(response);
    }

    public void updateFacilityReviewSyncResponse(RealPropertyDataSyncResponse response) {
        facilityReviewDao.updateFacilityReviewSyncResponse(response);
    }

    public Facility findFacilityByDataSyncRequestId(String requestId) {
        return facilityDao.findFacilityByDataSyncRequestId(requestId);
    }

    public void deleteFacilityByDodaac(String dodaac, EFacilityMigrationContent facilityMigrationContent) {
        deleteFacilityByDodaac(dodaac, facilityMigrationContent, null);
    }

    public void deleteFacilityByDodaac(String dodaac, EFacilityMigrationContent facilityMigrationContent, String facilitySerial) {
        if (facilityMigrationContent.includesFacilityData) {
            Integer serial = null;
            if (facilitySerial != null) {
                serial = Integer.parseInt(facilitySerial);
            }
            facilityDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityAllocationDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityConfigurationDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityFunctionDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityMeasurementDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityOccupancyDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityPermitDao.forceDeleteManyByDodaac(dodaac, serial);
            facilityReviewDao.forceDeleteManyByDodaac(dodaac, serial);
        }

        if (facilityMigrationContent.includesFacilityAttachments) {
            facilityDao.deleteAttachmentsByDodaac(dodaac);
        }
    }

    public FacilityMeasurement getFacilityMeasurementByFacilityIdType(String id, String type) {
        return facilityMeasurementDao.getFacilityMeasurementByFacilityIdType(id, type);
    }

    public InitializationRoutineResult createCategoryCodeRefObjects() {
        Map<String, ReferenceObject> categoryCodeRefs = categoryCodeDao.findAll().stream().collect(Collectors.toMap(CategoryCode::getId, CategoryCode::getRef));

        List<Facility> allFacilities = facilityDao.findAll();

        for (Facility facility : allFacilities) {
            facility.categoryCodeRef = (CategoryCodeRef) categoryCodeRefs.get(facility.categoryCodeId);
            facilityDao.update(facility);
        }
        return new InitializationRoutineResult(InitializationRoutineResult.EStatus.Completed);
    }

    public List<FacilitySummary> getFacilitiesByNodeIdentifiers(List<String> nodeIdentifiers, String selectedStatus) {
        List<Facility> facilities = facilityDao.getFacilitiesByNodeIdentifiers(nodeIdentifiers, selectedStatus);
        return setFacilitySummaryFields(facilities);
    }

    public FacilityAllocation getFacilityAllocationByImageDataId(String imageDataId) {
        return facilityAllocationDao.getFacilityAllocationByImageDataId(imageDataId);
    }

    public FacilityConfiguration getFacilityConfigurationByImageDataId(String imageDataId) {
        return facilityConfigurationDao.getFacilityConfigurationByImageDataId(imageDataId);
    }

    public Facility getFacilityByImageDataId(String imageDataId) {
        return facilityDao.getFacilityByImageDataId(imageDataId);
    }

    public FacilityFunction getFacilityFunctionByImageDataId(String imageDataId) {
        return facilityFunctionDao.getFacilityFunctionByImageDataId(imageDataId);
    }

    public FacilityMeasurement getFaciltiyMeasurementByImageDataId(String imageDataId) {
        return facilityMeasurementDao.getFacilityMeasurementByImageDataId(imageDataId);
    }

    public FacilityOccupancy getFacilityOccupancyByImageDataId(String imageDataId) {
        return facilityOccupancyDao.getFacilityOccupancyByImageDataId(imageDataId);
    }

    public FacilityPermit getFacilityPermitByImageDataId(String imageDataId) {
        return facilityPermitDao.getFacilityPermitByImageDataId(imageDataId);
    }

    public FacilityReview getFacilityReviewByImageDataId(String imageDataId) {
        return facilityReviewDao.getFacilityReviewByImageDataId(imageDataId);
    }

    public List<Facility> getFailedFacilitiesToDmlssSync() {
        Set<String> failedDataSyncIds = new HashSet();
        Map<String, RealPropertyDataSyncResponse> dataSyncResponseMap = new HashMap<>();

        failedDataSyncIds.addAll(facilityDao.findFailedLastDataSyncIds());

        facilityAllocationDao.findFailedLastDataSyncIds().forEach(facilityAllocation ->
                dataSyncResponseMap.computeIfAbsent(facilityAllocation.facilityRef.getId(), r -> facilityAllocation.dataSyncResponses.get(0)));

        facilityConfigurationDao.findFailedLastDataSyncIds().forEach(facilityConfiguration ->
                dataSyncResponseMap.computeIfAbsent(facilityConfiguration.facilityRef.getId(), r -> facilityConfiguration.dataSyncResponses.get(0)));

        facilityMeasurementDao.findFailedLastDataSyncIds().forEach(facilityMeasurement ->
                dataSyncResponseMap.computeIfAbsent(facilityMeasurement.facilityRef.getId(), r -> facilityMeasurement.dataSyncResponses.get(0)));

        facilityOccupancyDao.findFailedLastDataSyncIds().forEach(facilityOccupancy ->
                dataSyncResponseMap.computeIfAbsent(facilityOccupancy.facilityRef.getId(), r -> facilityOccupancy.dataSyncResponses.get(0)));

        facilityPermitDao.findFailedLastDataSyncIds().forEach(facilityPermit ->
                dataSyncResponseMap.computeIfAbsent(facilityPermit.facilityRef.getId(), r -> facilityPermit.dataSyncResponses.get(0)));

        facilityReviewDao.findFailedLastDataSyncIds().forEach(facilityReview ->
                dataSyncResponseMap.computeIfAbsent(facilityReview.facilityRef.getId(), r -> facilityReview.dataSyncResponses.get(0)));

        failedDataSyncIds.addAll(dataSyncResponseMap.keySet());

        List<String> failedFacilityIdsList = new ArrayList<>();
        failedFacilityIdsList.addAll(failedDataSyncIds);

        List<Facility> facilitySyncFailures = facilityDao.findByIds(failedFacilityIdsList);
        for (Facility facility : facilitySyncFailures) {
            if (facility.dataSyncResponses.isEmpty()) {
                String facilityId = facility.getId();
                facility.dataSyncResponses.add(dataSyncResponseMap.get(facilityId));
            }
        }
        return facilitySyncFailures;
    }

    public List<FacilitySummary> getActiveFacilities() {
        List<String> siteIds = getSiteIdsByUserCurrentOrgId(getCurrentUser().currentOrgId, true);
        int limitResult = getConfigValueInt("searchResultLimit");
        List<Facility> facilities = facilityDao.findActiveFacilityBySiteIds(siteIds, false, limitResult);
        return setFacilitySummaryFields(facilities);
    }

    public List<FacilitySummary> getFacilitiesRequiringHistoricEvaluation() {
        List<String> siteIds = getSiteIdsByUserCurrentOrgId(getCurrentUser().currentOrgId, true);
        Date historicDueDate = dateUtil.subtractYears(dateUtil.getCurrentUTCDate(), HISTORIC_EVAL_REQ_YEARS);
        List<Facility> facilities = facilityDao.getFacilityHistoricEvalRequired(siteIds, historicDueDate);
        return setFacilitySummaryFields(facilities);
    }

    public List<FacilitySummary> getFacilitiesWithExpiringPermits() {
        List<String> siteIds = getSiteIdsByUserCurrentOrgId(getCurrentUser().currentOrgId, true);
        EDateFormat dateFormat = EDateFormat.FRIENDLY;
        Date permitExpiringDate = null;
        try {
            permitExpiringDate = dateFormat.parse(dateFormat.format(dateUtil.addMonths(dateUtil.getCurrentUTCDate(), PERMIT_3_MONTHS_EXPIRING_MONTHS)));
        } catch (ParseException e) {
            permitExpiringDate = null;
        }
        Date currentDate = null;
        try {
            currentDate = dateFormat.parse(dateFormat.format(new Date()));
        } catch (ParseException e) {
            currentDate = null;
        }
        List<Facility> facilities = facilityDao.findActiveFacilityBySiteIds(siteIds, false, 0);
        List<String> facilityIds = persistedEntityUtil.getIds(facilities);
        List<FacilityPermit> facilityPermits = facilityPermitDao.getExpiringPermits(facilityIds, permitExpiringDate, currentDate);

        // Filter facilities with expiring permits
        List<Facility> facilitiesWithExpiringPermits = new ArrayList<>();
        Set<String> facilityIdsWithExpiringPermits = new HashSet<>();
        facilityPermits.forEach(facilityPermit -> facilityIdsWithExpiringPermits.add(facilityPermit.facilityRef.id));
        facilities.forEach(facility -> {
            if (facilityIdsWithExpiringPermits.contains(facility.getId())) {
                facilitiesWithExpiringPermits.add(facility);
            }
        });
        return setFacilitySummaryFields(facilitiesWithExpiringPermits);
    }

    public List<FacilitySummary> getFacilitiesWithExpiredPermits() {
        List<String> siteIds = getSiteIdsByUserCurrentOrgId(getCurrentUser().currentOrgId, true);
        EDateFormat dateFormat = EDateFormat.FRIENDLY;
        Date permitExpiredDate = null;
        try {
            permitExpiredDate = dateFormat.parse(dateFormat.format(dateUtil.subtractMonths(dateUtil.getCurrentUTCDate(), PERMIT_EXPIRED_MONTH)));
        } catch (ParseException e) {
            permitExpiredDate = null;
        }
        Date currentDate;
        try {
            currentDate = dateFormat.parse(dateFormat.format(new Date()));
        } catch (ParseException e) {
            currentDate = null;
        }
        List<Facility> facilities = facilityDao.findActiveFacilityBySiteIds(siteIds, false, 0);
        List<String> facilityIds = persistedEntityUtil.getIds(facilities);
        List<FacilityPermit> facilityPermits = facilityPermitDao.getExpiredPermits(facilityIds, permitExpiredDate, currentDate);

        // Filter facilities with expired permits
        List<Facility> facilitiesWithExpiredPermits = new ArrayList<>();
        Set<String> facilityIdsWithExpiredPermits = new HashSet<>();
        facilityPermits.forEach(facilityPermit -> facilityIdsWithExpiredPermits.add(facilityPermit.facilityRef.id));
        facilities.forEach(facility -> {
            if (facilityIdsWithExpiredPermits.contains(facility.getId())) {
                facilitiesWithExpiredPermits.add(facility);
            }
        });
        return setFacilitySummaryFields(facilitiesWithExpiredPermits);
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        return config != null ? config.value : null;
    }

    public List<FacilityGrant> getFacilityGrantsByFacilityId(String facilityId) throws ApplicationException {
        return facilityGrantDao.getFacilityGrantsByFacilityId(facilityId);
    }

    public FacilityGrant getCurrentFacilityGrantById(String grantId) throws ApplicationException {
        return facilityGrantDao.findById(grantId);
    }

    public FacilityGrant addFacilityGrant(FacilityGrant grant) throws ApplicationException {
        FacilityRef facilityRef = getFacilityById(grant.facilityRef.id).getRef();
        grant.facilityRef = facilityRef;
        return facilityGrantDao.insert(grant);
    }

    public FacilityGrant updateFacilityGrant(FacilityGrant grant) {
        return facilityGrantDao.update(grant);
    }

    public FacilityGrant updateFacilityGrantAmendments(FacilityGrant grant) {
        FacilityGrant facilityGrant = facilityGrantDao.findById(grant.getId());

        if (null != facilityGrant) {
            // We only want to overwrite the amendment list
            facilityGrant.instrumentAmendmentList = grant.instrumentAmendmentList;
            facilityGrant = facilityGrantDao.update(facilityGrant);
        }

        return facilityGrant;
    }

    public List<FacilityGrant> deleteFacilityGrant(String grantId) throws ApplicationException {
        FacilityGrant facilityGrant = facilityGrantDao.findById(grantId);
        facilityGrantDao.deleteById(grantId);
        return getFacilityGrantsByFacilityId(facilityGrant.facilityRef.id);
    }

    public List<String> getDocumentTypes() {
        RealPropertyConfig config = realPropertyConfigDao.getDocumentTypes();
        List<String> documentTypes = new ArrayList<>();
        if(config != null){
            documentTypes = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.Yes);
        }
        return documentTypes;
    }

    public BulkUpdateResult bulkUpdateFacilitiesActive(List<String> facilityIds) {
        return bulkUpdateActiveStatus(facilityIds, true);
    }

    public BulkUpdateResult bulkUpdateFacilitiesInactive(List<String> facilityIds) {
        return bulkUpdateActiveStatus(facilityIds, false);
    }

    private BulkUpdateResult bulkUpdateActiveStatus(List<String> facilityIds, boolean isActive) {
        if (ListUtil.isEmpty(facilityIds))
            throw new ApplicationException(STR_ERR_FACILITY_NOT_EXISTS);

        List<Facility> facilities = facilityDao.findByIds(facilityIds);
        if (ListUtil.isEmpty(facilities))
            throw new ApplicationException(STR_ERR_FACILITY_NOT_EXISTS);

        List<String> foundFacilityIds = facilities.stream().map(Facility::getId).collect(Collectors.toList());

        int succeedCount = facilityDao.updateFacilitiesActive(foundFacilityIds, isActive);

        BulkUpdateResult result = new BulkUpdateResult();
        if (succeedCount == 0) {
            throw new ApplicationException("All of selected facilities failed in updating facility active status");
        } else if (succeedCount == facilityIds.size()) {
            result.succeedItems = facilityIds;
        } else {
            String errMsg = "Changing facility active status failed due to Facility database document update";
            facilities = facilityDao.findByIds(foundFacilityIds);

            for (Facility facility : facilities) {
                if (facility.isFacilityActive != isActive) {
                    FailedItem failedItem = new FailedItem();
                    failedItem.id = facility.getId();
                    failedItem.errorMsg = errMsg;
                    result.failedItems.add(failedItem);
                } else {
                    result.succeedItems.add(facility.getId());
                }
            }
        }

        return result;
    }
    private int getConfigValueInt(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config  == null || config.value == null) {
            throw new ApplicationException("Configuration not found for " + name);
        }

        return Integer.parseInt(config.value);
    }

    public Facility updateFacilityContacts(String id, List<FacilityBusinessContact> contacts) {
        Facility facility = getFacilityById(id);
        facility.businessContacts = contacts;
        return updateFacility(facility);
    }

    public FacilityCOBieExportData getCOBieExportDataByFacilityId(String facilityId) {
        FacilityCOBieExportData exportData = new FacilityCOBieExportData();
        Facility facility = facilityDao.findById(facilityId);
        FacilityMeasurement measurement = facilityMeasurementDao.getFacilityMeasurementByFacilityIdType(facility.getId(), "Primary");

        exportData.facilityNumber = facility.facilityNumber;
        exportData.facilityName = facility.name;
        if (facility.facilityTypeRef != null) {
            exportData.facilityTypeName = facility.facilityTypeRef.name;
        }
        if (facility.siteRef != null) {
            exportData.siteName = facility.siteRef.name;
        }
        exportData.areaMeasurement = measurement.value;
        exportData.areaUnitOfMeasure = measurement.uomCode;
        return exportData;
    }

    public List<Facility> getFacilitiesBySiteAndOrg(String siteId, String managedByNodeRefId, String selectedStatus) {
        return facilityDao.getFacilitiesBySiteAndOrg(siteId, managedByNodeRefId, selectedStatus);
    }

    public boolean isContactInFacility(String contactId) {
        return facilityDao.isContactInFacility(contactId);
    }

    public Facility updateFacilityAttributes(String id, List<FacilityAttributeRef> facilityAttribute) {
        Facility facility = getFacilityById(id);
        facility.facilityAttributeList = facilityAttribute;
        return updateFacility(facility);
    }
}
