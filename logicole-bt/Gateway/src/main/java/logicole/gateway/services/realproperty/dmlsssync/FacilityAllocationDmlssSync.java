package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.FacilityAllocationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAllocation;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FacilityAllocationDmlssSync extends BaseDmlssSync {

    @Inject
    private CommunicationsSubmitRequestService communicationsSubmitRequestService;

    @Inject
    protected ILogger logger;

    public RealPropertyDataSyncResponse syncOne(FacilityAllocation facilityAllocation, ERealPropertyAction action) {
        if (action == ERealPropertyAction.NONE){
            return null;
        }

        FacilityAllocationWrapper facilityAllocationWrapper = new FacilityAllocationWrapper(facilityAllocation, action);

        InitialCommunicationsResponse returnResponse = communicationsSubmitRequestService.submitFacilityAllocationDataSyncRequest(facilityAllocationWrapper);
        return createResponse(facilityAllocationWrapper, returnResponse);
//        return createResponse(facilityAllocationWrapper.requestId, returnResponse.uniqueResponseId, RealPropertyType.FACILITY_ALLOCATION, action);
    }

    public List<RealPropertyDataSyncResponse> syncAll(Facility facility, List<FacilityAllocation> allocations) {
        List<RealPropertyDataSyncResponse> responses = new ArrayList<>();

        List<StagingFacilityAllocation> dmlssAllocations = new ArrayList<>();

        try {
            dmlssAllocations = dmlssCommunicationsService.getDmlssFacilityAllocationByFacilityId(facility.siteDodaac, facility.dmlssFacilitySerial);
        } catch (ApplicationException e) {
            // purposefully allowing things to proceed so proper failure handling will occur
            logger.error("Error occurred : "+ e.getMessage());
        }

        processDeleted(facility, allocations, dmlssAllocations, responses);
        processCreateUpdate(facility, allocations, dmlssAllocations, responses);

        return responses;
    }

    private void processDeleted(Facility facility,
                                List<FacilityAllocation> logicoleAllocations,
                                List<StagingFacilityAllocation> dmlssAllocations,
                                List<RealPropertyDataSyncResponse> responses) {

        for (StagingFacilityAllocation dmlssAllocation : dmlssAllocations) {
            boolean found = logicoleAllocations.stream().anyMatch(allocation -> (
                    stringUtil.compareIntegerString(allocation.dmlssAllocSerial, dmlssAllocation.dmlssAllocSerial, true)
            ));
            if (!found) {
                CategoryCode categoryCode = getCategoryCode(dmlssAllocation.categoryCode, dmlssAllocation.categoryCodeServiceAgency);

                FacilityAllocation allocation = new FacilityAllocation();
                allocation.setId(facility.getId());
                allocation.facilityRef.id = facility.getId();
                allocation.operationalFundRef.code = dmlssAllocation.operationalFundRefCode;
                allocation.dmlssAllocSerial = Integer.parseInt(dmlssAllocation.dmlssAllocSerial);
                allocation.facilityRef.siteDodaac = facility.siteDodaac;
                allocation.facilityRef.facilityNumber = facility.facilityNumber;
                allocation.categoryCodeId = categoryCode.getId();
                allocation.operationalFundRef.code = dmlssAllocation.operationalFundRefCode;
                responses.add(syncOne(allocation, ERealPropertyAction.DELETE));
            }
        }
    }

    private void processCreateUpdate(Facility facility,
                                     List<FacilityAllocation> logicoleAllocations,
                                     List<StagingFacilityAllocation> dmlssAllocations,
                                     List<RealPropertyDataSyncResponse> responses) {

        for (FacilityAllocation allocation  : logicoleAllocations) {
            boolean found = dmlssAllocations.stream().anyMatch(dmlssAllocation -> (
                stringUtil.compareIntegerString(allocation.dmlssAllocSerial, dmlssAllocation.dmlssAllocSerial, false)
            ));
            RealPropertyDataSyncResponse response;
            if (found) {
                response = syncOne(allocation, ERealPropertyAction.UPDATE);
            } else {
                response = syncOne(allocation, ERealPropertyAction.CREATE);
            }
            responses.add(response);
        }

    }
}
