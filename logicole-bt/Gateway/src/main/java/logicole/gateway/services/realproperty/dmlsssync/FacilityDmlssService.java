package logicole.gateway.services.realproperty.dmlsssync;

import logicole.apis.realproperty.IFacilityMicroserviceApi;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityClassification;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAllocation;
import logicole.common.datamodels.realproperty.staging.StagingFacilityConfiguration;
import logicole.common.datamodels.realproperty.staging.StagingFacilityOccupancy;
import logicole.common.datamodels.realproperty.staging.StagingFacilityPermit;
import logicole.common.datamodels.realproperty.staging.StagingFacilityReview;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FacilityDmlssService extends BaseGatewayService<IFacilityMicroserviceApi> {

    private static final String FACILITY_TYPE_REQ_MSG = "Facility Type is Required";

    @Inject
    OrganizationService organizationService;
    @Inject
    FacilityService facilityService;
    @Inject
    DmlssCommunicationsService dmlssCommunicationsService;
    @Inject
    private FacilityDmlssSync facilityDmlssSync;
    @Inject
    private FacilityAllocationDmlssSync facilityAllocationDmlssSync;
    @Inject
    private FacilityConfigurationDmlssSync facilityConfigurationDmlssSync;
    @Inject
    private FacilityMeasurementDmlssSync facilityMeasurementDmlssSync;
    @Inject
    private FacilityOccupancyDmlssSync facilityOccupancyDmlssSync;
    @Inject
    private FacilityPermitDmlssSync facilityPermitDmlssSync;
    @Inject
    private FacilityReviewDmlssSync facilityReviewDmlssSync;
    @Inject
    private StringUtil stringUtil;
    @Inject
    protected ILogger logger;

    public FacilityDmlssService() {
        super("RealProperty");
    }

    public RealPropertyDataSyncResponse syncFacility(Facility facility) {
        String siteDodaac = facility.siteDodaac;
        RealPropertyDataSyncResponse response = null;

        if ( needSyncDmlss(siteDodaac) ) {
        	// Check whether the document is connected to Legacy system and need to be updated..
        	if ((facility.facilityTypeRef == null) || StringUtil.isEmptyOrNull(facility.facilityTypeRef.name)) {
        		throw new ApplicationException(FACILITY_TYPE_REQ_MSG);
        	}

        	response = facilityDmlssSync.syncOne(facility);
        	microservice.createFacilitySyncResponse(facility.getId(), response);
        }
        return response;
    }

    private boolean needSyncDmlss(String siteDodaac) {
        if (!StringUtil.isEmptyOrNull(siteDodaac)) {
              DmlssHost dmlssHost = organizationService.getDmlssHostByDodaac(siteDodaac);
              if ( dmlssHost != null ) {
            	  return dmlssHost.isFacilitySyncEnabled;
              }
        }
              
        return false;
    }
    
    public void syncFacilityMeasurements(Facility facility) {
        if ( needSyncDmlss(facility.siteDodaac) ) {
	        List<FacilityMeasurement> measurements = microservice.getFacilityMeasurementByFacilityId(facility.getId());
	        facilityMeasurementDmlssSync.syncAll(facility, measurements);
        }
    }

    public RealPropertyDataSyncResponse syncFacilityFunction(FacilityFunction facilityFunction, ERealPropertyAction action) {
        String siteDodaac = facilityFunction.facilityRef.siteDodaac;
        RealPropertyDataSyncResponse response = null;

        return response;
    }

    public void syncFacilityClassification(FacilityClassification item) {
        String siteDodaac = item.facilityId;

        Facility facility = microservice.getFacilityById(item.facilityId);

        if (facility == null) {
            throw new ApplicationException("No facility found for this facility Classification");
        }

        // Check whether the document is connected to Legacy system and need to be updated..
        if ( needSyncDmlss(facility.siteDodaac) ) {
            syncFacility(facility);
        }
    }

    public Facility sendFacilityToDmlss(Facility facility) {
        String dodaac = facility.siteDodaac;
        // Check whether the document is connected to Legacy system and need to be updated..
        if (dodaac.isEmpty()) {
            throw new ApplicationException("Dodaac missing in facility sync request");
        }

        if ( needSyncDmlss(facility.siteDodaac) ) {
	        RealPropertyDataSyncResponse realPropertyDataSyncResponse = syncFacility(facility);
	
	        if (!ERealPropertyAction.CREATE.equals(realPropertyDataSyncResponse.action)) {
	            sendFacilityChildrenToDmlss(facility);
	        }
        }
        return facility;
    }

    public Facility sendFacilityChildrenToDmlss(Facility facility) {
        if ( needSyncDmlss(facility.siteDodaac) ) {
	        // Facility Allocation..
	        List<FacilityAllocation> allocationList = microservice.getFacilityAllocationByFacilityId(facility.getId());
	
	        syncFacilityAllocation(facility, allocationList);
	
	        // Facility Configuration..
	        List<FacilityConfiguration> configurationList = microservice.getFacilityConfigurationByFacilityId(facility.getId());
	        syncFacilityConfiguration(facility, configurationList);
	
	        // Facility Occupancy...
	        List<FacilityOccupancy> occupancyList = microservice.getFacilityOccupancyByFacilityId(facility.getId());
	        syncFacilityOccupancies(facility, occupancyList);
	
	        // Facility Permit...
	        List<FacilityPermit> permitList = microservice.getFacilityPermitByFacilityId(facility.getId());
	        syncFacilityPermits(facility, permitList);
	
	        syncFacilityReviewsToDmlss(facility);
        }
        return facility;
    }

    public void syncFacilityReviewsToDmlss(Facility facility){
        if ( needSyncDmlss(facility.siteDodaac) ) {
	        List<FacilityReview> reviewList = microservice.getFacilityReviewByFacilityId(facility.getId());
	        syncFacilityReviews(facility, reviewList);
        }
    }

    public void syncFacilityAllocation(FacilityAllocation facilityAllocation, ERealPropertyAction action) {
        String siteDodaac = facilityAllocation.facilityRef.siteDodaac;
        if ( !needSyncDmlss(siteDodaac) ) {
            return;
        }

        try {
            List<StagingFacilityAllocation> dmlssFacilityAllocationRecord = dmlssCommunicationsService.getDmlssFacilityAllocationRecord(siteDodaac, facilityAllocation.dmlssAllocSerial);
            boolean found = !dmlssFacilityAllocationRecord.isEmpty();

            action = adjustRealPropertyAction(action, found);

            if (action == ERealPropertyAction.NONE) {
                return;
            }
        } catch (ApplicationException e) {
            // allowing this to continue with original action if we cannot communicate to DMLSS to retrieve existing records
            logger.debug(String.format("An error occurred getting the facility allocation record - %s", e.getMessage()));
        }

        RealPropertyDataSyncResponse response = facilityAllocationDmlssSync.syncOne(facilityAllocation, action);

        if (response.action == ERealPropertyAction.DELETE) {
            microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
        } else {
            microservice.createFacilityAllocationSyncResponse(response.realPropertyObjectId, response);
        }
    }

    private void syncFacilityAllocation(Facility facility, List<FacilityAllocation> allocations) {
        if ( needSyncDmlss(facility.siteDodaac) ) {
	        List<RealPropertyDataSyncResponse> responses = facilityAllocationDmlssSync.syncAll(facility, allocations);
	
	        for (RealPropertyDataSyncResponse response : responses) {
	            if (response.action == ERealPropertyAction.DELETE) {
	                microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
	            } else {
	                microservice.createFacilityAllocationSyncResponse(response.realPropertyObjectId, response);
	            }
	        }
        }
    }

    public void syncFacilityConfiguration(FacilityConfiguration facilityConfiguration, ERealPropertyAction action) {
        String siteDodaac = facilityConfiguration.facilityRef.siteDodaac;

        if ( !needSyncDmlss(siteDodaac) ) {
            return;
        }

        String facilityId = facilityConfiguration.facilityRef.id;

        Facility facility = facilityService.getFacilityById(facilityId);

        try {
            List<StagingFacilityConfiguration> dmlssConfigs = dmlssCommunicationsService.getDmlssFacilityConfigurationByFacilityId(facility.siteDodaac, facility.dmlssFacilitySerial);

            boolean found = dmlssConfigs.stream().anyMatch(stagingFacilityConfiguration -> (
                    stringUtil.compareIntegerString(facilityConfiguration.dmlssConfigSerial, stagingFacilityConfiguration.dmlssConfigSerial, false)));

            action = adjustRealPropertyAction(action, found);
        } catch (ApplicationException e) {
            // allowing this to continue with original action if we cannot communicate to DMLSS to retrieve existing records
            logger.debug(String.format("An error occurred getting the facility configuration for %s - %s", facility.siteDodaac, e.getMessage()));
        }

        RealPropertyDataSyncResponse realPropertyDataSyncResponse = facilityConfigurationDmlssSync.syncOne(facilityConfiguration, action);

        if (realPropertyDataSyncResponse != null) {
            if (realPropertyDataSyncResponse.action == ERealPropertyAction.DELETE) {
                microservice.createFacilitySyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
            } else {
                microservice.createFacilityConfigurationSyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
            }
        }
    }


    private void syncFacilityConfiguration(Facility facility, List<FacilityConfiguration> configurations) {
        if ( needSyncDmlss(facility.siteDodaac) ) {
	        List<RealPropertyDataSyncResponse> responses = facilityConfigurationDmlssSync.syncAll(facility, configurations);
	
	        for (RealPropertyDataSyncResponse response : responses) {
	            if (response.action == ERealPropertyAction.DELETE) {
	                microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
	            } else {
	                microservice.createFacilityConfigurationSyncResponse(response.realPropertyObjectId, response);
	            }
	        }
        }
    }

    public void syncFacilityMeasurement(FacilityMeasurement measurement, ERealPropertyAction action) {
        if ( needSyncDmlss(measurement.facilityRef.siteDodaac) ) {
	        RealPropertyDataSyncResponse response = facilityMeasurementDmlssSync.syncOne(measurement, action);
	        microservice.createFacilityMeasurementSyncResponse(response.realPropertyObjectId, response);
        }
    }

    private ERealPropertyAction adjustRealPropertyAction(ERealPropertyAction originalAction, boolean foundInDmlss) {
        ERealPropertyAction newAction;

        if (foundInDmlss) {
            if (originalAction == ERealPropertyAction.DELETE) {
                newAction = ERealPropertyAction.DELETE;
            } else {
                newAction = ERealPropertyAction.UPDATE;
            }
        } else {
            if (originalAction == ERealPropertyAction.DELETE) {
                newAction = ERealPropertyAction.NONE;
            } else {
                newAction = ERealPropertyAction.CREATE;
            }
        }

        return newAction;
    }

    public void syncFacilityOccupancy(FacilityOccupancy facilityOccupancy, ERealPropertyAction action) {
        Facility facility = microservice.getFacilityById(facilityOccupancy.facilityRef.id);

        if (facility == null || !needSyncDmlss(facility.siteDodaac)) {
            return;
        }

        try {
            List<StagingFacilityOccupancy> dmlssOccupancies = dmlssCommunicationsService.getFacilityOccupancyByFacilityId(facility.siteDodaac, facility.dmlssFacilitySerial);

            boolean found = dmlssOccupancies.stream().anyMatch(dmlssOccupancy -> (
                    stringUtil.compareIntegerString(facilityOccupancy.dmlssOccupancySerial, dmlssOccupancy.dmlssOccupancySerial, true)
            ));

            action = adjustRealPropertyAction(action, found);

        } catch (ApplicationException e) {
            // allowing this to continue with original action if we cannot communicate to DMLSS to retrieve existing records
            logger.debug(String.format("An error occurred getting the facility occupancy for %s - %s", facility.siteDodaac, e.getMessage()));
        }

        if (action == ERealPropertyAction.NONE) {
            return;
        }

        RealPropertyDataSyncResponse realPropertyDataSyncResponse = facilityOccupancyDmlssSync.syncOne(facilityOccupancy, action);

        if (realPropertyDataSyncResponse.action == ERealPropertyAction.DELETE) {
            microservice.createFacilitySyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
        } else {
            microservice.createFacilityMeasurementSyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
        }
    }

    private void syncFacilityOccupancies(Facility facility, List<FacilityOccupancy> occupancyList) {
        if (facility == null || !needSyncDmlss(facility.siteDodaac)) {
        	return;
        }

        List<RealPropertyDataSyncResponse> responses = facilityOccupancyDmlssSync.syncAll(facility, occupancyList);

        for (RealPropertyDataSyncResponse response : responses) {
            if (response.action == ERealPropertyAction.DELETE) {
                microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
            } else {
                microservice.createFacilityMeasurementSyncResponse(response.realPropertyObjectId, response);
            }
        }
    }

    public void syncFacilityPermit(FacilityPermit facilityPermit, ERealPropertyAction action) {
        String siteDodaac = facilityPermit.facilityRef.siteDodaac;

        if (!needSyncDmlss(siteDodaac)) {
            return;
        }

        Facility facility = microservice.getFacilityById(facilityPermit.facilityRef.id);
        if (facility == null) {
            throw new ApplicationException("No facility found for this facility permit");
        }

        try {
            List<StagingFacilityPermit> dmlssPermits = dmlssCommunicationsService.getDmlssFacilityPermit(
                    facility.siteDodaac,
                    facility.dmlssFacilitySerial);

            boolean found = dmlssPermits.stream().anyMatch(dmlssPermit -> (facilityPermit.permitNumber.equals(dmlssPermit.permitNumber)));

            action = adjustRealPropertyAction(action, found);
        } catch (ApplicationException e) {
            // allowing this to continue with original action if we cannot communicate to DMLSS to retrieve existing records
            logger.debug(String.format("An error occurred getting the facility permit for %s - %s", facility.siteDodaac, e.getMessage()));
        }

        if (action == ERealPropertyAction.NONE) {
            return;
        }

        RealPropertyDataSyncResponse realPropertyDataSyncResponse = facilityPermitDmlssSync.syncOne(facilityPermit, action);

        if (realPropertyDataSyncResponse.action == ERealPropertyAction.DELETE) {
            microservice.createFacilitySyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
        } else {
            microservice.createFacilityPermitSyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
        }
    }

    private void syncFacilityPermits(Facility facility, List<FacilityPermit> permitList) {
    	if (!needSyncDmlss(facility.siteDodaac)) {
    		return;
    	}
    	   
        List<RealPropertyDataSyncResponse> responses = facilityPermitDmlssSync.syncAll(facility, permitList);

        for (RealPropertyDataSyncResponse response : responses) {
            if (response.action == ERealPropertyAction.DELETE) {
                microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
            } else {
                microservice.createFacilityPermitSyncResponse(response.realPropertyObjectId, response);
            }
        }
    }

    public void syncFacilityReview(FacilityReview item, ERealPropertyAction action) {
        String siteDodaac = item.facilityRef.siteDodaac;
        if (!needSyncDmlss(siteDodaac)) {
    		return;
    	}

        Facility facility = microservice.getFacilityById(item.facilityRef.id);

        if (facility == null) {
            throw new ApplicationException("No facility found for this facility review");
        }

        if (StringUtil.isEmptyOrNull(item.assetReviewTypeRef.id)) {
            item.assetReviewTypeRef.code = item.assetReviewDescription;
            item.assetReviewTypeRef.title = item.assetReviewDescription;
        }

        try {
            List<StagingFacilityReview> dmlssReviews =
                    dmlssCommunicationsService.getDmlssFacilityReviewRecordsByFacilityId(facility.siteDodaac, facility.dmlssFacilitySerial);
            boolean found = dmlssReviews.stream().anyMatch(dmlssReview -> (
                    facilityReviewDmlssSync.isMatch(item, dmlssReview)
            ));

            action = adjustRealPropertyAction(action, found);

        } catch (ApplicationException e) {
            // allowing this to continue with original action if we cannot communicate to DMLSS to retrieve existing records
            logger.debug(String.format("An error occurred getting the facility review records for %s - %s",
                    facility.siteDodaac, e.getMessage()));
        }

        if (action == ERealPropertyAction.NONE) {
            return;
        }

        RealPropertyDataSyncResponse realPropertyDataSyncResponse = facilityReviewDmlssSync.syncOne(item, action);

        if (realPropertyDataSyncResponse != null) {
            if (realPropertyDataSyncResponse.action == ERealPropertyAction.DELETE) {
                microservice.createFacilitySyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
            } else {
                microservice.createFacilityReviewSyncResponse(realPropertyDataSyncResponse.realPropertyObjectId, realPropertyDataSyncResponse);
            }
        }
    }

    private void syncFacilityReviews(Facility facility, List<FacilityReview> reviewList) {
    	if (!needSyncDmlss(facility.siteDodaac)) {
    		return;
    	}
    	
        List<RealPropertyDataSyncResponse> responses = facilityReviewDmlssSync.syncAll(facility, reviewList);

        for (RealPropertyDataSyncResponse response : responses) {
            if (response.action == ERealPropertyAction.DELETE) {
                microservice.createFacilitySyncResponse(response.realPropertyObjectId, response);
            } else {
                microservice.createFacilityReviewSyncResponse(response.realPropertyObjectId, response);
            }
        }
    }
}
