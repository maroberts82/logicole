package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReason;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.Milestone;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.RequestData;
import logicole.servers.realpropertyproject.dao.projectlookup.CapitalImproveReasonDao;
import logicole.servers.realpropertyproject.dao.projectlookup.MilestoneDao;
import logicole.servers.realpropertyproject.dao.projectlookup.ProjectCodeDao;
import logicole.servers.realpropertyproject.dao.projectlookup.ProjectTypeDao;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProjectLookupManagerTest {

    @Spy
    @InjectMocks
    private ProjectLookupManager managerSpy;

    @Mock
    private ProjectTypeDao projectTypeDao;

    @Mock
    private ProjectCodeDao projectCodeDao;

    @Mock
    private MilestoneDao milestoneDao;

    @Mock
    private CapitalImproveReasonDao capitalImproveReasonDao;

    @Mock
    private ProjectType projectType;

    @Mock
    private ProjectCode projectCode;

    @Mock
    private Milestone milestone;

    @Mock
    private CapitalImproveReason capitalImproveReason;

    @Mock
    RequestData requestData;

    private String objectId = ObjectId.get().toHexString();
    private String objectCode = "ABCD";
    private String objectType = "Type";

    private List<ProjectType> projectTypeList = new ArrayList<>();
    private List<ProjectCode> projectCodeList = new ArrayList<>();
    private List<Milestone> milestoneList = new ArrayList<>();
    private List<CapitalImproveReason> capitalImproveReasonList = new ArrayList<>();

    private String currentUserId = "59723d10c657cd24542a5b5b";
    private String currentUserCurrentOrgId = "currentOrgId";
    private String currentUserFullName = "Test, User";

    @Before
    public void setUp() throws Exception {
        projectType = new ProjectType();
        projectType.setId(objectId);
        projectType.type = objectType;
        this.projectTypeList.add(projectType);

        projectCode = new ProjectCode();
        projectCode.setId(objectId);
        projectCode.code = objectCode;
        this.projectCodeList.add(projectCode);

        milestone = new Milestone();
        milestone.setId(objectId);
        milestone.code = objectType;
        this.milestoneList.add(milestone);

        capitalImproveReason = new CapitalImproveReason();
        capitalImproveReason.setId(objectId);
        capitalImproveReason.code = objectType;
        this.capitalImproveReasonList.add(capitalImproveReason);

    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getUserNameTest() {
        this.getCurrentUser(false);
        managerSpy.getUserName();
    }

    @Test
    public void projectTypeListTest() {
        when(projectTypeDao.findAll()).thenReturn(projectTypeList);
        managerSpy.getProjectTypes();
    }

    @Test
    public void projectCodeListTest() {
        when(projectCodeDao.findAll()).thenReturn(projectCodeList);
        managerSpy.getProjectCode();
    }

    @Test
    public void milestoneListTest() {
        when(milestoneDao.findAll()).thenReturn(milestoneList);
        managerSpy.getMilestone();
    }

    @Test
    public void capitalImproveReasonistTest() {
        when(capitalImproveReasonDao.findAll()).thenReturn(capitalImproveReasonList);
        managerSpy.getCapitalImproveReason();
    }

    @Test
    public void projectTypeCRUDTest() {
        when(projectTypeDao.findById(projectType.getId())).thenReturn(projectType);
        managerSpy.getProjectTypeById(projectType.getId());

        when(projectTypeDao.findByTypeIgnoreCase(projectType.type)).thenReturn(projectType);
        managerSpy.getProjectTypeByType(projectType.type);

        when(projectTypeDao.insert(projectType)).thenReturn(projectType);
        managerSpy.createProjectType(projectType);
        verify(projectTypeDao).insert(projectType);

        managerSpy.updateProjectType(projectType);
        verify(projectTypeDao).update(projectType);

        managerSpy.deleteProjectType(projectType.getId());
    }

    @Test
    public void projectCodeCRUDTest() {
        when(projectCodeDao.findById(projectCode.getId())).thenReturn(projectCode);
        managerSpy.getProjectCodeById(projectCode.getId());

        when(projectCodeDao.findByCodeIgnoreCase(projectCode.code)).thenReturn(projectCode);
        managerSpy.getProjectCodeByCode(projectCode.code);

        when(projectCodeDao.insert(projectCode)).thenReturn(projectCode);
        managerSpy.createProjectCode(projectCode);
        verify(projectCodeDao).insert(projectCode);

        managerSpy.updateProjectCode(projectCode);
        verify(projectCodeDao).update(projectCode);

        managerSpy.deleteProjectCode(projectCode.getId());
    }

    @Test
    public void milestoneCRUDTest() {
        when(milestoneDao.findById(milestone.getId())).thenReturn(milestone);
        managerSpy.getMilestoneById(milestone.getId());

        when(milestoneDao.findByCodeIgnoreCase(milestone.code)).thenReturn(milestone);
        managerSpy.getMilestoneByCode(milestone.code);

        when(milestoneDao.insert(milestone)).thenReturn(milestone);
        managerSpy.createProjectMilestone(milestone);
        verify(milestoneDao).insert(milestone);

        managerSpy.updateProjectMilestone(milestone);
        verify(milestoneDao).update(milestone);

        managerSpy.deleteProjectMilestone(milestone.getId());
    }

    @Test
    public void capitalImproveReasonCRUDTest() {
        when(capitalImproveReasonDao.findById(capitalImproveReason.getId())).thenReturn(capitalImproveReason);
        managerSpy.getCapitalImproveReasonById(capitalImproveReason.getId());

        when(capitalImproveReasonDao.findByCodeIgnoreCase(capitalImproveReason.code)).thenReturn(capitalImproveReason);
        managerSpy.getCapitalImproveReasonByCode(capitalImproveReason.code);

        when(capitalImproveReasonDao.insert(capitalImproveReason)).thenReturn(capitalImproveReason);
        managerSpy.createCapitalImprovementReason(capitalImproveReason);
        verify(capitalImproveReasonDao).insert(capitalImproveReason);

        managerSpy.updateCapitalImprovementReason(capitalImproveReason);
        verify(capitalImproveReasonDao).update(capitalImproveReason);

        managerSpy.deleteCapitalImprovementReason(capitalImproveReason.getId());
    }

    private void getCurrentUser(boolean setNullId) {
        String pkiDn = "ProjectLookupManagerTest";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = currentUserFullName;
        if (setNullId) {
            currentUserBtRef.id = null;
        } else {
            currentUserBtRef.id = currentUserId;
        }
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.currentOrgId = currentUserCurrentOrgId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

    }
}
