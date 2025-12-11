package logicole.servers.slep.business.project;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.business.LotNumberManager;
import logicole.servers.slep.business.SlepUserManager;
import logicole.servers.slep.dao.ConfigurationDao;
import logicole.servers.slep.dao.ProjectDao;
import logicole.servers.slep.dao.ProjectStatusDao;
import logicole.servers.slep.utils.ErrMsgStr;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProjectManager extends BaseManager {

    private static final int LOT_STATUS_ELIGIBLE_TESTING = 2;     // Eligible for Testing
    private static final int LOT_STATUS_SAMPLE_RECEIVED = 13;     // Ready for Test - Sample Received
    private static final int LOT_STATUS_TESTED_EXTENDED = 4;     // Tested - extended
    private static final int LOT_STATUS_TESTED_EXTENDED_FINAL = 5;     // TESTED - EXTENDED - FINAL. BUDGET TO REPLACE

    public static final Integer LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT = 3;
    protected static final Integer LOT_STATUS_CD_FAILED_TESTING = 10;

    protected static final Integer[] FDA_DECISION_DATE_NOT_REQUIRED = new Integer[]{
            LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT
    };
    protected static final Integer[] ADDABLE_LOT_STATUS_CD_LIST = new Integer[]{
            LOT_STATUS_ELIGIBLE_TESTING,
            LOT_STATUS_SAMPLE_RECEIVED
    };
    protected static final Integer[] REQUIRES_NEW_EXP_DATE_STATUS_CD_LIST = new Integer[]{
            LOT_STATUS_TESTED_EXTENDED,
            LOT_STATUS_TESTED_EXTENDED_FINAL,
            LOT_STATUS_CD_FAILED_TESTING
    };

    private static final String ACTION_VIEW_STR = "View";
    private static final String ACTION_EDIT_STR = "Edit";
    private static final String ACTION_VERIFY_STR = "Verify";

    private static final int PROJECT_ID_MAX_LENGTH = 10;
    private static final int COMMENT_MAX_LENGTH = 200;
    private static final int FDA_DECISION_MAX_LENGTH = 200;


    static final int PROJECT_STATUS_INITIATED = 1;
    static final int PROJECT_STATUS_COMPLETED = 5;

    @Inject
    private ProjectDao projectDao;
    @Inject
    private ProjectStatusDao projectStatusDao;
    @Inject
    private LotNumberManager lotManager;
    @Inject
    private SlepUserManager userManager;
    @Inject
    private FilterUtil filterUtil;
    @Inject
    private ConfigurationDao configurationDao;

    private Map<String, String> projectFilterMap = new HashMap<>();
    private Map<String, String> projectLotFilterMap = new HashMap<>();
    private List<SlepProjectStatus> projectStatusList;

    @PostConstruct
    public void start() {
        try {
            projectFilterMap = FilterUtil.createFilterMap(SlepProject.class);
            projectLotFilterMap = FilterUtil.createFilterMap(ProjectLotNumber.class);
            projectStatusList = getProjectStatusList();
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
        }
    }

    public List<SlepProject> getProjectList(APIFetchListFilter filter, boolean includeAction, boolean hasEditPermission) {
        List<SlepProject> projects = getProjectDOList(filter);

        if (includeAction && !ListUtil.isEmpty(projects)) {
            getActionsForProjectList(projects, hasEditPermission);
        }
        return projects;
    }

    public List<SlepProject> getProjectDOList(APIFetchListFilter filter) {
        List<SlepProject> projects = null;
        if (filter == null) {
            projects = projectDao.getProjects();
        } else {
            projects = projectDao.getProjectsWithFilter(filter);
        }

        return projects;
    }

    public SlepProject getProjectDetails(String projectId, APIFetchListFilter filter) {
        SlepProject projectEntity = projectDao.getProjectByProjectId(projectId);
        if (projectEntity == null) {
            return null;
        }

        List<ProjectLotNumber> projectLotNumberList = projectEntity.slepLotNumbers;

        if (filter != null) { // filter out unqualified lot numbers
            projectLotNumberList = filterUtil.filterList(ProjectLotNumber.class, filter, projectLotNumberList);
            projectEntity.slepLotNumbers = projectLotNumberList;
        }

        if (projectLotNumberList != null && !projectLotNumberList.isEmpty()) {
            List<String> lotNumIds = projectLotNumberList.stream().map(lot -> lot.id).collect(Collectors.toList());
            List<SlepLotNumber> lotNumList;
            lotNumList = lotManager.getLotNumberListByIds(lotNumIds);

            if (lotNumList == null || lotNumList.isEmpty()) {
                projectEntity.slepLotNumbers = null;
            } else {
                SlepLotNumber lotDO;
                List<ProjectLotNumber> removedList = new ArrayList<>();
                for (ProjectLotNumber projectLot : projectLotNumberList) {
                    lotDO = findLotNumberDO(projectLot.id, lotNumList);
                    if (lotDO == null) { // remove this lot number
                        removedList.add(projectLot);
                    } else { // update lot number info
                        lotNumList.remove(lotDO);
                        projectLot.lotNumberInfo = lotDO;
                    }
                }

                if (!removedList.isEmpty())
                    projectLotNumberList.removeAll(removedList);
            }
        }
        projectEntity.sortLotNumbers();

        return projectEntity;
    }

    private SlepLotNumber findLotNumberDO(String id, List<SlepLotNumber> lotList) {
        for (SlepLotNumber lotNumDO : lotList) {
            if (id.equalsIgnoreCase(lotNumDO.getId()))
                return lotNumDO;
        }
        return null;
    }

    public List<SlepLotNumber> getAddableLotNumbers() {
        return lotManager.getLotNumbersNotInProject(getAddableLotStatuses());
    }

    public void addProject(SlepProject project) throws ValidationException {
        validateProjectInput(project);
        validateLotNumbers(project.slepLotNumbers, false);

        if (projectDao.getProjectByProjectId(project.projectId) != null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_ENTITY_ALREADY_EXIST);
        }

        Map<LotNumberIdentifier, SlepLotNumber> identifierLotMap = getAddableLotsMap();

        List<ProjectLotNumber> projectLots = new ArrayList<>(project.slepLotNumbers.size());
        List<String> lotIds = new ArrayList<>(project.slepLotNumbers.size());
        LotStatus defaultLotStatus = new LotStatus(lotManager.getStatusFromCd(LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT));

        for (ProjectLotNumber lotInfo : project.slepLotNumbers) {
            SlepLotNumber lot = identifierLotMap.get(new LotNumberIdentifier(lotInfo.lotNumberInfo));

            if (lot == null) {
                //lot may not be added to a project
                throw new ValidationException(ErrMsgStr.ERR_PROJECT_LOTNUMBER_NOT_ADDABLE);
            }

            lotIds.add(lot.getId());

            ProjectLotNumber projLot = new ProjectLotNumber(lot.getId(), lotInfo, defaultLotStatus);
            projLot.fdaDecision = defaultLotStatus.statusDescription;

            projectLots.add(projLot);
        }

        ProjectStatus statusDO = new ProjectStatus(PROJECT_STATUS_INITIATED, getStatusTxFromCd(PROJECT_STATUS_INITIATED));

        SlepProject projectDO = SlepProject.getSlepProject(project, getCurrentUser().fullName, projectLots, statusDO);

        SlepProject newProject = projectDao.addProject(projectDO);

        try {
            lotManager.updateLotNumbersWithProject(lotIds, project.projectId);
        } catch (Exception e) {
            //rollback project creation
            projectDao.deleteProjectByObjectId(newProject.getId());

            logger.error(ErrMsgStr.STR_ERR_DATAACCESS_EXCEPTION);
            throw e;
        }
    }

    public void editProject(SlepProject projectInfo) throws ValidationException {
        validateProjectInput(projectInfo);
        validateLotNumbers(projectInfo.slepLotNumbers, true);

        if (!isEditProjectInputValid(projectInfo)) {
            throw new ValidationException(ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        SlepProject project = projectDao.getProjectByProjectId(projectInfo.projectId);

        if (project == null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
        }

        if (project.projectStatusRef == null || Integer.valueOf(PROJECT_STATUS_COMPLETED).equals(project.projectStatusRef.statusCode)) {
            throw new ValidationException(ErrMsgStr.ERR_PROJECT_NOT_EDITABLE);
        }

        Integer statusCd = projectInfo.projectStatusRef.statusDescription == null ? null
                : getStatusCdFromTx(projectInfo.projectStatusRef.statusDescription);

        /*
         * **special case**
         *   if status is completed, mark status as completed and make no other edits
         */
        if (statusCd != null && statusCd.equals(PROJECT_STATUS_COMPLETED)) {
            markProjectAsComplete(project);
        } else {
            editProject(projectInfo, project);
        }
    }

    private void editProject(SlepProject projectInfo, SlepProject unmodifiedProject) throws ValidationException {
        SlepProject modifiedProject = SlepProject.getSlepProjectDO(unmodifiedProject, getCurrentUser().fullName);

        EditProjectHelper helper = new EditProjectHelper(lotManager, projectInfo.slepLotNumbers);

        helper.updateLotNumbersOfProject(modifiedProject);

        modifiedProject.startDate = projectInfo.startDate;
        modifiedProject.endDate = projectInfo.endDate;
        modifiedProject.estimatedFdaCostAmt = projectInfo.estimatedFdaCostAmt;
        modifiedProject.finalFdaCostAmt = projectInfo.finalFdaCostAmt;
        modifiedProject.comment = projectInfo.comment;

        projectDao.editProject(modifiedProject);

        try {
            updateLotsWithProjectEdits(helper, modifiedProject.projectId);
        } catch (Exception e) {
            //rollback project edits
            projectDao.update(unmodifiedProject);

            logger.error(ErrMsgStr.STR_ERR_DATAACCESS_EXCEPTION);
            throw e;
        }
    }

    public boolean validateProjectFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter == null) {
            return true;
        }
        return filter.validateInput(projectFilterMap);
    }

    public boolean validateProjectLotNumberFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter == null) {
            return true;
        }
        return filter.validateInput(projectLotFilterMap);
    }

    private void updateLotsWithProjectEdits(EditProjectHelper helper, String projectId) throws ValidationException {
        if (!ListUtil.isEmpty(helper.getInvalidatedLots())) {
            Date now = new Date();
            for (SlepLotNumber lot : helper.getInvalidatedLots()) {
                boolean isLotRemoved = helper.getRemovedLotIds().contains(lot.getId());
                revertVerifiedLot(lot, projectId, now, isLotRemoved);
            }
        }

        if (!ListUtil.isEmpty(helper.getRemovedLotIds())) {
            lotManager.removeProjectFromLotNumbers(helper.getRemovedLotIds());
        }

        if (!ListUtil.isEmpty(helper.getAddedLotIds())) {
            lotManager.updateLotNumbersWithProject(helper.getAddedLotIds(), projectId);
        }
    }

    private void revertVerifiedLot(SlepLotNumber lot, String projectId, Date updateDate, boolean isLotRemoved) throws ValidationException {
        Date oldCurrExpDate = projectDao.getMaxNewExpirationDate(lot.slepCatalogRef.nsn, lot.lotNum, projectId);

        if (oldCurrExpDate != null) {
            lot.currentExpDate = oldCurrExpDate;
        } else {
            lot.currentExpDate = lot.originalExpDate;
        }

        if (!isLotRemoved) {
            SlepLotStatus defaultLotStatus = lotManager.getStatusFromCd(LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT);
            lot.updateLotStatus(defaultLotStatus.statusCode, defaultLotStatus.statusDescription, updateDate);
        }
        lotManager.editLotNumber(lot);
    }

    private void markProjectAsComplete(SlepProject unmodifiedProject) throws ValidationException {
        if (!isProjectCompletable(unmodifiedProject)) {
            throw new ValidationException(ErrMsgStr.ERR_PROJECT_NOT_COMPLETABLE);
        }

        if (unmodifiedProject.slepLotNumbers.stream().anyMatch(lot -> lot.verifiedDate == null)) {
            throw new ValidationException(ErrMsgStr.ERR_PROJECT_LOTS_NOT_VERIFIED);
        }

        SlepProject modifiedProject = SlepProject.getSlepProjectDO(unmodifiedProject, getCurrentUser().fullName);

        modifiedProject.projectStatusRef = new ProjectStatus(PROJECT_STATUS_COMPLETED, getStatusTxFromCd(PROJECT_STATUS_COMPLETED));
        projectDao.editProject(modifiedProject);

        try {
            lotManager.moveProjectIdFromCurrentToPrevious(modifiedProject.projectId);
        } catch (Exception e) {
            //rollback project edits
            projectDao.update(unmodifiedProject);

            logger.error(ErrMsgStr.STR_ERR_DATAACCESS_EXCEPTION);
            throw e;
        }
    }

    private boolean isProjectCompletable(SlepProject project) {
        return
                project.endDate != null
                        && project.estimatedFdaCostAmt != null
                        && project.finalFdaCostAmt != null;
    }

    private Map<LotNumberIdentifier, SlepLotNumber> getAddableLotsMap() {
        List<SlepLotNumber> lots = lotManager.getLotNumbersNotInProject(getAddableLotStatuses());

        Map<LotNumberIdentifier, SlepLotNumber> identifierLotMap = new HashMap<>(lots.size());
        for (SlepLotNumber lot : lots) {
            identifierLotMap.put(new LotNumberIdentifier(lot.slepCatalogRef.nsn, lot.lotNum), lot);
        }
        return identifierLotMap;
    }

    public void verifyProject(SlepProject projectInfo) throws ValidationException {
        validateProjectInputForVerify(projectInfo);

        SlepProject unmodifiedProject = projectDao.getProjectByProjectId(projectInfo.projectId);

        if (unmodifiedProject == null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
        }

        VerifyProjectHelper helper = new VerifyProjectHelper(unmodifiedProject, projectInfo.slepLotNumbers, getCurrentUser().fullName);

        helper.verifyProjectLotNumbers();

        List<SlepLotNumber> lotsForRollback = new ArrayList<>();

        //mark specified lot numbers as verified in Project collection
        projectDao.editProject(helper.getModifiedProject());

        //update lot number documents in LotNumber collection
        try {
            List<SlepLotNumber> lotEntities = lotManager.getLotNumberListByIds(new ArrayList<>(helper.getVerifiedLotNumberIds()));
            //dmles does not currently have a bulk write operation -- 2018-06-29
            for (SlepLotNumber unmodifiedLot : lotEntities) {
                SlepLotNumber updatedLot = helper.getLotNumberWithUpdatedValues(unmodifiedLot);

                lotManager.editLotNumber(updatedLot);

                lotsForRollback.add(unmodifiedLot);
            }
        } catch (Exception e) { //rollback project edits and lotNumber edits
            projectDao.editProject(unmodifiedProject);
            lotsForRollback.forEach(lotManager::updateLotNumber);

            logger.error(ErrMsgStr.STR_ERR_DATAACCESS_EXCEPTION);
            throw e;
        }
    }

    private void getActionsForProjectList(List<SlepProject> projectList, boolean hasEditPermission) {
        List<String> actions = getAllowedActions();

        List<String> qualifiedActions;
        String defaultLotStatusTx = lotManager
                .getStatusFromCd(LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT).statusDescription;

        for (SlepProject project : projectList) {
            qualifiedActions = new ArrayList<>(actions);

            boolean isProjectEditable = canEditProject(project);

            if (!isProjectEditable || !hasEditPermission) {
                qualifiedActions.remove(ACTION_EDIT_STR);
            }

            if (!isProjectEditable || !needVerifiedProject(project, defaultLotStatusTx) || !hasEditPermission) {
                qualifiedActions.remove(ACTION_VERIFY_STR);
            }
            project.action = qualifiedActions;

            // Remove lot numbers.  They are not needed in response.  Makes the download size MUCH smaller
            project.slepLotNumbers = null;
        }

    }

    private boolean canEditProject(SlepProject project) {
        String projectStatus = project.projectStatusRef.statusDescription;
        if (StringUtil.isEmptyOrNull(projectStatus))
            return true;

        int statusCode = getStatusCdFromTx(projectStatus);
        return (statusCode != PROJECT_STATUS_COMPLETED);
    }

    private boolean needVerifiedProject(SlepProject project, String defaultLotStatusTx) {
        List<ProjectLotNumber> lotNumbers = project.slepLotNumbers;

        if (lotNumbers == null) {
            return false;
        }

        for (ProjectLotNumber lot : lotNumbers) {
            if (!StringUtil.isEmptyOrNull(lot.fdaDecision) && lot.verifiedDate == null &&
                    !defaultLotStatusTx.equals(lot.fdaLotStatusRef.statusDescription))
                return true;
        }
        return false;
    }

    private List<String> getAllowedActions() {
        List<String> actionList = new ArrayList<>();

        actionList.add(ACTION_VIEW_STR);
        actionList.add(ACTION_VERIFY_STR);
        actionList.add(ACTION_EDIT_STR);

        return actionList;
    }

    public List<SlepProjectStatus> getProjectStatusList() {
        List<SlepProjectStatus> statusList = projectStatusDao.getProjectStatuses();
        if (statusList == null) {
            return new ArrayList<>(0);
        }
        return statusList;
    }

    private Integer getStatusCdFromTx(String projectStatusTx) {
        Predicate<SlepProjectStatus> textFilter = status -> projectStatusTx.equalsIgnoreCase(status.statusDescription);
        Optional<SlepProjectStatus> statusInfo = projectStatusList.stream().filter(textFilter).findAny();

        return statusInfo.isPresent() ? statusInfo.get().statusCode : null;
    }

    private String getStatusTxFromCd(Integer projectStatusCd) {
        Predicate<SlepProjectStatus> codeFilter = status -> projectStatusCd.equals(status.statusCode);
        Optional<SlepProjectStatus> statusInfo = projectStatusList.stream().filter(codeFilter).findAny();

        return statusInfo.isPresent() ? statusInfo.get().statusDescription : null;
    }

    private boolean isFdaDecisionDateValid(int lotStatusCd, Date fdaDecisionDate) {
        List<Integer> requiringStatuses = Arrays.asList(FDA_DECISION_DATE_NOT_REQUIRED);

        boolean isFdaDecisionRequired = !requiringStatuses.contains(lotStatusCd);

        return
                (fdaDecisionDate == null && !isFdaDecisionRequired) ||
                        (fdaDecisionDate != null && isFdaDecisionRequired);
    }

    private boolean isEditProjectInputValid(SlepProject projectInfo) {
        for (ProjectLotNumber lot : projectInfo.slepLotNumbers) {
            if (lot.fdaLotStatusRef.statusDescription == null) {
                continue;
            }

            SlepLotStatus newLotStatus = lotManager.getStatusFromTx(lot.fdaLotStatusRef.statusDescription);

            if (!areStatusesValid(newLotStatus, lot.fdaDecision)) {
                return false;
            }

            if (!isFdaDecisionDateValid(newLotStatus.statusCode, lot.fdaDecisionDate)) {
                return false;
            }

            if (!VerifyProjectHelper.isExpirationDateValid(newLotStatus.statusCode, lot.newExpirationDate)) {
                return false;
            }
        }
        return true;
    }

    private boolean areStatusesValid(SlepLotStatus newLotStatus, String fdaDecision) {
        if (newLotStatus == null || !newLotStatus.isFdaStatus) {
            return false;
        }

        if (!newLotStatus.statusDescription.equals(fdaDecision)) {
            SlepLotStatus fdaStatus = lotManager.getStatusFromTx(fdaDecision);

            if (fdaStatus == null || !fdaStatus.isFdaStatus) {
                return false;
            }
        }
        return true;
    }

    private List<Integer> getAddableLotStatuses() {
        return Arrays.asList(ADDABLE_LOT_STATUS_CD_LIST);
    }

    private void validateProjectInput(SlepProject project) throws ValidationException {
        if (project == null) {
            throw new ValidationException("Project: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        validateProjectInputForVerify(project);

        if (project.estimatedFdaCostAmt != null && project.estimatedFdaCostAmt < 0) {
            throw new ValidationException("estimatedFdaCostAmt: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (project.finalFdaCostAmt != null && project.finalFdaCostAmt < 0) {
            throw new ValidationException("estimatedFdaCostAmt: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (project.startDate == null) {
            throw new ValidationException("startDate: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (project.endDate != null
                && project.endDate.compareTo(project.startDate) < 0) {
            throw new ValidationException("endDate: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (!StringUtil.isBlankOrNull(project.comment)
                && project.comment.length() > COMMENT_MAX_LENGTH) {
            throw new ValidationException("Comment must not be any longer than " + COMMENT_MAX_LENGTH + " characters");
        }
    }

    private void validateProjectInputForVerify(SlepProject project) throws ValidationException {
        if (project == null) {
            throw new ValidationException("project: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (StringUtil.isBlankOrNull(project.projectId)
                || project.projectId.length() > PROJECT_ID_MAX_LENGTH) {
            throw new ValidationException("projectId: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (ListUtil.isEmpty(project.slepLotNumbers)) {
            throw new ValidationException("Project must contain Lot Numbers");
        }
    }

    private void validateLotNumbers(List<ProjectLotNumber> lotNumbers, boolean isEdit) throws ValidationException {

        for (ProjectLotNumber lot : lotNumbers) {
            if (lot.lotNumberInfo == null) {
                throw new ValidationException("lotNumberInfo is required");
            }

            if (lot.lotNumberInfo.slepCatalogRef == null || lot.lotNumberInfo.slepCatalogRef.nsn == null) {
                throw new ValidationException("nsn is required");
            }

            if (lot.lotNumberInfo.lotNum == null) {
                throw new ValidationException("lotNum is required");
            }

            if (isEdit &&
                    (
                            lot.fdaLotStatusRef.statusDescription != null ||
                                    lot.fdaDecision != null ||
                                    lot.newExpirationDate != null ||
                                    lot.fdaDecisionDate != null
                    )
            ) {
                validateLotNumberForEdit(lot);
            }
        }
    }

    private void validateLotNumberForEdit(ProjectLotNumber lot) throws ValidationException {

        if (StringUtil.isBlankOrNull(lot.fdaLotStatusRef.statusDescription)) {
            throw new ValidationException("fdaLotStatusTX is required");
        }

        if (StringUtil.isBlankOrNull(lot.fdaDecision)
                || lot.fdaDecision.length() > FDA_DECISION_MAX_LENGTH) {
            throw new ValidationException("fdaDecision: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }

        if (!StringUtil.isBlankOrNull(lot.comment)
                && lot.comment.length() > COMMENT_MAX_LENGTH) {
            throw new ValidationException("lotNumber.comment: " + ErrMsgStr.STR_ERR_INVALID_INPUT);
        }
    }

    public Integer getMaxUploadSize() {
        Configuration config = configurationDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public Attachment saveAttachment(String projectId, Attachment attachmentToSave) {
        SlepProject slepProject = Objects.requireNonNull(projectDao.findById(projectId), "Project was not found");

        boolean attachmentFound = false;
        if (slepProject.attachments != null) {
            for (Attachment attachment : slepProject.attachments) {
                if (attachment.fileRef.fileId.equals(attachmentToSave.fileRef.fileId)) {
                    attachment.description = attachmentToSave.description;
                    attachment.category = attachmentToSave.category;
                    attachment.section = attachmentToSave.section;
                    attachmentFound = true;
                    break;
                }
            }
        } else {
            slepProject.attachments = new ArrayList<>();
        }

        if (!attachmentFound) {
            attachmentToSave.source = "SLEP";
            slepProject.attachments.add(attachmentToSave);
        }
        projectDao.saveAttachments(slepProject);
        return attachmentToSave;
    }

    public boolean removeAttachment(String projectId, String fileId) {
        SlepProject slepProject = Objects.requireNonNull(projectDao.findById(projectId), "Project was not found");

        boolean attachmentFound = false;
        for (int i = 0; i < slepProject.attachments.size(); i++) {
            if (fileId.equals(slepProject.attachments.get(i).fileRef.fileId)) {
                slepProject.attachments.remove(i);
                attachmentFound = true;
                break;
            }
        }
        if (attachmentFound) {
            projectDao.saveAttachments(slepProject);
        }
        return attachmentFound;
    }

    public List<String> getDocumentTypes() {
        Configuration config = configurationDao.getProjectDocumentTypes();

        String[] docTypes = config.value.split(",");
        List <String> documentTypes = Arrays.asList(docTypes);

        return documentTypes;
    }

}
