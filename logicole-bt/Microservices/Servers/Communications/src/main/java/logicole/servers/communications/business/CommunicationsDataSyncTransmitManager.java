package logicole.servers.communications.business;

import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.transmitproperty.BaseDmlssRestResponse;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CommunicationsDataSyncTransmitManager extends BaseHttpTransmitManager {

    public String syncRealPropertyData(final RealPropertyWrapper realPropertyWrapper, final DmlssHost dmlssHost) {
        String type = realPropertyWrapper.type.dmlssValue;
        String id = realPropertyWrapper.requestId;
        String requestType = StringUtil.safeToUppercase(type) + "_" + StringUtil.safeToUppercase(realPropertyWrapper.action.dmlssValue);
        BaseDmlssRestResponse baseDmlssRestResponse = null;
        String url = null;
        String data = null;

        baseDmlssRestResponse = validateDmlssHost(
            dmlssHost,
            realPropertyWrapper.dodaac,
            realPropertyWrapper.imageDataId,
            realPropertyWrapper.translationProcessCodeId);

        data = realPropertyWrapper.payload;

        if (StringUtil.isBlankOrNull(data)) {
            logger.error("Error getting real property data from real property wrapper. "
                + "The real property data is missing");
            baseDmlssRestResponse = generateFailedBaseResponse(realPropertyWrapper.dodaac,
                "Error getting real property data from real property wrapper. "
                    + "The real property data is missing.",
                realPropertyWrapper.imageDataId,
                realPropertyWrapper.translationProcessCodeId);
        }

        if (baseDmlssRestResponse == null && data != null) {
            try {
                url = TransmitConstants.DMLSS_REST_API_URL_PATTERN
                    .replace("<ip>", dmlssHost.ip)
                    .replace("<type>", requestType);
                logger.info("Sending "
                    + type.toLowerCase()
                    + " data to DMLSS ("
                    + realPropertyWrapper.dodaac + "): "
                    + data);

                baseDmlssRestResponse = callDmlssRestApi(dmlssHost,
                    url,
                    data,
                    id,
                    type,
                    realPropertyWrapper.imageDataId,
                    realPropertyWrapper.translationProcessCodeId);

                if (baseDmlssRestResponse == null) {
                    baseDmlssRestResponse = generateFailedBaseResponse(realPropertyWrapper.dodaac,
                        "Unable to send real property data to DMLSS (" + realPropertyWrapper.dodaac + ")",
                        realPropertyWrapper.imageDataId,
                        realPropertyWrapper.translationProcessCodeId);
                }
            } catch (Exception aex) {
                // Fortify Note: Leaving this as a broad Exception catch to ensure the the generateFailedBaseResponse is
                //               processed.
                logger.error("Error calling DMLSS REST API for DODAAC = "
                    + realPropertyWrapper.dodaac + ".  " + aex.getMessage());
                baseDmlssRestResponse = generateFailedBaseResponse(realPropertyWrapper.dodaac,
                    "Error calling DMLSS REST API for DODAAC = "
                        + realPropertyWrapper.dodaac + ".  " + aex.getMessage(),
                    realPropertyWrapper.imageDataId,
                    realPropertyWrapper.translationProcessCodeId);
            }

            queueBaseDmlssResponseResponse(id,
                realPropertyWrapper.type.toString(),
                realPropertyWrapper.type.name(),
                realPropertyWrapper.action.name(),
                realPropertyWrapper.dodaac,
                baseDmlssRestResponse);

        } else {
            queueBaseDmlssResponseResponse(id,
                realPropertyWrapper.type.toString(),
                realPropertyWrapper.type.name(),
                realPropertyWrapper.action.name(),
                realPropertyWrapper.dodaac,
                baseDmlssRestResponse);
        }

        String syncResult;
        if (baseDmlssRestResponse != null) {
            syncResult = (baseDmlssRestResponse.message != null)
                ? baseDmlssRestResponse.message
                : "Real proerty data (id = " + realPropertyWrapper.requestId + ") sent to " + realPropertyWrapper.dodaac;
        } else {
            syncResult = "Error sending real property data (id = "
                + realPropertyWrapper.requestId + ") to "
                + realPropertyWrapper.dodaac;
        }

        logger.info("Real property data sync result = " + syncResult);

        return syncResult;
    }
}