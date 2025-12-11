package logicole.apis.organization;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationTreeStructure;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/treeStructure")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOrganizationTreeStructureMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getOrganizationTreeStructures")
    List<OrganizationTreeStructure> getOrganizationTreeStructures(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getOrganizationTreeStructure")
    OrganizationTreeStructure getOrganizationTreeStructure(@QueryParam("organizationTreeStructureId") String organizationTreeStructureId);

    @POST
    @Path("/createOrganizationTreeStructure")
    OrganizationTreeStructure createOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure);

    @POST
    @Path("/updateOrganizationTreeStructure")
    OrganizationTreeStructure updateOrganizationTreeStructure(OrganizationTreeStructure organizationTreeStructure);

    @POST
    @Path("/deleteOrganizationTreeStructure")
    void deleteOrganizationTreeStructure(String organizationTreeStructureId);

}
