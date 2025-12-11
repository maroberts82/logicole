package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.io.IOException;

@Api(tags = {"CommunicationsTransmit"})
@ApplicationScoped
@Path("/communicationsTransmit")
public class CommunicationsTransmitRestApi extends ExternalRestApi<CommunicationsTransmitService> {

    @GET
    @Path("/getTransmitPropertyRecord")
    @ApiOperation(value = "Get the transmit property record.")
    public TransmitPropertyRecord getTransmitPropertyRecord() {
        return service.getTransmitPropertyRecord();
    }

    @GET
    @Path("/getDmlssHostByDodaac")
    @ApiOperation(value="Get the DMLSSHost for a specific DODAAC.")
    public DmlssHost getDmlssHostByDodaac(@QueryParam("dodaac") String dodaac) {
        return service.getDmlssHostByDodaac(dodaac);
    }

    @POST
    @Path("/getDmlssAuthToken")
    @ApiOperation(value="Get an Auth Token for the LogiCole server's PKI DN from the specified DMLSS server (by DODAAC)")
    public DmlssAuthToken getDmlssAuthToken(@QueryParam("dodaac") String dodaac)
        throws IOException {
        return service.getDmlssAuthToken(dodaac);
    }

    @POST
    @Path("/saveTransmitPropertyRecord")
    @ApiOperation(value="Save a Transmit Property Record")
    public TransmitPropertyRecord saveTransmitPropertyRecord(TransmitPropertyRecord transmitPropertyRecord) {
        return service.saveTransmitPropertyRecord(transmitPropertyRecord);
    }

    @POST
    @Path("/syncRealPropertyData")
    @ApiOperation(value="Sync LogiCole facility data to DMLSS")
    public InitialCommunicationsResponse syncRealPropertyData(RealPropertyWrapper realPropertyWrapper) {
        return service.syncRealPropertyData(realPropertyWrapper);
    }

    @POST
    @Path("/getDmlssAuthTokenIgnoreCache")
    @ApiOperation(value="Get an Auth Token from the specified DMLSS server (by DODAAC). Token cache is ignored.")
    public DmlssAuthToken getDmlssAuthTokenIgnoreCache(@QueryParam("dodaac") String dodaac) throws IOException {
        return service.getDmlssAuthTokenIgnoreCache(dodaac);
    }
}