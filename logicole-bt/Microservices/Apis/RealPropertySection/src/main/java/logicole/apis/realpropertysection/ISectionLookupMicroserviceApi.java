package logicole.apis.realpropertysection;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeUnit;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintType;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISectionLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAllComponentSubtypes")
    List<ComponentSubtype> getAllComponentSubtypes();

    @GET
    @Path("/getAllPaintTypes")
    List<PaintType> getAllPaintTypes();

    @GET
    @Path("/getAllComponentSubtypeUnits")
    List<ComponentSubtypeUnit> getAllComponentSubtypeUnits();

    @POST
    @Path("/createNewPaintType")
    PaintType createNewPaintType(PaintType paintType);

    @POST
    @Path("/createComponentSubtype")
    ComponentSubtype createComponentSubtype(ComponentSubtype componentSubtype);

    @POST
    @Path("/createComponentSubtypeUnit")
    ComponentSubtypeUnit createComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit);

    @POST
    @Path("/updatePaintType")
    PaintType updatePaintType(PaintType paintType);

    @POST
    @Path("/updateComponentSubtype")
    ComponentSubtype updateComponentSubtype(ComponentSubtype componentSubtype);

    @POST
    @Path("/updateComponentSubtypeUnit")
    ComponentSubtypeUnit updateComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit);

    @GET
    @Path("/deletePaintType")
    boolean deletePaintType(@QueryParam("id") String id);

    @GET
    @Path("/deleteComponentSubtype")
    boolean deleteComponentSubtype(@QueryParam("id") String id);

    @GET
    @Path("/deleteComponentSubtypeUnit")
    boolean deleteComponentSubtypeUnit(@QueryParam("id") String id);

    @GET
    @Path("/getPaintTypeById")
    PaintType getPaintTypeById(@QueryParam("id") String id);

    @GET
    @Path("/getComponentSubtypeById")
    ComponentSubtype getComponentSubtypeById(@QueryParam("id") String id);

    @GET
    @Path("/getComponentSubtypeUnitById")
    ComponentSubtypeUnit getComponentSubtypeUnitById(@QueryParam("id") String id);

    @GET
    @Path("/getComponentSubtypeByDescription")
    ComponentSubtype getComponentSubtypeByDescription(@QueryParam("description") String description);

    @GET
    @Path("/getComponentSubtypeUnitByDescription")
    ComponentSubtypeUnit getComponentSubtypeUnitByDescription(@QueryParam("description") String description);

    @GET
    @Path("/getPaintTypeByType")
    PaintType getPaintTypeByType(@QueryParam("type") String type);


    @GET
    @Path("/getComponentSubtypeHierarchyById")
    ComponentSubtypeHierarchy getComponentSubtypeHierarchyById(@QueryParam("id") String id);

    @GET
    @Path("/getComponentSubtypeHierarchies")
    List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchies();

    @POST
    @Path("/createComponentSubtypeHierarchy")
    ComponentSubtypeHierarchy createComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy);

    @POST
    @Path("/updateComponentSubtypeHierarchy")
    ComponentSubtypeHierarchy updateComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy);

    @GET
    @Path("/deleteComponentSubtypeHierarchy")
    boolean deleteComponentSubtypeHierarchy(@QueryParam("id") String id);

}
