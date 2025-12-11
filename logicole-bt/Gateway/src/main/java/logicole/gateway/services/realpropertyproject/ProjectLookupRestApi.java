package logicole.gateway.services.realpropertyproject;

import io.swagger.annotations.Api;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.*;
import logicole.common.datamodels.system.TagRef;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

import java.util.List;

@Api(tags = {"RealPropertyProject"})
@ApplicationScoped
@Path("/projectlookup")
public class ProjectLookupRestApi extends ExternalRestApi<ProjectLookupService> {

    @GET
    @Path("/getProjectTypes")
    public List<ProjectType> getProjectTypes() {
        return service.getProjectTypes();
    }

    @GET
    @Path("/getCapitalImproveReason")
    public List<CapitalImproveReason> getCapitalImproveReason() {
        return service.getCapitalImproveReason();
    }

    @GET
    @Path("/getProjectMilestone")
    public List<Milestone> getProjectMilestones() { return service.getMilestone(); }

    @GET
    @Path("/getProjectCode")
    public List<ProjectCode> getProjectCode() { return service.getProjectCode(); }

    @GET
    @Path("/getProjectPriorities")
    public List<String> getProjectPriorities() { return service.getProjectPriorities(); }

    @GET
    @Path("/getProjectImpactReasons")
    public List<String> getProjectImpactReasons() {
        return service.getProjectImpactReasons();
    }

    @GET
    @Path("/getProjectImpactTypes")
    public List<String> getProjectImpactTypes() { return service.getProjectImpactTypes(); }

    @GET
    @Path("/getRealPropertyTags")
    public List<TagRef> getRealPropertyTags() {
        return service.getRealPropertyTags();
    }

    @POST
    @Path("/updateProjectType")
    public ProjectType updateProjectType(ProjectType projectType) {
        return service.updateProjectType(projectType);
    }

    @POST
    @Path("/createProjectType")
    public ProjectType createProjectType(ProjectType projectType) {
        return service.createProjectType(projectType);
    }

    @GET
    @Path("/deleteProjectType")
    public boolean deleteProjectType(@QueryParam("projectTypeId") String projectTypeId) {
        return service.deleteProjectType(projectTypeId);
    }

    @GET
    @Path("/getProjectEstimateTypes")
    public List<String> getProjectEstimateTypes() { return service.getProjectEstimateTypes(); }

    @POST
    @Path("/updateProjectCode")
    public ProjectCode updateProjectCode(ProjectCode projectCode) {
        return service.updateProjectCode(projectCode);
    }

    @POST
    @Path("/createProjectCode")
    public ProjectCode createProjectCode(ProjectCode projectCode) {
        return service.createProjectCode(projectCode);
    }

    @GET
    @Path("/deleteProjectCode")
    public boolean deleteProjectCode(@QueryParam("projectCodeId") String projectCodeId) {
        return service.deleteProjectCode(projectCodeId);
    }

    @POST
    @Path("/updateProjectMilestone")
    public Milestone updateProjectMilestone(Milestone milestone) {
        return service.updateProjectMilestone(milestone);
    }

    @POST
    @Path("/createProjectMilestone")
    public Milestone createProjectMilestone(Milestone milestone) {
        return service.createProjectMilestone(milestone);
    }

    @GET
    @Path("/deleteProjectMilestone")
    public boolean deleteProjectMilestone(@QueryParam("milestoneId") String milestoneId) {
        return service.deleteProjectMilestone(milestoneId);
    }

    @POST
    @Path("/updateCapitalImprovementReason")
    public CapitalImproveReason updateCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return service.updateCapitalImprovementReason(capitalImprovementReason);
    }

    @POST
    @Path("/createCapitalImprovementReason")
    public CapitalImproveReason createCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return service.createCapitalImprovementReason(capitalImprovementReason);
    }

    @GET
    @Path("/deleteCapitalImprovementReason")
    public boolean deleteCapitalImprovementReason(@QueryParam("capitalImprovementReasonId") String capitalImprovementReasonId) {
        return service.deleteCapitalImprovementReason(capitalImprovementReasonId);
    }

    @GET
    @Path("/getProjectAssignmentReasons")
    public List<String> getProjectAssignmentReasons() {
        return service.getProjectAssignmentReasons();
    }

    @GET
    @Path("/getProjectChecklistDescription")
    public List<String> getProjectChecklistDescription() {
        return service.getProjectChecklistDescription();
    }

    @GET
    @Path("/getProjectChecklistStatus")
    public List<String> getProjectChecklistStatus() {
        return service.getProjectChecklistStatus();
    }
    
    @GET
    @Path("/getProjectContractTypes")
    public List<EProjectContractType> getProjectContractTypes() {
        return service.getProjectContractTypes();
    }
}
