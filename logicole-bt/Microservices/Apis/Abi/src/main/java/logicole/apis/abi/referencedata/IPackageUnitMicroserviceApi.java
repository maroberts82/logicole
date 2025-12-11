package logicole.apis.abi.referencedata;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.product.SiteCatalogRecord;

import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/packageUnit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPackageUnitMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getPackageUnitByDodPackUnit")
    PackageUnit getPackageUnitByDodPackUnit(@QueryParam("dodPackUnit") String dodPackUnit);

    @GET
    @Path("/getPackageUnitByAnsiPackUnit")
    PackageUnit getPackageUnitByAnsiPackUnit(@QueryParam("ansiPackUnit") String ansiPackUnit);

    @GET
    @Path("/getPackageUnitList")
	List<PackageUnit> getPackageUnitList();

    @GET
    @Path("/getSizeUnitList")
    List<PackageUnit> getSizeUnitList();

    @GET
    @Path("/getWeightUnitList")
    List<PackageUnit> getWeightUnitList();

    @POST
    @Path("/searchForPackageUnits")
    SearchResult<PackageUnit> searchForPackageUnits(@QueryParam("unitType") String unitType, SearchInput searchInput);

}
