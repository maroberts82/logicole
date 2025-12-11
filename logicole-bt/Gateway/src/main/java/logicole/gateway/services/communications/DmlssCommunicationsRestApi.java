package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.dmlss.DmlssOrg;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"DmlssCommunications"})
@ApplicationScoped
@Path("/dmlssCommunications")
public class DmlssCommunicationsRestApi extends ExternalRestApi<DmlssCommunicationsService> {

    @POST
    @Path("/getCustomerOrgData")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS customer org data")
    public List<EhrSiteCustomer> getCustomerOrgData(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.getCustomerOrgData(dodaac);
    }

    @POST
    @Path("/getOrgData")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS org data")
    public List<DmlssOrg> getOrgData(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.getOrgData(dodaac);
    }

    ///////////////////////////////////////////////
    // GET DMLSS Real PropertyData into Staging....
    ///////////////////////////////////////////////
    @POST
    @Path("/getDmlssInstallation")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS Installation data")
    public List<StagingInstallation> getDmlssInstallation(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.getDmlssInstallation(dodaac);
    }

    @POST
    @Path("/getDmlssInstallationSite")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS Installation Site data")
    public List<StagingSite> getDmlssInstallationSite(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.getDmlssInstallationSite(dodaac);
    }
}