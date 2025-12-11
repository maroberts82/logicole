package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FacilityDmlssSync extends BaseDmlssSync {

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(Facility facility) {

        ERealPropertyAction action;
        if (facility.dmlssFacilitySerial == null || facility.dmlssFacilitySerial == 0) {
            action = ERealPropertyAction.CREATE;
        } else {
            action = ERealPropertyAction.UPDATE;
            try {
                List<StagingFacility> facilities =
                        dmlssCommunicationsService.getDmlssFacilityRecord(facility.siteDodaac, facility.dmlssFacilitySerial);

                if (facilities.size() == 0) {
                    action = ERealPropertyAction.CREATE;
                } else {
                    action = ERealPropertyAction.UPDATE;
                }
            } catch (ApplicationException e) {
                // purposefully swallowing this exception so that we get a proper response object (that separately records exceptions)
                logger.debug(String.format("An error occurred getting the facility record for %s - %s", facility.siteDodaac, e.getMessage()));
            }

        }
        return syncOne(facility, action);
    }

    public RealPropertyDataSyncResponse syncOne(Facility facility, ERealPropertyAction action) {
        FacilityWrapper facilityWrapper = new FacilityWrapper(facility, action);

        InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityDataSyncRequest(facilityWrapper);

        return createResponse(facilityWrapper, returnResponse);
    }
}
