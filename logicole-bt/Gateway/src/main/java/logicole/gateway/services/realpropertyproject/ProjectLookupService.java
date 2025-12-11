package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectLookupMicroserviceApi;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.*;
import logicole.common.datamodels.system.EBusinessArea;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.system.TagService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class ProjectLookupService extends BaseGatewayService<IProjectLookupMicroserviceApi> {
    @Inject
    OrganizationService organizationService;

    @Inject
    TagService tagService;

    public ProjectLookupService() {
        super("ProjectLookup");
    }

    public List<ProjectType> getProjectTypes() {
        return microservice.getProjectTypes();
    }

    public List<CapitalImproveReason> getCapitalImproveReason() {
        return microservice.getCapitalImproveReason();
    }

    public List<Milestone> getMilestone() {
        return microservice.getMilestone();
    }

    public List<ProjectCode> getProjectCode() {
        return microservice.getProjectCode();
    }

    public List<String> getProjectPriorities() {
        List<String> prioritiesList = new ArrayList<>();
        for (EProjectPriorityType priority : EProjectPriorityType.values()) {
            prioritiesList.add(priority.displayText);
        }
        return prioritiesList;
    }

    public List<String> getProjectImpactReasons() {
        List<String> projectImpactReasons = new ArrayList<>();
        for (EProjectImpactReason projectImpactReason : EProjectImpactReason.values()) {
            projectImpactReasons.add(projectImpactReason.displayText);
        }
        return projectImpactReasons;
    }

    public List<String> getProjectImpactTypes() {
        List<String> projectImpactTypes = new ArrayList<>();
        for (EProjectImpactType projectImpactType : EProjectImpactType.values()) {
            projectImpactTypes.add(projectImpactType.displayText);
        }
        return projectImpactTypes;
    }

    public List<TagRef> getRealPropertyTags() {
        return tagService.getTagRefsForBusinessArea(EBusinessArea.REAL_PROPERTY_PROJECTS);
    }

    public List<String> getProjectEstimateTypes() {
        List<String> projectEstimateTypes = new ArrayList<>();
        for (EProjectEstimateType projectEstimateType : EProjectEstimateType.values()) {
            projectEstimateTypes.add(projectEstimateType.displayText);
        }
        return projectEstimateTypes;
    }

    public ProjectType updateProjectType(ProjectType projectType) {
        ProjectType foundProjectType = microservice.getProjectTypeById(projectType.getId());
        if (foundProjectType == null) {
            throw new ApplicationException("Project Type does not exist");
        } else {
            if (!foundProjectType.type.equalsIgnoreCase(projectType.type) && microservice.getProjectTypeByType(projectType.type) != null) {
                throw new ApplicationException("Project Type already exists");
            }
            foundProjectType.type = projectType.type;
            return microservice.updateProjectType(foundProjectType);
        }
    }

    public ProjectType createProjectType(ProjectType projectType) {
        ProjectType foundProjectType = microservice.getProjectTypeByType(projectType.type);
        if (foundProjectType == null) {
            projectType.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createProjectType(projectType);
        } else {
            throw new ApplicationException("Project Type already exists");
        }
    }

    public boolean deleteProjectType(String projectTypeId) {
        ProjectType foundProjectType = microservice.getProjectTypeById(projectTypeId);
        if (foundProjectType == null) {
            throw new ApplicationException("Project Type does not exist");
        } else {
            return microservice.deleteProjectType(projectTypeId);
        }
    }

    public ProjectCode updateProjectCode(ProjectCode projectCode) {
        ProjectCode foundProjectCode = microservice.getProjectCodeById(projectCode.getId());
        if (foundProjectCode == null) {
            throw new ApplicationException("Project Code does not exist");
        } else {
            if (!foundProjectCode.code.equalsIgnoreCase(projectCode.code) && microservice.getProjectCodeByCode(projectCode.code) != null) {
                throw new ApplicationException("Project Code already exists");
            }
            foundProjectCode.code = projectCode.code;
            foundProjectCode.description = projectCode.description;
            return microservice.updateProjectCode(foundProjectCode);
        }
    }

    public ProjectCode createProjectCode(ProjectCode projectCode) {
        ProjectCode foundProjectCode = microservice.getProjectCodeByCode(projectCode.code);
        if (foundProjectCode == null) {
            projectCode.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createProjectCode(projectCode);
        } else {
            throw new ApplicationException("Project Code already exists");
        }
    }

    public boolean deleteProjectCode(String projectCodeId) {
        ProjectCode foundProjectCode = microservice.getProjectCodeById(projectCodeId);
        if (foundProjectCode == null) {
            throw new ApplicationException("Project Code does not exist");
        } else {
            return microservice.deleteProjectCode(projectCodeId);
        }
    }

    public Milestone updateProjectMilestone(Milestone milestone) {
        Milestone foundMilestone = microservice.getMilestoneById(milestone.getId());
        if (foundMilestone == null) {
            throw new ApplicationException("Project Milestone does not exist");
        } else {
            if (!foundMilestone.code.equalsIgnoreCase(milestone.code) && microservice.getMilestoneByCode(milestone.code) != null) {
                throw new ApplicationException("Project Milestone already exists");
            }
            foundMilestone.code = milestone.code;
            return microservice.updateProjectMilestone(foundMilestone);
        }
    }

    public Milestone createProjectMilestone(Milestone milestone) {
        Milestone foundMilestone = microservice.getMilestoneByCode(milestone.code);
        if (foundMilestone == null) {
            milestone.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createProjectMilestone(milestone);
        } else {
            throw new ApplicationException("Project Milestone already exists");
        }
    }

    public boolean deleteProjectMilestone(String milestoneId) {
        Milestone foundMilestone = microservice.getMilestoneById(milestoneId);
        if (foundMilestone == null) {
            throw new ApplicationException("Project Milestone does not exist");
        } else {
            return microservice.deleteProjectMilestone(milestoneId);
        }
    }

    public CapitalImproveReason updateCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        CapitalImproveReason foundCapitalImproveReason = microservice.getCapitalImproveReasonById(capitalImprovementReason.getId());
        if (foundCapitalImproveReason == null) {
            throw new ApplicationException("Capital Improvement Reason does not exist");
        } else {
            if (!foundCapitalImproveReason.code.equalsIgnoreCase(capitalImprovementReason.code) && microservice.getCapitalImproveReasonByCode(capitalImprovementReason.code) != null) {
                throw new ApplicationException("Capital Improvement Reason already exists");
            }
            foundCapitalImproveReason.code = capitalImprovementReason.code;
            foundCapitalImproveReason.description = capitalImprovementReason.description;
            return microservice.updateCapitalImprovementReason(foundCapitalImproveReason);
        }
    }

    public CapitalImproveReason createCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        CapitalImproveReason foundCapitalImproveReason = microservice.getCapitalImproveReasonByCode(capitalImprovementReason.code);
        if (foundCapitalImproveReason == null) {
            capitalImprovementReason.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            return microservice.createCapitalImprovementReason(capitalImprovementReason);
        } else {
            throw new ApplicationException("Capital Improvement Reason already exists");
        }
    }

    public boolean deleteCapitalImprovementReason(String capitalImprovementReasonId) {
        CapitalImproveReason foundCapitalImproveReason = microservice.getCapitalImproveReasonById(capitalImprovementReasonId);
        if (foundCapitalImproveReason == null) {
            throw new ApplicationException("Capital Improvement Reason does not exist");
        } else {
            return microservice.deleteCapitalImprovementReason(capitalImprovementReasonId);
        }
    }

    public List<String> getProjectAssignmentReasons() {
        List<String> assignmentReasons = new ArrayList<>();
        for (EProjectAssignmentReason assignmentReason : EProjectAssignmentReason.values()) {
            assignmentReasons.add(assignmentReason.displayText);
        }
        return assignmentReasons;
    }

    public List<String> getProjectChecklistDescription() {
        List<String> checklistDescriptions = new ArrayList<>();
        for (EProjectChecklistDescription checklistDescription : EProjectChecklistDescription.values()) {
            checklistDescriptions.add(checklistDescription.displayText);
        }
        return checklistDescriptions;
    }


    public List<String> getProjectChecklistStatus() {
        List<String> checklistStatusList = new ArrayList<>();
        for (EProjectChecklistStatus checklistStatus : EProjectChecklistStatus.values()) {
            checklistStatusList.add(checklistStatus.displayText);
        }
        return checklistStatusList;
    }
    

    public List<EProjectContractType> getProjectContractTypes() {
        return Arrays.asList(EProjectContractType.values());
    }
}
