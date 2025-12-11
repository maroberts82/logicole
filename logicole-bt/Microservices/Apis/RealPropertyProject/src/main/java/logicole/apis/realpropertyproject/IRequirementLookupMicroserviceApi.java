package logicole.apis.realpropertyproject;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/requirementLookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRequirementLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getUserName")
    @Produces(MediaType.TEXT_PLAIN)
    String getUserName();

    @GET
    @Path("/getRequirementTypes")
    List<RequirementType> getRequirementTypes();

    @GET
    @Path("/getRequirementCodes")
    List<RequirementCode> getRequirementCodes();

    @GET
    @Path("/getRequirementWorkMethods")
    List<RequirementWorkMethod> getRequirementWorkMethods();

    @GET
    @Path("/getRequirementCategories")
    List<RequirementCategory> getRequirementCategories();

    @GET
    @Path("/getRequirementExecutionMethods")
    List<RequirementExecutionMethod> getRequirementExecutionMethods();

    @GET
    @Path("/getRequirementCategoryByCode")
    RequirementCategory getRequirementCategoryByCode(@QueryParam("code") String code);

    @POST
    @Path("/createRequirementCategory")
    RequirementCategory createRequirementCategory(RequirementCategory requirementCategory);

    @GET
    @Path("/getRequirementCategoryById")
    RequirementCategory getRequirementCategoryById(@QueryParam("Id") String id);

    @POST
    @Path("/updateRequirementCategory")
    RequirementCategory updateRequirementCategory(RequirementCategory requirementCategory) ;

    @GET
    @Path("/deleteRequirementCategory")
    boolean deleteRequirementCategory(@QueryParam("RequirementCategoryId") String requirementCategoryId);

    @GET
    @Path("/getRequirementCodeByCode")
    RequirementCode getRequirementCodeByCode(@QueryParam("code") String code);

    @GET
    @Path("/getRequirementCodeById")
    RequirementCode getRequirementCodeById(@QueryParam("Id") String id);

    @POST
    @Path("/updateRequirementCode")
    RequirementCode updateRequirementCode(RequirementCode requirementCode) ;

    @POST
    @Path("/createRequirementCode")
    RequirementCode createRequirementCode(RequirementCode requirementCode);

    @GET
    @Path("/deleteRequirementCode")
    boolean deleteRequirementCode(@QueryParam("RequirementCodeId") String id);

    @POST
    @Path("/updateRequirementExecutionMethod")
     RequirementExecutionMethod updateRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod) ;

    @POST
    @Path("/createRequirementExecutionMethod")
    RequirementExecutionMethod createRequirementExecutionMethod(RequirementExecutionMethod requirementExecutionMethod);

    @GET
    @Path("/deleteRequirementExecutionMethod")
    boolean deleteRequirementExecutionMethod(@QueryParam("RequirementExecutionMethodId") String id) ;

    @GET
    @Path("/getRequirementExecutionMethodByCode")
    RequirementExecutionMethod getRequirementExecutionMethodByCode(@QueryParam("code") String code);

    @GET
    @Path("/getRequirementExecutionMethodById")
    RequirementExecutionMethod getRequirementExecutionMethodById(@QueryParam("Id") String id);

    @POST
    @Path("/updateRequirementWorkMethod")
    RequirementWorkMethod updateRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod) ;

    @POST
    @Path("/createRequirementWorkMethod")
    RequirementWorkMethod createRequirementWorkMethod(RequirementWorkMethod requirementWorkMethod);

    @GET
    @Path("/deleteRequirementWorkMethod")
    boolean deleteRequirementWorkMethod(@QueryParam("RequirementWorkMethodId") String id);

    @GET
    @Path("/getRequirementWorkMethodByCode")
    RequirementWorkMethod getRequirementWorkMethodByCode(@QueryParam("code") String code);

    @GET
    @Path("/getRequirementWorkMethodById")
    RequirementWorkMethod getRequirementWorkMethodById(@QueryParam("Id") String id);

    @POST
    @Path("/updateRequirementType")
    RequirementType updateRequirementType(RequirementType requirementType) ;

    @POST
    @Path("/createRequirementType")
    RequirementType createRequirementType(RequirementType requirementType);

    @GET
    @Path("/deleteRequirementType")
    boolean deleteRequirementType(@QueryParam("RequirementTypeId") String id);

    @GET
    @Path("/getRequirementTypeByCode")
    RequirementType getRequirementTypeByCode(@QueryParam("code") String code);

    @GET
    @Path("/getRequirementTypeById")
    RequirementType getRequirementTypeById(@QueryParam("Id") String id);

    @GET
    @Path("/getRequirementFundingSources")
    List<RequirementFundingSource> getRequirementFundingSources();

    @POST
    @Path("/updateRequirementFundingSource")
    RequirementFundingSource updateRequirementFundingSource(RequirementFundingSource requirementFundingSource);

    @POST
    @Path("/createRequirementFundingSource")
    RequirementFundingSource createRequirementFundingSource(RequirementFundingSource requirementFundingSource);

    @GET
    @Path("/deleteRequirementFundingSource")
    boolean deleteRequirementFundingSource(@QueryParam("RequirementFundingSourceId") String id);

    @GET
    @Path("/getRequirementFundingSourceByCode")
    RequirementFundingSource getRequirementFundingSourceByCode(@QueryParam("code") String code);

    @GET
    @Path("/getRequirementFundingSourceById")
    RequirementFundingSource getRequirementFundingSourceById (@QueryParam("id") String id);
}
