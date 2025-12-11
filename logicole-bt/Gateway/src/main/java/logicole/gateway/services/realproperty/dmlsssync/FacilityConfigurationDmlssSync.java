package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityConfigurationWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.staging.StagingFacilityConfiguration;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FacilityConfigurationDmlssSync extends BaseDmlssSync {

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityConfiguration facilityConfiguration, ERealPropertyAction action) {
        if (action == ERealPropertyAction.NONE) {
            return null;
        }

        FacilityConfigurationWrapper facilityConfigurationWrapper = new FacilityConfigurationWrapper(facilityConfiguration, action);

        InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityConfigurationDataSyncRequest(facilityConfigurationWrapper);

        return createResponse(facilityConfigurationWrapper, returnResponse);
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityConfiguration> logicoleConfigurations) {
        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        Integer facilitySerial = facility.dmlssFacilitySerial;
        List<StagingFacilityConfiguration> dmlssConfigs = new ArrayList<>();

        try {
            dmlssConfigs = dmlssCommunicationsService.getDmlssFacilityConfigurationByFacilityId(facility.siteDodaac, facilitySerial);
        } catch (ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.error("Error Occurred: "+e.getMessage());
        }

        processDeleted(facility, logicoleConfigurations, dmlssConfigs, responses);
        processCreateUpdate(logicoleConfigurations, dmlssConfigs, responses);

        return responses;
    }

    private void processDeleted(Facility facility,
                                List<FacilityConfiguration> logicoleConfigurations,
                                List<StagingFacilityConfiguration> dmlssConfigs,
                                List<RealPropertyDataSyncResponse> responses) {

        for (StagingFacilityConfiguration stagingFacilityConfiguration : dmlssConfigs) {
            boolean found = logicoleConfigurations.stream().anyMatch(logicoleConfig -> (
                    stringUtil.compareIntegerString(logicoleConfig.dmlssConfigSerial, stagingFacilityConfiguration.dmlssConfigSerial, true)
            ));
            if (!found) {

                CategoryCode categoryCode = getCategoryCode(stagingFacilityConfiguration.designCategoryCode, stagingFacilityConfiguration.designCatCodeServiceAgency);

                FacilityConfiguration configToUpdate = new FacilityConfiguration();
                configToUpdate.setId(facility.getId());
                configToUpdate.facilityRef.id = facility.getId();

                configToUpdate.designCategoryCodeId = categoryCode.getId();
                configToUpdate.facilityRef.siteDodaac = facility.siteDodaac;
                configToUpdate.facilityRef.facilityNumber = facility.facilityNumber;
                configToUpdate.designSizeUom = stagingFacilityConfiguration.designSizeUom;
                configToUpdate.dmlssConfigSerial = Integer.parseInt(stagingFacilityConfiguration.dmlssConfigSerial);
                configToUpdate.designSizeQty = Double.parseDouble(stagingFacilityConfiguration.designSizeQty);
                responses.add(syncOne(configToUpdate, ERealPropertyAction.DELETE));
            }
        }
    }

    private void processCreateUpdate(List<FacilityConfiguration> logicoleConfigurations,
                                     List<StagingFacilityConfiguration> dmlssConfigs,
                                     List<RealPropertyDataSyncResponse> responses) {

        for (FacilityConfiguration logicoleConfig : logicoleConfigurations) {
            boolean found = dmlssConfigs.stream().anyMatch(stagingFacilityConfiguration -> (
                    stringUtil.compareIntegerString(logicoleConfig.dmlssConfigSerial, stagingFacilityConfiguration.dmlssConfigSerial, false)
            ));
            RealPropertyDataSyncResponse response;
            if (found) {
                response = syncOne(logicoleConfig, ERealPropertyAction.UPDATE);
            } else {
                response = syncOne(logicoleConfig, ERealPropertyAction.CREATE);
            }
            responses.add(response);
        }

    }
}
