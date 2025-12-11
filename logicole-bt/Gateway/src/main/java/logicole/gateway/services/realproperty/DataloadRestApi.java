package logicole.gateway.services.realproperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.staging.EFacilityMigrationContent;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"RealPropertyDataload"})
@ApplicationScoped
@Path("/realProperty")
public class DataloadRestApi extends ExternalRestApi<DataloadService> {

    ///////////////////////////////////////
    /// Installation...
    ///////////////////////////////////////
    @GET
    @Path("/createInstallationFromStagingByCode")
    public Installation createInstallationFromStagingByCode(@QueryParam("code") String code) throws ApplicationException {
        return service.createInstallationFromStagingByCode(code);
    }

    @POST
    @Path("/createInstallationFromStagingByCodes")
    public List<Installation> createInstallationFromStagingByCodes(List<String> codes) throws ApplicationException {
        return service.createInstallationFromStagingByCodes(codes);
    }

    ///////////////////////////////////////
    /// Site...
    ///////////////////////////////////////
    @GET
    @Path("/createSiteFromStagingByCode")
    public Site createSiteFromStagingByCode(@QueryParam("siteUid") String siteUid) throws ApplicationException {
        return service.createSiteFromStagingByCode(siteUid);
    }

    @POST
    @Path("/createSiteFromStagingByCodes")
    public List<Site> createSiteFromStagingByCodes(List<String> siteUids) throws ApplicationException {
        return service.createSiteFromStagingByCodes(siteUids);
    }

    // TODO: Need to find why this one is here??????
    @GET
    @Path("/updateSiteLocation")
    public Integer updateSiteLocation() throws ApplicationException {
        return service.updateSiteLocation();
    }

    ///////////////////////////////////////
    /// Facility...
    ///////////////////////////////////////
    @GET
    @Path("/createFacilityFromStagingById")
    public Facility createFacilityFromStagingById(@QueryParam("id") String id) throws ApplicationException {
        return service.buildFacilityFromStaging(id);
    }

    /////////////////////////////////////
    // load DMLSS Data into Logicole...
    /////////////////////////////////////
    @GET
    @Path("/loadDmlssRealPropertyData")
    @ApiOperation(value="load all the facility related table records from DMLSS and load to LogiCole ")
    public void loadDmlssRealPropertyData(@QueryParam("dodaac") String dodaac, @QueryParam("facilityContent") EFacilityMigrationContent facilityMigrationContent) throws ApplicationException {
        service.loadDmlssRealPropertyData(dodaac, facilityMigrationContent);
    }

    @GET
    @Path("/loadDmlssInstallation")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS Installation data")
    public List<Installation> loadDmlssInstallation(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.loadDmlssInstallation(dodaac);
    }

    @GET
    @Path("/loadDmlssInstallationSite")
    @ApiOperation(value="Get a SQL Session (for DODAAC) and return DMLSS Installation site data")
    public List<Site> loadDmlssInstallationSite(@QueryParam("dodaac") String dodaac) throws ApplicationException {
        return service.loadDmlssInstallationSite(dodaac);
    }

    @GET
    @Path("/loadFacilitiesFromDmlss")
    @ApiOperation(value="load all the facility related table records from DMLSS and load to LogiCole ")
    public void loadFacilitiesFromDmlss(@QueryParam("dodaac") String dodaac, @QueryParam("facilityMigrationContent") EFacilityMigrationContent facilityMigrationContent) throws ApplicationException {
        service.loadFacilitiesFromDmlss(dodaac, facilityMigrationContent);
    }

    @GET
    @Path("/loadDmlssFacilityFromDmlss")
    @ApiOperation(value="load all the facility related table records from DMLSS and load to LogiCole ")
    public void loadDmlssFacilityFromDmlss(@QueryParam("dodaac") String dodaac
            , @QueryParam("facilitySerial") String facilitySerial
            , @QueryParam("facilityMigrationContent") EFacilityMigrationContent facilityMigrationContent) {
        service.loadDmlssFacilityFromDmlss(dodaac, facilitySerial, facilityMigrationContent);
    }

    @GET
    @Path("/getDmlssFacilities")
    @ApiOperation(value="retrieve all the facility related table records from DMLSS")
    public List<StagingFacility> getDmlssFacilities(@QueryParam("dodaac") String dodaac) {
        return service.getDmlssFacilities(dodaac);
    }
}
