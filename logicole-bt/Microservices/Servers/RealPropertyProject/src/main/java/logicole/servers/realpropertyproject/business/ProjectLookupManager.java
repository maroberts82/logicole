package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReason;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.Milestone;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realpropertyproject.dao.projectlookup.CapitalImproveReasonDao;
import logicole.servers.realpropertyproject.dao.projectlookup.MilestoneDao;
import logicole.servers.realpropertyproject.dao.projectlookup.ProjectCodeDao;
import logicole.servers.realpropertyproject.dao.projectlookup.ProjectTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ProjectLookupManager extends BaseManager {

    @Inject
    private ProjectTypeDao projectTypeDao;

    @Inject
    private CapitalImproveReasonDao capitalImproveReasonDao;

    @Inject
    private MilestoneDao milestoneDao;

    @Inject
    private ProjectCodeDao projectCodeDao;

    public String getUserName() {
        return getCurrentUser().fullName;
    }

    public List<ProjectType> getProjectTypes() {
        return projectTypeDao.findAll();
    }

    public List<CapitalImproveReason> getCapitalImproveReason() {
        return capitalImproveReasonDao.findAll();
    }

    public List<Milestone> getMilestone() {
        return milestoneDao.findAll();
    }

    public List<ProjectCode> getProjectCode() {
        return projectCodeDao.findAll();
    }

    public ProjectType getProjectTypeById(String id) {
        return projectTypeDao.findById(id);
    }

    public ProjectType getProjectTypeByType(String type) {
        return projectTypeDao.findByTypeIgnoreCase(type);
    }

    public ProjectType updateProjectType(ProjectType projectType) {
        return projectTypeDao.update(projectType);
    }

    public ProjectType createProjectType(ProjectType projectType) {
        return projectTypeDao.insert(projectType);
    }

    public boolean deleteProjectType(String projectTypeId) {
        projectTypeDao.deleteById(projectTypeId);
        return true;
    }

    public ProjectCode getProjectCodeById(String id) {
        return projectCodeDao.findById(id);
    }

    public ProjectCode getProjectCodeByCode(String code) {
        return projectCodeDao.findByCodeIgnoreCase(code);
    }

    public ProjectCode updateProjectCode(ProjectCode projectCode) {
        return projectCodeDao.update(projectCode);
    }

    public ProjectCode createProjectCode(ProjectCode projectCode) {
        return projectCodeDao.insert(projectCode);
    }

    public boolean deleteProjectCode(String projectCodeId) {
        projectCodeDao.deleteById(projectCodeId);
        return true;
    }

    public Milestone getMilestoneById(String id) {
        return milestoneDao.findById(id);
    }

    public Milestone getMilestoneByCode(String code) {
        return milestoneDao.findByCodeIgnoreCase(code);
    }

    public Milestone updateProjectMilestone(Milestone milestone) {
        return milestoneDao.update(milestone);
    }

    public Milestone createProjectMilestone(Milestone milestone) {
        return milestoneDao.insert(milestone);
    }

    public boolean deleteProjectMilestone(String milestoneId) {
        milestoneDao.deleteById(milestoneId);
        return true;
    }

    public CapitalImproveReason getCapitalImproveReasonById(String id) {
        return capitalImproveReasonDao.findById(id);
    }

    public CapitalImproveReason getCapitalImproveReasonByCode(String code) {
        return capitalImproveReasonDao.findByCodeIgnoreCase(code);
    }

    public CapitalImproveReason updateCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return capitalImproveReasonDao.update(capitalImprovementReason);
    }

    public CapitalImproveReason createCapitalImprovementReason(CapitalImproveReason capitalImprovementReason) {
        return capitalImproveReasonDao.insert(capitalImprovementReason);
    }

    public boolean deleteCapitalImprovementReason(String capitalImprovementReasonId) {
        capitalImproveReasonDao.deleteById(capitalImprovementReasonId);
        return true;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = capitalImproveReasonDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} CapitalImprovement(s)", refObjectName, id, count);

                count = milestoneDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} Milestone(s)", refObjectName, id, count);

                count = projectCodeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ProjectCode(s)", refObjectName, id, count);

                count = projectTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ProjectType(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Requirement data reference", refObjectName);
                break;
        }
    }
}
