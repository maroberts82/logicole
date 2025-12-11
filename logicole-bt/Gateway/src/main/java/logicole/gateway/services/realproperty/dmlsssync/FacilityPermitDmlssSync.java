package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPermitWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.staging.StagingFacilityPermit;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.EDateFormat;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FacilityPermitDmlssSync extends BaseDmlssSync {

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityPermit facilityPermit, ERealPropertyAction action) {
        if (action == ERealPropertyAction.NONE){
            return null;
        }

        FacilityPermitWrapper facilityPermitWrapper = new FacilityPermitWrapper(facilityPermit, action);

        InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityPermitDataSyncRequest(facilityPermitWrapper);
        return createResponse(facilityPermitWrapper, returnResponse);
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityPermit> permitList) {
        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        List<StagingFacilityPermit> dmlssPermits = new ArrayList<>();

        try {
            dmlssPermits = dmlssCommunicationsService.getDmlssFacilityPermit(
                    facility.siteDodaac,
                    facility.dmlssFacilitySerial);
        } catch (ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.debug(String.format("An error occurred getting the facility permit for %s - %s", facility.siteDodaac, e.getMessage()));

        }

        processDeleted(facility, permitList, dmlssPermits, responses);
        processCreateUpdate(facility, permitList, dmlssPermits, responses);

        return responses;
    }

    private void processDeleted(Facility facility,
                                List<FacilityPermit> logicolePermits,
                                List<StagingFacilityPermit> dmlssPermits,
                                List<RealPropertyDataSyncResponse> responses) {

        for (StagingFacilityPermit dmlssPermit : dmlssPermits) {
            boolean found = logicolePermits.stream().anyMatch(permit -> (
                    permit.permitNumber.equals(dmlssPermit.permitNumber)
            ));
            if (!found) {
                FacilityPermit permitToUpdate = new FacilityPermit();
                permitToUpdate.setId(facility.getId());
                permitToUpdate.facilityRef.id = facility.getId();
                permitToUpdate.issueDate = EDateFormat.DMLSS.parse(dmlssPermit.issueDate, null);
                permitToUpdate.facilityRef.siteDodaac = facility.siteDodaac;
                permitToUpdate.facilityRef.facilityNumber = facility.facilityNumber;
                permitToUpdate.expirationDate = EDateFormat.DMLSS.parse(dmlssPermit.expirationDate, null);
                permitToUpdate.permitNumber = dmlssPermit.permitNumber;
                permitToUpdate.purpose = dmlssPermit.purpose;
                permitToUpdate.regulatoryRequirement = dmlssPermit.regulatoryRequirement;
                responses.add(syncOne(permitToUpdate, ERealPropertyAction.DELETE));
            }
        }
    }

    private void processCreateUpdate(Facility facility,
                                     List<FacilityPermit> logicolePermits,
                                     List<StagingFacilityPermit> dmlssPermits,
                                     List<RealPropertyDataSyncResponse> responses ) {

        for (FacilityPermit permit : logicolePermits) {
            boolean found = dmlssPermits.stream().anyMatch(dmlssPermit -> (
                    permit.permitNumber.equals(dmlssPermit.permitNumber)
            ));
            RealPropertyDataSyncResponse response;
            if (found) {
                response = syncOne(permit, ERealPropertyAction.UPDATE);
            } else {
                response = syncOne(permit, ERealPropertyAction.CREATE);
            }
            responses.add(response);
        }

    }
}
