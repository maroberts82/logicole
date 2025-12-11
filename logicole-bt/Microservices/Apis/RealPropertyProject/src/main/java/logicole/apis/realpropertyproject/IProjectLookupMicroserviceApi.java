package logicole.apis.realpropertyproject;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReason;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.Milestone;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IProjectLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getUserName")
    @Produces(MediaType.TEXT_PLAIN)
    String getUserName();

    @GET
    @Path("/getProjectTypes")
    List<ProjectType> getProjectTypes();

    @GET
    @Path("/getCapitalImproveReason")
    List<CapitalImproveReason> getCapitalImproveReason();

    @GET
    @Path("/getMilestone")
    List<Milestone> getMilestone();

    @GET
    @Path("/getProjectCode")
    List<ProjectCode> getProjectCode();

    @GET
    @Path("/getProjectTypeById")
    ProjectType getProjectTypeById(@QueryParam("projectTypeId") String projectTypeId);

    @GET
    @Path("/getProjectTypeByType")
    ProjectType getProjectTypeByType(@QueryParam("code") String code);

    @POST
    @Path("/updateProjectType")
    ProjectType updateProjectType(ProjectType projectType);

    @POST
    @Path("/createProjectType")
    ProjectType createProjectType(ProjectType projectType);

    @GET
    @Path("/deleteProjectType")
    boolean deleteProjectType(@QueryParam("projectTypeId") String projectTypeId);

    @GET
    @Path("/getProjectCodeById")
    ProjectCode getProjectCodeById(@QueryParam("projectCodeId") String projectCodeId);

    @GET
    @Path("/getProjectCodeByCode")
    ProjectCode getProjectCodeByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateProjectCode")
    ProjectCode updateProjectCode(ProjectCode projectCode);

    @POST
    @Path("/createProjectCode")
    ProjectCode createProjectCode(ProjectCode projectCode);

    @GET
    @Path("/deleteProjectCode")
    boolean deleteProjectCode(@QueryParam("projectCodeId") String projectCodeId);

    @GET
    @Path("/getMilestoneById")
    Milestone getMilestoneById(@QueryParam("milestoneId") String milestoneId);

    @GET
    @Path("/getMilestoneByCode")
    Milestone getMilestoneByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateProjectMilestone")
    Milestone updateProjectMilestone(Milestone milestone);

    @POST
    @Path("/createProjectMilestone")
    Milestone createProjectMilestone(Milestone milestone);

    @GET
    @Path("/deleteProjectMilestone")
    boolean deleteProjectMilestone(@QueryParam("milestoneId") String milestoneId);

    @GET
    @Path("/getCapitalImproveReasonById")
    CapitalImproveReason getCapitalImproveReasonById(@QueryParam("capitalImproveReasonId") String capitalImproveReasonId);

    @GET
    @Path("/getCapitalImproveReasonByCode")
    CapitalImproveReason getCapitalImproveReasonByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateCapitalImprovementReason")
    CapitalImproveReason updateCapitalImprovementReason(CapitalImproveReason capitalImprovementReason);

    @POST
    @Path("/createCapitalImprovementReason")
    CapitalImproveReason createCapitalImprovementReason(CapitalImproveReason capitalImprovementReason);

    @GET
    @Path("/deleteCapitalImprovementReason")
    boolean deleteCapitalImprovementReason(@QueryParam("capitalImprovementReasonId") String capitalImprovementReasonId);

}
