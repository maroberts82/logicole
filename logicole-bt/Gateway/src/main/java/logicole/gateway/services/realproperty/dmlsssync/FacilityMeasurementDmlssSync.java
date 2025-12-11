package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityMeasurementWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPrimaryMeasurementWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilitySecondaryMeasurementWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class FacilityMeasurementDmlssSync extends BaseDmlssSync {
    private static final String PRIMARY_MEAS_AREA_CONTAINS = "PRIMARY";
    private static final String SECONDARY_MEAS_AREA_CONTAINS = "SECONDARY";

    @Inject
    private CommunicationsSubmitRequestService communicationsSubmitRequestService;

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityMeasurement facilityMeasurement, ERealPropertyAction action) {
        ERealPropertyType realPropertyType = getType(facilityMeasurement.measurementTypeRef.name);

        FacilityMeasurementWrapper facilityMeasurementWrapper = null;
        if (realPropertyType != null) {
            switch (realPropertyType) {
                case FACILITY_MEASUREMENT_PRIMARY:
                    facilityMeasurementWrapper = new FacilityPrimaryMeasurementWrapper(facilityMeasurement, action);
                    break;
                case FACILITY_MEASUREMENT_SECONDARY:
                    facilityMeasurementWrapper = new FacilitySecondaryMeasurementWrapper(facilityMeasurement, action);
                    break;
                default:
                    break;
            }
        }

        RealPropertyDataSyncResponse response;
        if (Objects.nonNull(facilityMeasurementWrapper)
                && (StringUtil.safeToUppercase(facilityMeasurement.measurementTypeRef.name).contains(PRIMARY_MEAS_AREA_CONTAINS)
                || (StringUtil.safeToUppercase(facilityMeasurement.measurementTypeRef.name).contains(SECONDARY_MEAS_AREA_CONTAINS)))) {

            InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityMeasurementDataSyncRequest(facilityMeasurementWrapper);

            response = createResponse(facilityMeasurementWrapper, returnResponse);
        } else {
            String msg = String.format("Invalid measurment type: '%s'. Valid types are Primary and Secondary.",
                    facilityMeasurement.measurementTypeRef.name);
            response = createInvalidResponse(facilityMeasurement.getId(), msg,
                    facilityMeasurement.facilityRef.siteDodaac,
                    realPropertyType,
                    action);
        }
        return response;
    }

    public ERealPropertyType getType(String measurementTypeName) {
        if (StringUtil.safeToUppercase(measurementTypeName).contains(PRIMARY_MEAS_AREA_CONTAINS)) {
            return ERealPropertyType.FACILITY_MEASUREMENT_PRIMARY;
        } else if (StringUtil.safeToUppercase(measurementTypeName).contains(SECONDARY_MEAS_AREA_CONTAINS)) {
            return ERealPropertyType.FACILITY_MEASUREMENT_SECONDARY;
        } else {
            return null;
        }
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityMeasurement> measurementList) {
        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        List<StagingFacility> dmlssFacilities = new ArrayList<>();
        try{
        dmlssFacilities =
                dmlssCommunicationsService.getDmlssFacilityRecord(
                        facility.siteDodaac,
                        facility.dmlssFacilitySerial);
        } catch(ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.debug(String.format("An error occurred getting the facility record for %s - %s", facility.siteDodaac, e.getMessage()));
        }

        for (FacilityMeasurement measurement: measurementList) {
            responses.add(syncOne(measurement, ERealPropertyAction.UPDATE));
        }
        return responses;
    }

}
