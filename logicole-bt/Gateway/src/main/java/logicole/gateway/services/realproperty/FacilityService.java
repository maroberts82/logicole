package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IFacilityMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.organization.ScopeQuery;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FCMarketInfo;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAcquisition;
import logicole.common.datamodels.realproperty.facility.FacilityAdditional;
import logicole.common.datamodels.realproperty.facility.FacilityAddress;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContact;
import logicole.common.datamodels.realproperty.facility.FacilityBusinessContactDetail;
import logicole.common.datamodels.realproperty.facility.FacilityChildrenStatus;
import logicole.common.datamodels.realproperty.facility.FacilityClassification;
import logicole.common.datamodels.realproperty.facility.FacilityCondition;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityDmlssSync;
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
import logicole.common.datamodels.realproperty.facility.FacilitySearchInput;
import logicole.common.datamodels.realproperty.facility.FacilityStructural;
import logicole.common.datamodels.realproperty.facility.FacilitySummary;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewType;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisId;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityDashboardInfo;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitType;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitTypeRef;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.system.InitializationRoutineRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.asset.AssetGroupService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.asset.BusinessContactService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.dmlsssync.FacilityDmlssService;
import logicole.gateway.services.realpropertyproject.ProjectService;
import logicole.gateway.services.realpropertyproject.RequirementService;
import logicole.gateway.services.realpropertysection.SectionService;
import logicole.gateway.services.spacemanagement.SpaceManagementService;
import logicole.gateway.services.system.NotificationService;
import logicole.gateway.services.user.RoleService;
import logicole.gateway.services.workorder.WorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class FacilityService extends BaseGatewayService<IFacilityMicroserviceApi> {

    private static final String REAL_PROPERTY_ASSET_PROGRAM_MANAGER_ROLE_ID = "5c927d9e66355b3a64dd12aa";
    private static final List<String> REAL_PROPERTY_ROLES_TO_NOTIFY =
            Collections.unmodifiableList(Arrays.asList(
                    REAL_PROPERTY_ASSET_PROGRAM_MANAGER_ROLE_ID));

    private static final String SITE_ACTIVE_MSG = "The site associated with the facility must be active.";

    private static final String DUPLICATE_CONFIGURATIONS_MSG = "Duplicate Facility Configurations found. Each configuration must use a unique Category Code.";

    private static final String OPERATIONAL_STATUS_IS_REQUIRED_MSG = "Operational Status is required when a Real Property Unique Identifier (RPUID) is entered.";

    private static final String HISTORIC_STATUS_NOT_EVALUATED_CODE = "NEV";
    private static final String HISTORIC_STATUS_CODE_REQUIRED_MSG = "If an Historic Status Date is provided then an Historic Status code (other than NEV) is required.";
    private static final String HISTORIC_STATUS_DATE_REQUIRED_MSG = "If an Historic Status code (other than NEV) is provided then an Historic Status Date is required.";
    private static final String FACILITY_RPUID_MUST_BE_UNIQUE_MSG = "The Facility RPUID must be unique.  The RPUID provided is already assigned to another Facility.";

    private static final int MAX_BULK_UPDATE_FACILITIES = 1;

    @Inject
    FacilityDmlssService facilityDmlssService;

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    InstallationService installationService;

    @Inject
    NotificationService notificationService;

    @Inject
    SpaceManagementService spaceManagementService;

    @Inject
    AssetService assetService;

    @Inject
    AssetGroupService assetGroupService;

    @Inject
    SectionService sectionService;

    @Inject
    WorkOrderService workOrderService;

    @Inject
    ProjectService projectService;

    @Inject
    RequirementService requirementService;

    @Inject
    RealPropertyLookupService realPropertyLookupService;

    @Inject
    RoleService roleService;

    @Inject
    BusinessContactService businessContactService;
    
    @Inject
    OrganizationService organizationService;


    public FacilityService() {
        super("RealProperty");
    }

    public Facility getFacilityById(String id) {
        return microservice.getFacilityById(id);
    }

    public List<Facility> getFacilitiesByIds(List<String> ids) {
        return microservice.getFacilitiesByIds(ids);
    }

    public List<FacilityRef> getFacilityRefsByIds(List<String> ids) {
        List<Facility> facilities = microservice.getFacilitiesByIds(ids);
        List<FacilityRef> facilityRefs = new ArrayList<>();
        facilities.forEach(facility -> facilityRefs.add(facility.getRef()));
        return facilityRefs;
    }


    public List<Facility> getAllFacilities() {
        SearchInput searchInput = new SearchInput();
        return microservice.getFacilitiesBySearch(searchInput);
    }

    public List<String> getUserFacilityIdList(String selectedStatus) {
        return microservice.getFacilityIdListByUserOrgId(currentUserBT.getCurrentNodeId(), selectedStatus);
    }

    public List<FacilitySummary> getFacilitySummaries(SearchInput searchInput) {
        if (StringUtil.isEmptyOrNull(searchInput.searchText) || searchInput.searchText.trim().length() < 3) {
            throw new ApplicationException("Search criteria must be at least 3 characters");
        }

        List<Organization> markets = getAllMarkets();
        FacilitySearchInput fcSearchInput = new FacilitySearchInput(searchInput, markets);
        return microservice.getFacilitySummariesBySearch(fcSearchInput);
    }

    private List<Organization> getAllMarkets() {
    	ScopeQuery scopeQuery = new ScopeQuery();
    	scopeQuery.nodeTypeName = "Market";// OrganizationType.MARKET_TYPE_NAME;
    	List<String> scopeList = new ArrayList<>();
    	scopeList.add(OrganizationConstants.ROOT_ORG_ID);
    	scopeQuery.scopeList = scopeList;
    	return organizationService.getOrganizationsInScopeByOrganizationTypeName(scopeQuery);
    }
    
    public List<FacilitySummary> getFacilitiesBySiteUid(String rpsuid) {
    	return getFacilitiesBySiteUid(rpsuid, true);
    }
    
    public List<FacilitySummary> getFacilitiesBySiteUid(String rpsuid, boolean filtered ) {
    	List<FacilitySummary> facilitySummaryList =  microservice.getFacilitiesBySiteUid(rpsuid);
    	if ( filtered ) {
    		return filterFacilitySummaryList(facilitySummaryList);
    	}
    	else {
    		return facilitySummaryList;
    	}
    }

    public List<FacilitySummary> getActiveFacilitiesBySiteUid(String rpsuid, boolean filtered) {
        List<FacilitySummary> facilitySummaryList = microservice.getActiveFacilitiesBySiteUid(rpsuid);
        if (filtered) {
            return filterFacilitySummaryList(facilitySummaryList);
        } else {
            return facilitySummaryList;
        }
    }

    public List<FacilitySummary> getFacilitiesBySiteId(String siteId) {
        return microservice.getFacilitiesBySiteId(siteId);
    }

    private List<FacilitySummary> filterFacilitySummaryList(List<FacilitySummary> facilitySummaryList) {
    	if (ListUtil.isEmpty(facilitySummaryList)) {
    		return facilitySummaryList;
    	}
    	
    	List<FacilitySummary> filteredFacilitySummaryList = new ArrayList<>();
    	for(FacilitySummary facilitySummary : facilitySummaryList ) {
    		if ( hasRPFuncEnabled(facilitySummary.managedByNodeRef)) {
    			filteredFacilitySummaryList.add(facilitySummary);
    		}
    	}
    	
    	return filteredFacilitySummaryList;
    }
    

    private boolean hasRPFuncEnabled(OrganizationRef orgRef) {
    	return organizationService.hasRPFuncEnabled(Arrays.asList(orgRef));
    }
    
    public List<FacilitySummary> getActiveFacilitiesBySiteId(String siteId) {
    	List<FacilitySummary> facilitySummaryList = microservice.getActiveFacilitiesBySiteId(siteId);
    	
    	return filterFacilitySummaryList(facilitySummaryList);
    }

    public List<SiteRef> getSiteRefsByFacilityIds(List<String> facilityIds, boolean isActive) {
        return microservice.getSiteRefsByFacilityIds(facilityIds, isActive);
    }

    public Facility getFacilityByRpuid(String rpuid) {
        return microservice.getFacilityByRpuid(rpuid);
    }

    private void sendEmail(ENotificationType type, Facility facility) {
        FacilityEmailWrapper facilityEmailWrapper = new FacilityEmailWrapper();
        facilityEmailWrapper.notificationType = type;
        facilityEmailWrapper.facility = facility;

        // Find the Installation name...
        String installName = "";
        Installation installation = installationService.getInstallationForSite(facility.siteRef.id);
        if (installation != null) {
            installName = installation.name;
        }

        for (String role : REAL_PROPERTY_ROLES_TO_NOTIFY) {
            facilityEmailWrapper.name = roleService.getRoleById(role).name;

            List<String> emails = new ArrayList<>();
            emails.add(currentUserBT.getCurrentUser().profile.email);
            facilityEmailWrapper.emails = emails;

            EmailMessage emailMessage = microservice.getFacilityEmailNotification(installName, facilityEmailWrapper);
            notificationService.sendEmail(emailMessage);
        }
    }

    private boolean isSiteInactive(String rpsuid) {
        boolean isSiteInactive = true;
        Site site = installationService.getSiteByUid(rpsuid);
        if (site.isRecordActive) {
            isSiteInactive = false;
        }
        return isSiteInactive;
    }

    public Facility createFacility(String siteUid, Facility facility) {
        if (isSiteInactive(facility.siteRef.rpsuid)) {
            throw new ApplicationException(SITE_ACTIVE_MSG);
        }

        if (facility.managedByNodeRef == null) {
            throw new ApplicationException("Missing Responsible Organization !!");
        }
        if ((facility.rpaOperationalStatusRef == null) || StringUtil.isEmptyOrNull(facility.rpaOperationalStatusRef.code)
                && !StringUtil.isEmptyOrNull(facility.facilityRpuid)) {
            throw new ApplicationException(OPERATIONAL_STATUS_IS_REQUIRED_MSG);
        }

        // DSE-5390 - when Statement of Conditions is not required, set Statement of Conditions date to null so DMLSS sync works
        if (!facility.isStatementConditionRequired) {
            facility.statementConditionReqDate = null;
        }

        // DSE-5390 - when Equivalency is not required, set Equivalency date to null so DMLSS sync works
        if (!facility.isEquivalencyRequired) {
            facility.equivalencyDate = null;
        }

        if (StringUtil.isEmptyOrNull(facility.facilityRpuid) || isFacilityRpuidUnique(facility.facilityRpuid)) {
            facility.lastAuditBy = "None";
            facility.lastAuditDate = new Date();
            Facility createdFacility = microservice.createFacility(siteUid, facility);

            updateFacilityManagedByInSiteAndInstallation(createdFacility);

            sendEmail(ENotificationType.FACILITY_CREATE, createdFacility);

            facilityDmlssService.syncFacility(createdFacility);

            return createdFacility;
        } else {
            throw new ApplicationException(FACILITY_RPUID_MUST_BE_UNIQUE_MSG);
        }
    }

    public Facility updateFacility(Facility facility) {
        if (isSiteInactive(facility.siteRef.rpsuid)) {
            throw new ApplicationException(SITE_ACTIVE_MSG);
        }

        // DSE-5390 - when Statement of Conditions is not required, set Statement of Conditions date to null so DMLSS sync works
        if (!facility.isStatementConditionRequired) {
            facility.statementConditionReqDate = null;
        }

        // DSE-5390 - when Equivalency is not required, set Equivalency date to null so DMLSS sync works
        if (!facility.isEquivalencyRequired) {
            facility.equivalencyDate = null;
        }

        Facility originalFacility = microservice.getFacilityById(facility.getId());

        if (StringUtil.isEmptyOrNull(facility.facilityRpuid)
                || StringUtil.safeEquals(originalFacility.facilityRpuid, facility.facilityRpuid)
                || isFacilityRpuidUnique(facility.facilityRpuid)
        ) {
            return updateFacilityWithNoChecks(facility);
        } else {
            throw new ApplicationException(FACILITY_RPUID_MUST_BE_UNIQUE_MSG);
        }
    }

    public Facility setFacilityActive(String id, Boolean cascade) {
        // first check to see if the associated site is active, before allowing this facility to become active
        Facility facilityToCheck = microservice.getFacilityById(id);
        Site site = installationService.getSiteById(facilityToCheck.siteRef.id);
        if (site.isRecordActive) {
            Facility facility = microservice.setFacilityActive(id);
            if (cascade) {
                this.setFacilityChildrenActiveFacilityIds(Collections.singletonList(id));
            }
            sendEmail(ENotificationType.FACILITY_SET_ACTIVE, facility);
            return facility;
        } else {
            throw new ApplicationException("The Record Status of the Site (" + site.name + ") associated with this Facility is Inactive.  Therefore, the Facility cannot be set to Active.");
        }
    }

    public void setFacilityChildrenActiveFacilityIds(List<String> ids) {
        spaceManagementService.setRoomsActiveByFacilityIds(ids);
        assetService.setAssetsActiveByFacilityIds(ids);
        sectionService.setSectionsActiveByFacilityIds(ids);
        projectService.updateProjectsActiveByFacilityIds(ids);
        requirementService.updateRequirementsActiveByFacilityIds(ids);
    }

    public Facility setFacilityInactive(String id) {
        // Check the following before setting to inactive.
        // 1) Active Rooms
        // 2) Active Equipment
        // 3) Active sections
        // 4) Open Work Orders
        // 5) Active Projects
        // 6) Active Requirements

        if (this.checkFacilityHasActiveChildren(id)) {
            throw new ApplicationException("This Facility can not be set to inactive because it is referenced by active/open records");
        }

        Facility facility = microservice.setFacilityInactive(id);
        sendEmail(ENotificationType.FACILITY_SET_INACTIVE, facility);
        return facility;
    }

    public boolean checkFacilityHasActiveChildren(String id) {
        if (spaceManagementService.getRoomStatusCountByFacilityId(id, true) > 0
                || assetService.getAssetStatusCountByFacilityId(id, true) > 0
                || sectionService.getSectionStatusCountByFacilityId(id, true) > 0
                || workOrderService.getOpenWorkOrderCountByFacilityId(id) > 0
                || projectService.getProjectStatusCountByFacilityId(id, true) > 0
                || requirementService.getRequirementStatusCountByFacilityId(id, true) > 0
        ) {
            return true;
        } else {
            return false;
        }
    }

    public List<FacilityChildrenStatus> getFacilityChildrenStatusCounts(String id, Boolean isActive) {
        List<FacilityChildrenStatus> childrenStatusCounts = new ArrayList<>();

        String statusText = isActive ? "Active" : "Inactive";

        long roomCount = spaceManagementService.getRoomStatusCountByFacilityId(id, isActive);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("Room", "Record Status", statusText, roomCount));

        long assetCount = assetService.getAssetStatusCountByFacilityId(id, isActive);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("RP Equipment", "Record Status", statusText, assetCount));

        long sectionCount = sectionService.getSectionStatusCountByFacilityId(id, isActive);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("Section", "Record Status", statusText, sectionCount));

        long workOrderOpenCount = workOrderService.getOpenWorkOrderCountByFacilityId(id);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("Work Order", "Record Status", "Open", workOrderOpenCount));

        long projectCount = projectService.getProjectStatusCountByFacilityId(id, isActive);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("Project", "Record Status", statusText, projectCount));

        long requirementCount = requirementService.getRequirementStatusCountByFacilityId(id, isActive);
        childrenStatusCounts.add(this.setFacilityChildrenStatus("Requirement", "Record Status", statusText, requirementCount));

        return childrenStatusCounts;
    }

    private FacilityChildrenStatus setFacilityChildrenStatus(String childType, String statusType, String statusValue, long count) {
        FacilityChildrenStatus facilityChildrenStatus = new FacilityChildrenStatus();
        facilityChildrenStatus.childType = childType;
        facilityChildrenStatus.statusType = statusType;
        facilityChildrenStatus.statusValue = statusValue;
        facilityChildrenStatus.count = count;
        return facilityChildrenStatus;
    }

    public FacilityAddress updateFacilityAddress(FacilityAddress facilityAddress) {
        Facility updatedFacility = microservice.updateFacilityAddress(facilityAddress);

        FacilityAddress updatedFacilityAddress = new FacilityAddress();
        updatedFacilityAddress.facilityId = updatedFacility.getId();
        updatedFacilityAddress.facilityAddress = updatedFacility.facilityAddress;

        facilityDmlssService.syncFacility(updatedFacility);

        return updatedFacilityAddress;
    }

    public FacilityGeoLocation updateFacilityGeoLocation(FacilityGeoLocation facilityGeoLocation) {
        Facility updatedFacility = microservice.updateFacilityGeoLocation(facilityGeoLocation);

        FacilityGeoLocation updatedFacilityGeoLocation = new FacilityGeoLocation();
        updatedFacilityGeoLocation.facilityId = updatedFacility.getId();
        updatedFacilityGeoLocation.geoLocation = updatedFacility.geoLocation;

        return updatedFacilityGeoLocation;
    }

    public List<FacilityAllocation> getFacilityAllocationByFacilityId(String facilityId, boolean includeDeletedDmisIds) {
            List<FacilityAllocation> facilityAllocations =  microservice.getFacilityAllocationByFacilityId(facilityId);
            if (includeDeletedDmisIds){
                return facilityAllocations;
            } else {
                List<FacilityAllocation> facilityAllocationList = new ArrayList<>();
                List<DmisId> dmisIdList = realPropertyLookupService.getAllDmis();
                for (FacilityAllocation fa : facilityAllocations){
                    if (dmisIdList.stream().anyMatch(dmisId -> dmisId.dmisId.equals(fa.dmisIdRef.dmisId))){
                        facilityAllocationList.add(fa);
                    }
                }
                return facilityAllocationList;
            }
    }

    public FacilityAllocation addFacilityAllocation(FacilityAllocation allocation,
                                                    boolean isForNewFacility) {

        // When Facility Allocation gets added, send the new Facility Allocation to Legacy system (DMLSS)
        FacilityAllocation addFacilityAllocation = microservice.addFacilityAllocation(allocation);
        if (!isForNewFacility) {
            facilityDmlssService.syncFacilityAllocation(addFacilityAllocation, ERealPropertyAction.CREATE);
        }
        return addFacilityAllocation;
    }

    public FacilityAllocation updateFacilityAllocation(FacilityAllocation allocation) {

        // When Facility Allocation gets updated, send the update to Legacy system (DMLSS)
        FacilityAllocation updateFacilityAllocation = microservice.updateFacilityAllocation(allocation);
        facilityDmlssService.syncFacilityAllocation(updateFacilityAllocation, ERealPropertyAction.UPDATE);
        return updateFacilityAllocation;
    }

    public boolean deleteFacilityAllocation(@QueryParam("id") String id) {

        // When Facility Allocation gets deleted, send the request to delete from Legacy system (DMLSS)
        FacilityAllocation deleteFacilityAllocation = microservice.deleteFacilityAllocation(id);
        facilityDmlssService.syncFacilityAllocation(deleteFacilityAllocation, ERealPropertyAction.DELETE);
        return true;
    }

    public List<FacilityFunction> getFacilityFunctionByFacilityId(String facilityId) {
        return microservice.getFacilityFunctionByFacilityId(facilityId);
    }

    public FacilityFunction addFacilityFunction(FacilityFunction facilityFunction) {

        // When Facility Function gets added, send the new Facility Function to Legacy system (DMLSS)
        FacilityFunction addFacilityFunction = microservice.addFacilityFunction(facilityFunction);
        facilityDmlssService.syncFacilityFunction(addFacilityFunction, ERealPropertyAction.CREATE);
        return addFacilityFunction;
    }

    public FacilityFunction updateFacilityFunction(FacilityFunction facilityFunction) {

        // When Facility Function gets updated, send the update to Legacy system (DMLSS)
        FacilityFunction updateFacilityFunction = microservice.updateFacilityFunction(facilityFunction);
        facilityDmlssService.syncFacilityFunction(updateFacilityFunction, ERealPropertyAction.UPDATE);
        return updateFacilityFunction;
    }

    public boolean deleteFacilityFunction(String id) {

        // When Facility Function gets deleted, send the request to delete to Legacy system (DMLSS)
        FacilityFunction deleteFacilityFunction = microservice.deleteFacilityFunction(id);
        facilityDmlssService.syncFacilityFunction(deleteFacilityFunction, ERealPropertyAction.DELETE);
        return true;
    }

    public List<FacilityConfiguration> getFacilityConfigurationByFacilityId(String facilityId) {
        return microservice.getFacilityConfigurationByFacilityId(facilityId);
    }

    public FacilityConfiguration addFacilityConfiguration(FacilityConfiguration facilityConfiguration,
                                                          boolean isForNewFacility) {

        if (configurationDuplicatesExist("ADD", facilityConfiguration)) {
            throw new ApplicationException(DUPLICATE_CONFIGURATIONS_MSG);
        }

        // When Facility Configuration gets added, send the new Facility Configuration to Legacy system (DMLSS)
        FacilityConfiguration addFacilityConfiguration = microservice.addFacilityConfiguration(facilityConfiguration);
        if (!isForNewFacility) {
            facilityDmlssService.syncFacilityConfiguration(addFacilityConfiguration, ERealPropertyAction.CREATE);
        }
        return addFacilityConfiguration;
    }

    public FacilityConfiguration updateFacilityConfiguration(FacilityConfiguration facilityConfiguration) {

        if (configurationDuplicatesExist("UPDATE", facilityConfiguration)) {
            throw new ApplicationException(DUPLICATE_CONFIGURATIONS_MSG);
        }

        // When Facility Configuration gets updated, send the update to Legacy system (DMLSS)
        FacilityConfiguration updateFacilityConfiguration = microservice.updateFacilityConfiguration(facilityConfiguration);
        facilityDmlssService.syncFacilityConfiguration(updateFacilityConfiguration, ERealPropertyAction.UPDATE);

        return updateFacilityConfiguration;
    }

    private boolean configurationDuplicatesExist(String addOrUpdate, FacilityConfiguration facilityConfiguration) {
        boolean configurationDuplicatesExist = false;

        // retrieve the current facility configurations associated with the target facility from the database
        List<FacilityConfiguration> fcList = getFacilityConfigurationByFacilityId(facilityConfiguration.facilityRef.getId());

        // build list of facilityConfigurationDesignCategoryCodeIds using retrieved data
        List<String> fcDesignCategoryCodeIdList = new ArrayList<>();
        if (addOrUpdate.equals("UPDATE")) {
            for (FacilityConfiguration fc : fcList) {
                // if this is the facility configuration being updated, use the update
                if (fc.getId().equals(facilityConfiguration.getId())) {
                    fcDesignCategoryCodeIdList.add(facilityConfiguration.designCategoryCodeId);
                } else {  // if this is not the facility configuration being updated, use the existing fc
                    fcDesignCategoryCodeIdList.add(fc.designCategoryCodeId);
                }
            }
        } else {
            // handling an ADD
            // build the list from the configurations retrieved from the database
            for (FacilityConfiguration fc : fcList) {
                fcDesignCategoryCodeIdList.add(fc.designCategoryCodeId);
            }
            // add the new configuration
            fcDesignCategoryCodeIdList.add(facilityConfiguration.designCategoryCodeId);
        }

        // Create a hash set from the list using set constructor
        Set<String> fcDesignCategoryCodeIdSet = new HashSet<>(fcDesignCategoryCodeIdList);

        // A Set (by definition) does not include duplicates.  The fcDesignCategoryCodeIdList might.
        // compare the list size to the set size
        // if they are not the same size then the list contains duplicates
        if (fcDesignCategoryCodeIdSet.size() != fcDesignCategoryCodeIdList.size()) {
            configurationDuplicatesExist = true;
        }

        return configurationDuplicatesExist;
    }

    public boolean deleteFacilityConfiguration(String id) {

        // When Facility Configuration gets deleted, send the request to delete to Legacy system (DMLSS)
        FacilityConfiguration deleteFacilityConfiguration = microservice.deleteFacilityConfiguration(id);
        facilityDmlssService.syncFacilityConfiguration(deleteFacilityConfiguration, ERealPropertyAction.DELETE);
        return true;
    }

    public List<FacilityMeasurement> getFacilityMeasurementByFacilityId(String facilityId) {
        return microservice.getFacilityMeasurementByFacilityId(facilityId);
    }

    public FacilityMeasurement updateFacilityMeasurement(FacilityMeasurement measurement) {

        // When Facility Measurement gets updated, send the new Facility Measurement to Legacy system (DMLSS)
        FacilityMeasurement updateFacilityMeasurement = microservice.updateFacilityMeasurement(measurement);
        facilityDmlssService.syncFacilityMeasurement(updateFacilityMeasurement, ERealPropertyAction.UPDATE);

        return updateFacilityMeasurement;
    }

    public FacilityMeasurement addFacilityMeasurement(FacilityMeasurement measurement) {

        FacilityMeasurement addFacilityMeasurement = microservice.addFacilityMeasurement(measurement);
        facilityDmlssService.syncFacilityMeasurement(addFacilityMeasurement, ERealPropertyAction.UPDATE);

        return addFacilityMeasurement;
    }

    public boolean deleteFacilityMeasurement(String id) {

        // When Facility Measurement gets deleted, send the new Facility Measurement to Legacy system (DMLSS)
        FacilityMeasurement deleteFacilityMeasurement = microservice.deleteFacilityMeasurement(id);
        facilityDmlssService.syncFacilityMeasurement(deleteFacilityMeasurement, ERealPropertyAction.UPDATE);

        return true;
    }


    public FacilityCondition getFacilityConditionByFacilityId(String facilityId) {
        return microservice.getFacilityConditionByFacilityId(facilityId);
    }

    public FacilityCondition updateFacilityCondition(FacilityCondition condition) {
        // When Facility Condition gets updated, send the new Facility Condition to Legacy system (DMLSS)
        Facility updatedFacility = microservice.updateFacilityCondition(condition);
        facilityDmlssService.syncFacility(updatedFacility);

        return getFacilityCondition(updatedFacility);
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
    
    public List<FacilityBusinessContactDetail> updateFacilityContacts(String id, List<FacilityBusinessContact> contacts) {
        Facility facility = microservice.updateFacilityContacts(id, contacts);
        return getFacilityContactsByIds(contacts);
    }

    public List<Note> getFacilityNotes(String facilityId) {
        return microservice.getFacilityNotes(facilityId);
    }

    public Facility saveFacilityNote(String facilityId, @NotNull Note note) {
        return microservice.saveFacilityNote(facilityId, note);
    }

    public Facility saveFacilityNotes(String facilityId, List<Note> notes) {
        return microservice.saveFacilityNotes(facilityId, notes);
    }

    public Facility deleteFacilityNote(String facilityId, String noteId) {
        return microservice.deleteFacilityNote(facilityId, noteId);
    }

    public Facility deleteFacilityNotes(@QueryParam("facilityId") String facilityId, List<String> noteIds) {
        return microservice.deleteFacilityNotes(facilityId, noteIds);
    }

    public List<FacilityOccupancy> getFacilityOccupancyByFacilityId(String facilityId) {
        return microservice.getFacilityOccupancyByFacilityId(facilityId);
    }

    public FacilityOccupancy addFacilityOccupancy(FacilityOccupancy occupancy, boolean isForNewFacility) {

        // When Facility Occupancy gets added, send the update to Legacy system (DMLSS)
        FacilityOccupancy newFacilityOccupancy = microservice.addFacilityOccupancy(occupancy);
        if (!isForNewFacility) {
            facilityDmlssService.syncFacilityOccupancy(newFacilityOccupancy, ERealPropertyAction.CREATE);
        }

        return newFacilityOccupancy;
    }

    public FacilityOccupancy updateFacilityOccupancy(FacilityOccupancy occupancy) {

        // When Facility Occupancy gets updated, send the update to Legacy system (DMLSS)
        FacilityOccupancy updatedFacilityOccupancy = microservice.updateFacilityOccupancy(occupancy);
        facilityDmlssService.syncFacilityOccupancy(updatedFacilityOccupancy, ERealPropertyAction.UPDATE);

        return updatedFacilityOccupancy;
    }

    public boolean deleteFacilityOccupancy(String id) {

        // When Facility Occupancy gets deleted, send the update to Legacy system (DMLSS)
        FacilityOccupancy deletedFacilityOccupancy = microservice.deleteFacilityOccupancy(id);
        facilityDmlssService.syncFacilityOccupancy(deletedFacilityOccupancy, ERealPropertyAction.DELETE);

        return true;
    }

    public List<FacilityPermit> getFacilityPermitByFacilityId(String id) {
        return microservice.getFacilityPermitByFacilityId(id);
    }

    public FacilityPermit addFacilityPermit(FacilityPermit facilityPermit, boolean isForNewFacility) {

        // When Facility Permit gets added, send the new Facility Permit to Legacy system (DMLSS)
        FacilityPermit addFacilityPermit = microservice.addFacilityPermit(facilityPermit);

        if (!isForNewFacility) {
            facilityDmlssService.syncFacilityPermit(addFacilityPermit, ERealPropertyAction.CREATE);
        }

        return addFacilityPermit;
    }

    public FacilityPermit updateFacilityPermit(FacilityPermit facilityPermit) {

        FacilityPermit updateFacilityPermit = microservice.updateFacilityPermit(facilityPermit);
        facilityDmlssService.syncFacilityPermit(updateFacilityPermit, ERealPropertyAction.UPDATE);
        return updateFacilityPermit;
    }

    public boolean deleteFacilityPermit(String id) {

        FacilityPermit deleteFacilityPermit = microservice.deleteFacilityPermit(id);
        facilityDmlssService.syncFacilityPermit(deleteFacilityPermit, ERealPropertyAction.DELETE);

        return true;
    }

    public List<FacilityReview> getFacilityReviewByFacilityId(String facilityId) {
        return microservice.getFacilityReviewByFacilityId(facilityId);
    }

    public boolean updateFacilityReviews(List<FacilityReview> facilityReviews) {
        String facilityId = null;
        for (FacilityReview facilityReview : facilityReviews) {
            if (facilityId == null)
                facilityId = facilityReview.facilityRef == null ? null : facilityReview.facilityRef.id;

            String facilityReviewId = facilityReview.getId();

            if (facilityReview.isMarkedForDelete) {
                if (facilityReviewId != null) {
                    microservice.deleteFacilityReview(facilityReviewId);
                }
            } else if (facilityReviewId == null) {
                microservice.addFacilityReview(facilityReview);
            } else {
                microservice.updateFacilityReview(facilityReview);
            }
        }

        if (facilityId != null) {
            requestFacilityAssetReviewSync(facilityId);
        }
        return true;
    }

    public Integer getMaxUploadSize() {
        return microservice.getMaxUploadSize();
    }

    public FileManager uploadFile(byte[] fileContent, String uploadedFileName) {
        FileManager uploadedFile;

        try {
            uploadedFile = fileManagerAdminService.uploadManaged(fileContent, uploadedFileName);
        } catch (FatalProcessingException e) {
            throw new ApplicationException("Unable to upload the file");
        }

        return uploadedFile;
    }

    public Attachment saveAttachment(String facilityId, Attachment attachmentToSave) {
        return microservice.saveAttachment(facilityId, attachmentToSave);
    }

    public boolean removeAttachment(String facilityId, String fileId) throws IOException {
        //This removes the file
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (FatalProcessingException | ApplicationException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        return microservice.removeAttachment(facilityId, fileId);
    }

    public List<FacilityReview> saveAssetReviews(List<FacilityReview> assetReviews) {
        return microservice.saveAssetReviews(assetReviews);
    }

    public List<FacilityPermit> savePermits(List<FacilityPermit> permits) {
        return microservice.savePermits(permits);
    }

    public List<AssetReviewTypeRef> getAssetReviewRefs() {
        List<AssetReviewType> reviewTypes = realPropertyLookupService.getAllAssetReviewType();
        List<AssetReviewTypeRef> returnList = new ArrayList<>();

        for (AssetReviewType type : reviewTypes) {
            AssetReviewTypeRef typeRef = type.getRef();
            returnList.add(typeRef);
        }
        return returnList;
    }

    public List<PermitTypeRef> getPermitTypeRefs() {
        List<PermitType> permitTypes = realPropertyLookupService.getPermitTypes();
        List<PermitTypeRef> returnList = new ArrayList<>();

        for (PermitType type : permitTypes) {
            PermitTypeRef typeRef = type.getRef();
            returnList.add(typeRef);
        }
        return returnList;
    }

    public List<FacilitySummary> getActiveFacilities() {
        return microservice.getActiveFacilities();
    }

    public FacilityDashboardInfo getFacilityDashboardCounts() {
        return microservice.getFacilityDashboardCounts();
    }

    public FacilityAcquisition updateFacilityAcquisition(FacilityAcquisition facilityAcquisition) {

        Facility updatedFacility = microservice.updateFacilityAcquisition(facilityAcquisition);

        facilityDmlssService.syncFacility(updatedFacility);
        return facilityAcquisition;
    }

    public FacilityFunding updateFacilityFunding(FacilityFunding facilityFunding) {

        // When Facility gets updated, send the update to Legacy system (DMLSS)
        Facility updatedFacility = microservice.updateFacilityFunding(facilityFunding);

        facilityDmlssService.syncFacility(updatedFacility);

        return facilityFunding;
    }

    public FacilityClassification updateFacilityClassification(FacilityClassification facilityClassification) {
        FacilityClassification classification = microservice.updateFacilityClassification(facilityClassification);
        Facility updatedFacility = microservice.getFacilityById(classification.facilityId);

        facilityDmlssService.syncFacility(updatedFacility);
        facilityDmlssService.syncFacilityClassification(facilityClassification);

        return classification;
    }

    public FacilityStructural updateFacilityStructural(FacilityStructural facilityStructural) {

        // If an Historic Status Date is provided then an Historic Status code (other than NEV) is required
        if ((facilityStructural.rpaHistoricStatusDate != null) &&
                (StringUtil.isEmptyOrNull(facilityStructural.rpaHistoricStatusRef.code) || facilityStructural.rpaHistoricStatusRef.code.equals(HISTORIC_STATUS_NOT_EVALUATED_CODE))) {
            throw new ValidationException(HISTORIC_STATUS_CODE_REQUIRED_MSG);
        }

        // If an Historic Status code (other than NEV) is provided then an Historic Status Date is required
        if ((!StringUtil.isEmptyOrNull(facilityStructural.rpaHistoricStatusRef.code) && !facilityStructural.rpaHistoricStatusRef.code.equals(HISTORIC_STATUS_NOT_EVALUATED_CODE)) &&
                (facilityStructural.rpaHistoricStatusDate == null)) {
            throw new ValidationException(HISTORIC_STATUS_DATE_REQUIRED_MSG);
        }

        FacilityStructural structural = microservice.updateFacilityStructural(facilityStructural);
        Facility updatedFacility = microservice.getFacilityById(structural.facilityId);

        facilityDmlssService.syncFacility(updatedFacility);
        return structural;

    }

    public FacilityAdditional updateFacilityAdditional(FacilityAdditional facilityAdditional) {
        FacilityAdditional additional = microservice.updateFacilityAdditional(facilityAdditional);
        Facility updatedFacility = microservice.getFacilityById(additional.facilityId);

        facilityDmlssService.syncFacility(updatedFacility);
        return additional;
    }

    public List<FacilityMeasurement> saveFacilityMeasurements(List<FacilityMeasurement> facilityMeasurements,
                                                              boolean isForNewFacility) {
        List<FacilityMeasurement> measurements = new ArrayList<>();

        for (FacilityMeasurement facilityMeasurement : facilityMeasurements) {
            if (null != facilityMeasurement.getId()) {
                measurements.add(updateFacilityMeasurement(facilityMeasurement));
            } else {
                measurements.add(addFacilityMeasurement(facilityMeasurement));
            }
        }
        return measurements;
    }

    public List<FacilityOccupancy> saveFacilityOccupancies(List<FacilityOccupancy> facilityOccupancies,
                                                           boolean isForNewFacility) {
        List<FacilityOccupancy> occupancies = new ArrayList<>();

        for (FacilityOccupancy facilityOccupancy : facilityOccupancies) {
            if (null != facilityOccupancy.getId()) {
                occupancies.add(updateFacilityOccupancy(facilityOccupancy));
            } else {
                occupancies.add(addFacilityOccupancy(facilityOccupancy, isForNewFacility));
            }
        }
        return occupancies;
    }

    public FacilityHeader updateFacilityHeader(FacilityHeader facilityHeader) {
        if (isSiteInactive(facilityHeader.siteRef.rpsuid)) {
            throw new ApplicationException(SITE_ACTIVE_MSG);
        }

        if ((facilityHeader.rpaOperationalStatusRef == null) || StringUtil.isEmptyOrNull(facilityHeader.rpaOperationalStatusRef.code)
                && !StringUtil.isEmptyOrNull(facilityHeader.facilityRpuid)) {
            throw new ApplicationException(OPERATIONAL_STATUS_IS_REQUIRED_MSG);
        }

        Facility dbFacility = microservice.getFacilityById(facilityHeader.facilityId);
        if ( !dbFacility.managedByNodeRef.id.equals(facilityHeader.managedByNodeRef.id) ) {
        	String errMsg = validateUpdateOrgNode(dbFacility.getId());
        	if ( !StringUtil.isBlankOrNull(errMsg)) {
        		throw new ApplicationException("Cannot update responsible organization due to : " +errMsg);
        	}
        }

        Facility updatedFacility = microservice.updateFacilityHeader(facilityHeader);

        if (!dbFacility.managedByNodeRef.getId().equals(facilityHeader.managedByNodeRef.getId())) {
            updateFacilityManagedByInSiteAndInstallation(updatedFacility);
        }

        if ( !dbFacility.managedByNodeRef.id.equals(updatedFacility.managedByNodeRef.id)) {
        	syncFacilityManagedByNodeRef(updatedFacility.getId(), updatedFacility.managedByNodeRef);
        }

        // When Facility gets updated, send the update to Legacy system (DMLSS)
        String initialStatusId = dbFacility.rpaOperationalStatusRef.id;
        String updatedStatusId = updatedFacility.rpaOperationalStatusRef.id;

        if (!initialStatusId.equals(updatedStatusId)) {
            sendEmail(ENotificationType.FACILITY_STATUS_CHANGE, updatedFacility);
        }

//TODO: From Tom - Why is this commented out?
        facilityDmlssService.syncFacility(updatedFacility);

        return facilityHeader;
    }

    private String validateUpdateOrgNode(String facilityId) {
    	String errMsg = null;
    	if ( requirementService.getOpenRequirementCountByFacilityId(facilityId) > 0 ) {
    		errMsg = "Open Requirement(s) exist";
    	}
    	else if ( projectService.getOpenProjectCountByFacilityId(facilityId) > 0 ) {
    		errMsg = "Open Project(s) exist";
    	}
    	else if ( workOrderService.getOpenWorkOrderCountByFacilityId(facilityId) > 0 ) {
    		errMsg = "Open Work Oder(s) exist";
    	}

    	return errMsg;
    }

    private void syncFacilityManagedByNodeRef(String facilityId, OrganizationRef managedBy) {
    	spaceManagementService.syncFacilityManagedByNodeRef(facilityId, managedBy);
    	assetService.syncFacilityManagedByNodeRef(facilityId, managedBy);
    	assetGroupService.syncFacilityManagedByNodeRef(facilityId, managedBy);
    	sectionService.syncFacilityManagedByNodeRef(facilityId, managedBy);
    }

    private void updateFacilityManagedByInSiteAndInstallation(Facility updatedFacility) {

        Site site = installationService.getSiteById(updatedFacility.siteRef.getId());

        List<Facility> facilities = microservice.findBySiteId(site.getId());
        List<OrganizationRef> facilitySiteManagedByRefs = new ArrayList<>();
        for (Facility facility : facilities) {
            if (!managedByListContainsNode(facilitySiteManagedByRefs, facility.managedByNodeRef)) {
                    facilitySiteManagedByRefs.add(facility.managedByNodeRef);
            }
        }

        site.managedByNodeRef = facilitySiteManagedByRefs;
        // update the list of managedBy nodes in the Site
        installationService.updateSite(site.installationRef.getId(), site);

        List<OrganizationRef> siteInstallationManagedByRefs = new ArrayList<>();
        Installation installation = installationService.getInstallationById(site.installationRef.getId());

        List<Site> installationSites = installationService.getSitesForInstallation(site.installationRef.getId(), false);
        for (Site s : installationSites) {
            if (!s.getId().equalsIgnoreCase(site.getId())) {
                for (OrganizationRef organizationRef : s.managedByNodeRef) {
                    if (!managedByListContainsNode(siteInstallationManagedByRefs, organizationRef)) {
                        siteInstallationManagedByRefs.add(organizationRef);
                    }
                }
            } else {
                for (OrganizationRef organizationRef : facilitySiteManagedByRefs) {
                    if (!managedByListContainsNode(siteInstallationManagedByRefs, organizationRef)) {
                        siteInstallationManagedByRefs.add(organizationRef);
                    }
                }
            }
        }

        installation.managedByNodeRef = siteInstallationManagedByRefs;
        // update the list of managedBy nodes in the Installation
        installationService.updateInstallation(installation);
    }

    private boolean managedByListContainsNode(List<OrganizationRef> facilitySiteManagedByRefs, OrganizationRef ref) {
        boolean contains = false;
        for (OrganizationRef organizationRef : facilitySiteManagedByRefs) {
            if (organizationRef.id.equalsIgnoreCase(ref.id)) {
                contains = true;
                break;
            }
        }
        return contains;
    }

    public boolean isFacilityRpuidUnique(@QueryParam("rpuid") String rpuid) {
        return microservice.isFacilityRpuidUnique(rpuid);
    }

    public Integer getMaxFacilityAttachmentSize() {
        return microservice.getMaxFacilityAttachmentSize();
    }

    public void processRealPropertyDataSyncResponse(RealPropertyDataSyncResponse response) {

        ERealPropertyType realPropertyType = response.type;
        if (realPropertyType == null) {
        } else {
            if (realPropertyType.equals(ERealPropertyType.FACILITY)) {
                microservice.updateFacilitySyncResponse(response);
                if (ERealPropertyAction.CREATE.equals(response.action)) {
                    syncFacilityMeasurementsToDmlss(response.requestId);
                    syncFacilityChildrenToDmlss(response.requestId);
                } else if (ERealPropertyAction.UPDATE.equals(response.action)) {
                    syncFacilityMeasurementsToDmlss(response.requestId);
                }
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_ALLOCATION)) {
                microservice.updateFacilityAllocationSyncResponse(response);
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_CONFIGURATION)) {
                microservice.updateFacilityConfigurationSyncResponse(response);
            }
            //            if (realPropertyType.equals(RealPropertyType.FACILITY_FUNCTION)) {
            //                microservice.updateFacilityFunctionSyncResponse(response);
            //            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_MEASUREMENT_PRIMARY)) {
                microservice.updateFacilityMeasurementSyncResponse(response);
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_MEASUREMENT_SECONDARY)) {
                microservice.updateFacilityMeasurementSyncResponse(response);
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_OCCUPANCY)) {
                microservice.updateFacilityOccupancySyncResponse(response);
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_PERMIT)) {
                microservice.updateFacilityPermitSyncResponse(response);
            }
            if (realPropertyType.equals(ERealPropertyType.FACILITY_REVIEW)) {
                // Only write Failed responses, these are the ones we really need to know about
                if (response.action.toString().equalsIgnoreCase("DELETE") &&
                        response.responseStatus.equalsIgnoreCase("FAILED") ||
                        response.responseStatus.equalsIgnoreCase("REJECTED")) {
                    microservice.updateFacilitySyncResponse(response);
                } else {
                    microservice.updateFacilityReviewSyncResponse(response);
                }
            }
        }
    }

    public List<Facility> findBySiteId(String siteId) {
        return microservice.findBySiteId(siteId);
    }

    public Facility updateFacilityWithNoChecks(Facility facility) {
        Facility updatedFacility = microservice.updateFacility(facility);
        if (!StringUtil.isEmptyOrNull(updatedFacility.siteDodaac)) {
            facilityDmlssService.sendFacilityToDmlss(facility);
        }

        return updatedFacility;
    }

    public InitializationRoutineResult createCategoryCodeRefObjects(InitializationRoutineRef initializationRoutineRef) {
        InitializationRoutineResult result = microservice.createCategoryCodeRefObjects();
        return result;
    }

    public List<FacilityDmlssSync> getFailedFacilitiesToDmlssSync() {
        List<Facility> facilities = microservice.getFailedFacilitiesToDmlssSync();

        List<FacilityDmlssSync> facilitiesDmlssSync = new ArrayList<>();

        if (ListUtil.isEmpty(facilities))
            return facilitiesDmlssSync;

        //TODO: use it for getting installation name
        //  Set<String> siteRpsuids = facilities.stream().map(facility -> facility.siteRef.rpsuid).collect(Collectors.toSet());

        for (Facility facility : facilities) {
            FacilityDmlssSync facilityDmlssSync = new FacilityDmlssSync();
            facilityDmlssSync.id = facility.getId();
            facilityDmlssSync.name = facility.name;
            facilityDmlssSync.facilityNumber = facility.facilityNumber;

            facilityDmlssSync.siteName = facility.siteRef.name;
            facilityDmlssSync.siteDodaac = facility.siteDodaac;

            if (facility.facilityTypeRef != null) {
                facilityDmlssSync.facilityType = facility.facilityTypeRef.name;
            }

            if (facility.rpaCommandClaimantRef != null) {
                facilityDmlssSync.commandClaimantCode = facility.rpaCommandClaimantRef.description;
            }
            facilityDmlssSync.isFacilityActive = facility.isFacilityActive;

            facilityDmlssSync.lastDataSyncResponse = getLastDataSyncResponse(facility.dataSyncResponses);

            facilitiesDmlssSync.add(facilityDmlssSync);
        }

        return facilitiesDmlssSync;
    }

    private RealPropertyDataSyncResponse getLastDataSyncResponse(List<RealPropertyDataSyncResponse> dataSyncResponses) {
        RealPropertyDataSyncResponse syncResponse = null;
        if (!ListUtil.isEmpty(dataSyncResponses)) {
            syncResponse = dataSyncResponses.get(dataSyncResponses.size() - 1);
        }
        return syncResponse;
    }

    public Facility reSyncFacilityToDmlss(String id) {
        Facility facility = getFacilityById(id);
        if (facility != null) {
            facility = facilityDmlssService.sendFacilityToDmlss(facility);
        }

        return facility;
    }

    public Facility syncFacilityChildrenToDmlss(String id) {
        Facility facility = microservice.findFacilityByDataSyncRequestId(id);
        if (facility != null) {
            facility = facilityDmlssService.sendFacilityChildrenToDmlss(facility);
        }

        return facility;
    }

    public void syncFacilityMeasurementsToDmlss(String id) {
        Facility facility = microservice.findFacilityByDataSyncRequestId(id);
        if (facility != null) {
            facilityDmlssService.syncFacilityMeasurements(facility);
        }
    }

    public Facility getFacilityByImageDataId(String imageDataId) {
        return microservice.getFacilityByImageDataId(imageDataId);
    }

    public OrganizationRef getManagedByNodeRef(FacilityRef facilityRef) {
    	OrganizationRef orgRef = null;
    	if ( facilityRef != null && !StringUtil.isEmptyOrNull(facilityRef.id) ) {
    		Facility facility = getFacilityById(facilityRef.id);
    		if ( facility != null ) {
    			orgRef = facility.managedByNodeRef;
    		}
    	}

    	return orgRef;
    }

    public FacilityAllocation getFacilityAllocationByImageDataId(String imageDataId) {
        return microservice.getFacilityAllocationByImageDataId(imageDataId);
    }

    public FacilityConfiguration getFacilityConfigurationByImageDataId(String imageDataId) {
        return microservice.getFacilityConfigurationByImageDataId(imageDataId);
    }

    public FacilityFunction getFacilityFunctionByImageDataId(String imageDataId) {
        return microservice.getFacilityFunctionByImageDataId(imageDataId);
    }

    public FacilityMeasurement getFacilityMeasurementByImageDataId(String imageDataId) {
        return microservice.getFacilityMeasurementByImageDataId(imageDataId);
    }

    public FacilityPermit getFacilityPermitByImageDataId(String imageDataId) {
        return microservice.getFacilityPermitByImageDataId(imageDataId);
    }

    public FacilityReview getFacilityReviewByImageDataId(String imageDataId) {
        return microservice.getFacilityReviewByImageDataId(imageDataId);
    }

    public FacilityOccupancy getFacilityOccupancyByImageDataId(String imageDataId) {
        return microservice.getFacilityOccupancyByImageDataId(imageDataId);
    }

    public boolean requestFacilityAssetReviewSync(String facilityId) {
        Facility facility = getFacilityById(facilityId);
        facilityDmlssService.syncFacilityReviewsToDmlss(facility);
        return true;
    }

    public Facility sendFacilityToDmlss(Facility facility, String dodaac, String action) {
        facility.siteDodaac = dodaac;
        return facilityDmlssService.sendFacilityToDmlss(facility);
    }

    public List<FacilitySummary> getFacilitiesRequiringHistoricEvaluation() {
        return microservice.getFacilitiesRequiringHistoricEvaluation();
    }

    public List<FacilitySummary> getFacilitiesWithExpiringPermits() {
        return microservice.getFacilitiesWithExpiringPermits();
    }

    public List<FacilitySummary> getFacilitiesWithExpiredPermits() {
        return microservice.getFacilitiesWithExpiredPermits();
    }

    public List<FacilityGrant> getFacilityGrantsByFacilityId(@QueryParam("facilityId") String facilityId) throws ApplicationException {
        return microservice.getFacilityGrantsByFacilityId(facilityId);
    }

    public FacilityGrant getCurrentFacilityGrantById(@QueryParam("grantId") String grantId) throws ApplicationException {
        return microservice.getCurrentFacilityGrantById(grantId);
    }

    public FacilityGrant addFacilityGrant(FacilityGrant grant) {
        return microservice.addFacilityGrant(grant);
    }

    public FacilityGrant updateFacilityGrant(FacilityGrant grant) {
        return microservice.updateFacilityGrant(grant);
    }

    public FacilityGrant updateFacilityGrantAmendments(FacilityGrant grant) {
        return microservice.updateFacilityGrantAmendments(grant);
    }

    public List<FacilityGrant> deleteFacilityGrant(@QueryParam("grantId") String grantId) {
        return microservice.deleteFacilityGrant(grantId);
    }

    public List<String> getDocumentTypes() {
        return microservice.getDocumentTypes();
    }

    public BulkUpdateResult bulkUpdateFacilitiesActive(boolean cascade, List<String> facilityIds) {
        if (facilityIds.size() > MAX_BULK_UPDATE_FACILITIES) {
            throw new ApplicationException(String.format(
                    "Only %d %s can be set to active at a time",
                    MAX_BULK_UPDATE_FACILITIES,
                    (MAX_BULK_UPDATE_FACILITIES == 1 ? " facility" : " facilities")
            ));
        }

        BulkUpdateResult result = new BulkUpdateResult();

        // If we set a Facility record to active, the Site must be active, else it fails.
        List<String> qualifiedFacilityIds = validateActiveStatusChange(facilityIds, result.failedItems);

        if (!ListUtil.isEmpty(qualifiedFacilityIds)) {
            BulkUpdateResult facilityServiceResult = microservice.bulkUpdateFacilitiesActive(qualifiedFacilityIds);

            if (cascade) {
                this.setFacilityChildrenActiveFacilityIds(qualifiedFacilityIds);
            }

            result.succeedItems.addAll(facilityServiceResult.succeedItems);
            result.failedItems.addAll(facilityServiceResult.failedItems);
        }

        return result;
    }

    public BulkUpdateResult bulkUpdateFacilitiesInactive(List<String> facilityIds) {
        if (facilityIds.size() > MAX_BULK_UPDATE_FACILITIES) {
            throw new ApplicationException(String.format(
                    "Only %d %s can be set to inactive at a time",
                    MAX_BULK_UPDATE_FACILITIES,
                    (MAX_BULK_UPDATE_FACILITIES == 1 ? " facility" : " facilities")
            ));
        }

        BulkUpdateResult result = new BulkUpdateResult();

        List<String> qualifiedFacilityIds = validateInactiveStatusChange(facilityIds, result.failedItems);

        if (!ListUtil.isEmpty(qualifiedFacilityIds)) {
            BulkUpdateResult facilityServiceResult = microservice.bulkUpdateFacilitiesInactive(qualifiedFacilityIds);
            result.succeedItems.addAll(facilityServiceResult.succeedItems);
            result.failedItems.addAll(facilityServiceResult.failedItems);
        }

        return result;
    }

    private List<String> validateActiveStatusChange(List<String> facilityIds, List<FailedItem> failedItems) {
        List<String> qualifiedFacilityIds = new ArrayList<>();
        if (!ListUtil.isEmpty(facilityIds)) {
            List<Facility> facilities = microservice.getFacilitiesByIds(facilityIds);

            for (Facility facility : facilities) {

                if (facility.isFacilityActive) {
                    FailedItem failedItem = new FailedItem();
                    failedItem.id = facility.getId();
                    failedItem.errorMsg = "The Facility is already active.";
                    failedItems.add(failedItem);
                } else {
                    Site site = installationService.getSiteById(facility.siteRef.id);
                    if (site != null && site.isRecordActive) {
                        qualifiedFacilityIds.add(facility.getId());
                    } else {
                        FailedItem failedItem = new FailedItem();
                        failedItem.id = facility.getId();
                        failedItem.errorMsg = "The associated site doesn't exist or is not in active status";
                        failedItems.add(failedItem);
                    }
                }
            }
        }
        return qualifiedFacilityIds;
    }

    private List<String> validateInactiveStatusChange(List<String> facilityIds, List<FailedItem> failedItems) {
        List<String> qualifiedFacilityIds = new ArrayList<>();

        for (String facilityId : facilityIds) {
            Facility facility = getFacilityById(facilityId);
            if (!facility.isFacilityActive) {
                FailedItem failedItem = new FailedItem();
                failedItem.id = facility.getId();
                failedItem.errorMsg = "The Facility is already inactive.";
                failedItems.add(failedItem);
            } else if (checkFacilityHasActiveChildren(facilityId)) {
                FailedItem failedItem = new FailedItem();
                List<FacilityChildrenStatus> facilityChildrenStatuses = getFacilityChildrenStatusCounts(facilityId, true);
                failedItem.id = facilityId;

                StringBuilder errorMsg = (new StringBuilder()).append("The facility cannot be set to inactive because it is referenced by: ");

                long statusRowsToReport = facilityChildrenStatuses.stream().filter(status -> status.count > 0).count();
                long i = 1;

                for (FacilityChildrenStatus status : facilityChildrenStatuses) {
                    if (status.count > 0) {
                        errorMsg.append((i > 1 && i < statusRowsToReport) ? ", " : "");
                        errorMsg.append((i > 1 && i == statusRowsToReport) ? " and " : "");
                        errorMsg.append(String.format(
                                "%d %2$s %3$s%4$s",
                                status.count,
                                status.statusValue,
                                status.childType,
                                (status.count != 1 ? "s" : "")
                        ));
                        i++;
                    }
                }

                failedItem.errorMsg = errorMsg.toString();
                failedItems.add(failedItem);
            } else {
                qualifiedFacilityIds.add(facilityId);
            }
        }

        return qualifiedFacilityIds;
    }

    public List<FacilitySummary> getActiveFacilitiesByRpsuid(String rpsuid) {
        return microservice.getFacilitiesBySiteUid(rpsuid);
    }

    public List<BusinessContactRef> getBusinessContactRefs(String isActive) {
        List<BusinessContact> businessContacts = businessContactService.getBusinessContacts(isActive);
        List<BusinessContactRef> businessContactRefs = new ArrayList<>();

        for (BusinessContact businessContact : businessContacts) {
            businessContactRefs.add(businessContact.getRef());
        }
        return businessContactRefs;
    }

    public FacilityBusinessContactDetail getFacilityContactByBusinessContactId(String businessContactId) {
        BusinessContact businessContact = businessContactService.getBusinessContactById(businessContactId);
        FacilityBusinessContactDetail facilityBusinessContactDetail = new FacilityBusinessContactDetail();

        if (businessContact != null) {
            facilityBusinessContactDetail.businessContactRef = businessContact.getRef();
            facilityBusinessContactDetail.address = businessContact.address;
            facilityBusinessContactDetail.contacts = businessContact.contacts;
        }

        return facilityBusinessContactDetail;
    }

    public List<FacilityBusinessContactDetail> getFacilityContactsByIds(List<FacilityBusinessContact> contacts) {
        return businessContactService.getBusinessContactsByIds(contacts);
    }

    public FacilityCOBieExportData getCOBieExportDataByFacilityId(String facilityId) {
        return microservice.getCOBieExportDataByFacilityId(facilityId);
    }

    public List<Facility> getFacilitiesBySiteAndOrg(String siteId, String managedByNodeRefId, String selectedStatus) {
    	if ( !StringUtil.isEmptyOrNull(managedByNodeRefId)) {
    		Organization org = organizationService.getOrganization(managedByNodeRefId);
    		if ( org != null && !hasRPFuncEnabled(org.getRef())) {
    			 return new ArrayList<>(0);
    		}
    	}
        return microservice.getFacilitiesBySiteAndOrg(siteId, managedByNodeRefId, selectedStatus);
    }

    public boolean isContactInFacility(String contactId) {
        return microservice.isContactInFacility(contactId);
    }
    
    public boolean isManagedByNodeRPFuncEnabled(String nodeId) {
        if (StringUtil.isEmptyOrNull(nodeId)) {
            return false;
        }
    	return organizationService.isNodeRPFuncEnabled(nodeId);
    }

    public Facility updateFacilityAttributes(String id, List<FacilityAttributeRef> facilityAttribute) {
        return microservice.updateFacilityAttributes(id, facilityAttribute);
    }

    public Organization getMarketByAncestry(String ancestry) {
        Organization marketOrganization = null;

        if (!StringUtil.isEmptyOrNull(ancestry)) {
            List<String> ancestryIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
            if (!ancestryIds.isEmpty()) {
                Collections.reverse(ancestryIds);
                List<Organization> ancestorOrganizations = organizationService.getOrganizationsByAncestry(ancestry);
                ancestorOrganizations.sort(Comparator.comparing(organization -> ancestryIds.indexOf(organization.getId())));

                marketOrganization = ancestorOrganizations
                        .stream().filter(organization -> organization.nodeTypeRef != null && "Market".equalsIgnoreCase(organization.nodeTypeRef.name))
                        .findFirst().orElse(null);
            }
        }

        return marketOrganization;
    }
}

