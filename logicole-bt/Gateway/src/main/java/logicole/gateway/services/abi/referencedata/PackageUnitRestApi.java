package logicole.gateway.services.abi.referencedata;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi")
public class PackageUnitRestApi extends ExternalRestApi<PackageUnitService> {

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @GET
    @Path("/getPackageUnitByDodPackUnit")
    public PackageUnit getPackageUnitByDodPackUnit(@QueryParam("dodPackUnit") String dodPackUnit) {
        return service.getPackageUnitByDodPackUnit(dodPackUnit);
    }

    @GET
    @Path("/getPackageUnitByAnsiPackUnit")
    public PackageUnit getPackageUnitByAnsiPackUnit(@QueryParam("ansiPackUnit") String ansiPackUnit) {
        return service.getPackageUnitByAnsiPackUnit(ansiPackUnit);
	}

    @GET
    @Path("/getPackageUnitList")
    public List<PackageUnit> getPackageUnitList() {
        return service.getPackageUnitList();
	}

    @GET
    @Path("/getSizeUnitList")
    public List<PackageUnit> getSizeUnitList() {
        return service.getSizeUnitList();
    }

    @GET
    @Path("/getWeightUnitList")
    public List<PackageUnit> getWeightUnitList() {
        return service.getWeightUnitList();
    }

    @POST
    @Path("/searchForPackageUnits")
    public SearchResult<PackageUnit> searchForPackageUnits(@QueryParam("unitType") String unitType, @NotNull SearchInput searchInput) {
        return service.searchForPackageUnits(unitType, searchInput);
    }


}
