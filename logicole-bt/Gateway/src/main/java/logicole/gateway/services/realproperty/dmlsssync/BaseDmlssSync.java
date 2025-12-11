package logicole.gateway.services.realproperty.dmlsssync;

import logicole.common.datamodels.communications.realpropertywrapper.BaseFacilityWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.realproperty.RealPropertyLookupService;

import javax.inject.Inject;

public abstract class BaseDmlssSync {

    @Inject
    protected CommunicationsSubmitRequestService communicationsSubmitRequestService;
    @Inject
    protected DmlssCommunicationsService dmlssCommunicationsService;
    @Inject
    private RealPropertyLookupService realPropertyLookupService;
    @Inject
    protected StringUtil stringUtil;

    public RealPropertyDataSyncResponse createResponse(BaseFacilityWrapper baseFacilityWrapper, InitialCommunicationsResponse initialCommunicationsResponse) {
        RealPropertyDataSyncResponse realPropertyDataSyncResponse = new RealPropertyDataSyncResponse();
        realPropertyDataSyncResponse.realPropertyObjectId = baseFacilityWrapper.requestId;
        realPropertyDataSyncResponse.requestId = initialCommunicationsResponse.uniqueResponseId;
        realPropertyDataSyncResponse.type = baseFacilityWrapper.type;
        realPropertyDataSyncResponse.action = baseFacilityWrapper.action;
        return realPropertyDataSyncResponse;
    }

    public RealPropertyDataSyncResponse createInvalidResponse(String realPropertyObjectId,
                                                              String message,
                                                              String siteDodaac,
                                                              ERealPropertyType type,
                                                              ERealPropertyAction action) {
        RealPropertyDataSyncResponse resp = new RealPropertyDataSyncResponse();
        resp.realPropertyObjectId = realPropertyObjectId;
        resp.message = message;
        resp.dodaac = siteDodaac;
        resp.type = type;
        resp.action = action;
        resp.responseStatus = "INVALID";

        return resp;
    }

    protected CategoryCode getCategoryCode(String code, String service) {
        return realPropertyLookupService.getCategoryCodeByCode(code, service);
    }

}
