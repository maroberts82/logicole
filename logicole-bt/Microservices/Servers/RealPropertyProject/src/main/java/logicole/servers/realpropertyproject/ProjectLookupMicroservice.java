package logicole.servers.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectLookupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReason;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.Milestone;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertyproject.business.ProjectLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ProjectLookupMicroservice extends Microservice implements IProjectLookupMicroserviceApi {

    public ProjectLookupMicroservice() {
        super("Real Property Project Lookup");
    }

    @Inject
    private ProjectLookupManager projectLookupManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = projectLookupManager;
    }

    @Override
    public String getUserName() {
        return projectLookupManager.getUserName();
    }

    @Override
    public List<ProjectType> getProjectTypes() {
        return projectLookupManager.getProjectTypes();
    }

    @Override
    public List<CapitalImproveReason> getCapitalImproveReason() {
        return projectLookupManager.getCapitalImproveReason();
    }

    @Override
    public List<Milestone> getMilestone() {
        return projectLookupManager.getMilestone();
    }

    @Override
    public List<ProjectCode> getProjectCode() {
        return projectLookupManager.getProjectCode();
    }

    @Override
    public ProjectType getProjectTypeById(String projectTypeId) {
        return projectLookupManager.getProjectTypeById(projectTypeId);
    }

    @Override
    public ProjectType getProjectTypeByType(String type) {
        return projectLookupManager.getProjectTypeByType(type);
    }

    @Override
    public ProjectType updateProjectType(ProjectType projectType) {
        return projectLookupManager.updateProjectType(projectType);
    }

    @Override
    public ProjectType createProjectType(ProjectType projectType) {
        return projectLookupManager.createProjectType(projectType);
    }

    @Override
    public boolean deleteProjectType(String projectTypeId) {
        return projectLookupManager.deleteProjectType(projectTypeId);
    }

    @Override
    public ProjectCode getProjectCodeById(String projectCodeId) {
        return projectLookupManager.getProjectCodeById(projectCodeId);
    }

    @Override
    public ProjectCode getProjectCodeByCode(String code) {
        return projectLookupManager.getProjectCodeByCode(code);
    }

    @Override
    public ProjectCode updateProjectCode(ProjectCode projectCode) {
        return projectLookupManager.updateProjectCode(projectCode);
    }

    @Override
    public ProjectCode createProjectCode(ProjectCode projectCode) {
        return projectLookupManager.createProjectCode(projectCode);
    }

    @Override
    public boolean deleteProjectCode(String projectCodeId) {
        return projectLookupManager.deleteProjectCode(projectCodeId);
    }

    @Override
    public Milestone getMilestoneById(String milestoneId) {
        return projectLookupManager.getMilestoneById(milestoneId);
    }

    @Override
    public Milestone getMilestoneByCode(String code) {
        return projectLookupManager.getMilestoneByCode(code);
    }

    @Override
    public Milestone updateProjectMilestone(Milestone milestone) {
        return projectLookupManager.updateProjectMilestone(milestone);
    }

    @Override
    public Milestone createProjectMilestone(Milestone milestone) {
        return projectLookupManager.createProjectMilestone(milestone);
    }

    @Override
    public boolean deleteProjectMilestone(String milestoneId) {
        return projectLookupManager.deleteProjectMilestone(milestoneId);
    }

    @Override
    public CapitalImproveReason getCapitalImproveReasonById(String capitalImproveReasonId) {
        return projectLookupManager.getCapitalImproveReasonById(capitalImproveReasonId);
    }

    @Override
    public CapitalImproveReason getCapitalImproveReasonByCode(String code) {
        return projectLookupManager.getCapitalImproveReasonByCode(code);
    }

    @Override
    public CapitalImproveReason updateCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return projectLookupManager.updateCapitalImprovementReason(capitalImprovementReason);
    }

    @Override
    public CapitalImproveReason createCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return projectLookupManager.createCapitalImprovementReason(capitalImprovementReason);
    }

    @Override
    public boolean deleteCapitalImprovementReason(String capitalImprovementReasonId) {
        return projectLookupManager.deleteCapitalImprovementReason(capitalImprovementReasonId);
    }
}
