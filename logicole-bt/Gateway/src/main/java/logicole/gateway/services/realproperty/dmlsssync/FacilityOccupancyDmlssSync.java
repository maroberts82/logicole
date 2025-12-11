package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityOccupancyWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.staging.StagingFacilityOccupancy;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FacilityOccupancyDmlssSync extends BaseDmlssSync {

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityOccupancy facilityOccupancy, ERealPropertyAction action) {
        if (action == ERealPropertyAction.NONE){
            return null;
        }

        FacilityOccupancyWrapper facilityOccupancyWrapper = new FacilityOccupancyWrapper(facilityOccupancy, action);
        InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityOccupancyDataSyncRequest(facilityOccupancyWrapper);

        return createResponse(facilityOccupancyWrapper, returnResponse);
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityOccupancy> occupancyList) {
        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        List<StagingFacilityOccupancy> dmlssOccupancies = new ArrayList<>();
        try {
            dmlssOccupancies =
                    dmlssCommunicationsService.getFacilityOccupancyByFacilityId(
                            facility.siteDodaac,
                            facility.dmlssFacilitySerial);
        } catch (ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.debug(String.format("An error occurred getting the facility occupancy for %s - %s",
                    facility.siteDodaac, e.getMessage()));
        }

        processDeleted(facility, occupancyList, dmlssOccupancies, responses);
        processCreateUpdate(facility, occupancyList, dmlssOccupancies, responses);

        return responses;
    }

    private void processDeleted(Facility facility,
                                List<FacilityOccupancy> logicoleOccupancies,
                                List<StagingFacilityOccupancy> dmlssOccupancies,
                                List<RealPropertyDataSyncResponse> responses) {

        for (StagingFacilityOccupancy dmlssOccupancy : dmlssOccupancies) {
            boolean found = logicoleOccupancies.stream().anyMatch(occupancy -> (
                    stringUtil.compareIntegerString(occupancy.dmlssOccupancySerial,dmlssOccupancy.dmlssOccupancySerial, false)
            ));
            if (!found) {
                FacilityOccupancy occupancy = new FacilityOccupancy();
                occupancy.setId(facility.getId());
                occupancy.facilityRef.id = facility.getId();
                occupancy.occupancyTypeRef.code = dmlssOccupancy.occupancyTypeRefType;
                occupancy.facilityRef.siteDodaac = facility.siteDodaac;
                occupancy.facilityRef.facilityNumber = facility.facilityNumber;
                occupancy.dmlssOccupancySerial = Integer.parseInt(dmlssOccupancy.dmlssOccupancySerial);
                responses.add(syncOne(occupancy, ERealPropertyAction.DELETE));
            }
        }
    }

    private void processCreateUpdate(Facility facility,
                                     List<FacilityOccupancy> logicoleOccupancies,
                                     List<StagingFacilityOccupancy> dmlssOccupancies,
                                     List<RealPropertyDataSyncResponse> responses ) {

        for (FacilityOccupancy occupancy  : logicoleOccupancies) {
            boolean found = dmlssOccupancies.stream().anyMatch(dmlssOccupancy -> (
                    stringUtil.compareIntegerString(occupancy.dmlssOccupancySerial,dmlssOccupancy.dmlssOccupancySerial, true)
            ));
            RealPropertyDataSyncResponse response;
            if (found) {
                response = syncOne(occupancy, ERealPropertyAction.UPDATE);
            } else {
                response = syncOne(occupancy, ERealPropertyAction.CREATE);
            }
            responses.add(response);
        }

    }
}
