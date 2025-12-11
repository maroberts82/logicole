package logicole.servers.slep.business.project;

import static org.mockito.Mockito.*;

import com.mongodb.MongoException;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.slep.*;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.logging.ILogger;
import logicole.common.servers.business.RequestData;
import logicole.servers.slep.business.LotNumberManager;
import logicole.servers.slep.business.SlepUserManager;
import logicole.servers.slep.dao.ProjectDao;
import logicole.servers.slep.dao.ProjectStatusDao;
import logicole.servers.slep.utils.ErrMsgStr;
import org.junit.*;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class ProjectManagerTest {
	@InjectMocks private ProjectManager manager;
	
	@Mock private ProjectDao projectDao;
	@Mock private ProjectStatusDao projectStatusDao;
	@Mock private LotNumberManager lotManager;
	@Mock private SlepUserManager userManager;
	@Mock private CurrentUserBT currentUserBT; 
	@Mock private RequestData requestData;
	@Mock private ILogger logger;
	
	@Rule public final ExpectedException expectedException = ExpectedException.none();
	
	private final static String EXAMPLE_PROJ_ID = "2018-01";
	
	private final static ProjectStatus INITIATED_STATUS = new ProjectStatus(
			ProjectManager.PROJECT_STATUS_INITIATED, "Initiated");
	private final static ProjectStatus COMPLETED_STATUS = new ProjectStatus(
			ProjectManager.PROJECT_STATUS_COMPLETED, "Completed Testing");
	
	private final static SlepLotStatus TESTING_STATUS = new SlepLotStatus();
	private final static SlepLotStatus EXTENDED_STATUS = new SlepLotStatus();
	
	private final static LotNumberIdentifier[] EXAMPLE_LOT_IDENTIFIERS =
		new LotNumberIdentifier[] {
				new LotNumberIdentifier("6505-01-554-4282", "F952"),
				new LotNumberIdentifier("6505-01-480-2501", "060872"),
				new LotNumberIdentifier("6505-01-505-3476", "47560LL")
		};
	private final static String[] EXAMPLE_OBJ_IDS = new String[] {
			"5b86dd44ae9cef5467b74f4a",
			"5b88094aae9cef5467b74f4b",
			"5b88095fae9cef5467b74f4c"
	};
	
	@Before   
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
		
		TESTING_STATUS.statusCode = 3;
		TESTING_STATUS.statusDescription = "TESTING";
		TESTING_STATUS.isFdaStatus = true;
		
		EXTENDED_STATUS.statusCode = 4;
		EXTENDED_STATUS.statusDescription = "TESTED - EXTENDED";
		EXTENDED_STATUS.isFdaStatus = true;
	}   

	@Test
	public void testGetProjectList() {
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		List<SlepProject> result = manager.getProjectList(filter, false, true);
		
		Assert.assertNotNull(result);
		verify(projectDao).getProjectsWithFilter(filter);
	}
	
	@Test
	public void testGetProjectListIncludeAction() throws ApplicationException {
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		List<SlepProject> projects = new ArrayList<>();
		SlepLotStatus status = new SlepLotStatus();
		status.statusDescription = TESTING_STATUS.statusDescription;
		
		List<SlepProject> projectList = new ArrayList<>();
		SlepProject projectInfo  = new SlepProject();
		projectInfo.projectStatusRef = new ProjectStatus();
		projectInfo.projectStatusRef.statusDescription = INITIATED_STATUS.statusDescription;

		List<ProjectLotNumber> lotList = new ArrayList<>();
		ProjectLotNumber lot = new ProjectLotNumber();
		lot.fdaDecision = TESTING_STATUS.statusDescription;
		lotList.add(lot);

		projectInfo.slepLotNumbers = lotList;
		projectList.add(projectInfo);
		projectInfo  = new SlepProject();
		projectInfo.projectStatusRef = new ProjectStatus();
		projectInfo.projectStatusRef.statusDescription = COMPLETED_STATUS.statusDescription;
		projectList.add(projectInfo);
		when(projectDao.getProjectsWithFilter(filter)).thenReturn(projects);
		
		mockGetProjectStatusList();
		
		List<SlepProject> result = manager.getProjectList(filter, true, true);
		
		Assert.assertNotNull(result);
		verify(projectDao).getProjectsWithFilter(filter);
	}
	
	@Test
	public void testGetProjectDOList() {
		List<SlepProject> projects = new ArrayList<>();
		when(projectDao.getProjects()).thenReturn(projects);
		
		List<SlepProject> result = manager.getProjectDOList(null);
		
		Assert.assertNotNull(result);
		verify(projectDao).getProjects();
	}
	
	@Test
	public void testGetProjectDOListWithFilter() {
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		List<SlepProject> projects = new ArrayList<>();
		
		when(projectDao.getProjectsWithFilter(filter)).thenReturn(projects);
		List<SlepProject> result = manager.getProjectDOList(filter);
		
		Assert.assertNotNull(result);
		verify(projectDao).getProjectsWithFilter(filter);
	}
	
	@Test
	public void testGetProjectDetails() {
		SlepProject project = getCompletableProject();
		List<SlepLotNumber> lotNums = new ArrayList<>();
		SlepLotNumber lot = new SlepLotNumber();
		lot.setId(EXAMPLE_OBJ_IDS[0]);
		lotNums.add(lot);

		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(lotManager.getLotNumberListByIds(anyList())).thenReturn(lotNums);
		
		SlepProject result = manager.getProjectDetails(EXAMPLE_PROJ_ID, null);
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetProjectDetailsNoLotNumbers() {
		SlepProject project = getCompletableProject();
		List<SlepLotNumber> lotNums = new ArrayList<>();
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(lotManager.getLotNumberListByIds(anyList())).thenReturn(lotNums);
		
		SlepProject result = manager.getProjectDetails(EXAMPLE_PROJ_ID, null);
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testGetAddableLotNumbers() {
		List<SlepLotNumber> lots = new ArrayList<>();
		
		when(lotManager.getLotNumbersNotInProject(anyList())).thenReturn(lots);
		
		List<SlepLotNumber> result = manager.getAddableLotNumbers();
		
		Assert.assertNotNull(result);
	}
	
	@Test
	public void testAddProject() throws ApplicationException {
		SlepProject projectInfo = getEditProjectInput();
		SlepProject project = mock(SlepProject.class);
		
		Date now = new Date();
		List<SlepLotNumber> lots = new ArrayList<>();
		
		addLots(projectInfo, lots, now);
		
		when(lotManager.getStatusFromCd(TESTING_STATUS.statusCode))
			.thenReturn(TESTING_STATUS);
		when(projectDao.getProjectByProjectId(any())).thenReturn(null);
		when(lotManager.getLotNumbersNotInProject(any())).thenReturn(lots);
		when(projectDao.addProject(any())).thenReturn(project);
		when(lotManager.updateLotNumbersWithProject(any(), any())).thenReturn(0);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		mockGetProjectStatusList();
		
		manager.addProject(projectInfo);
		
		List<String> lotIds = new ArrayList<>();
		for (int idx=0; idx<projectInfo.slepLotNumbers.size(); idx++) {
			lotIds.add(EXAMPLE_OBJ_IDS[idx]);
		}
		verify(lotManager).updateLotNumbersWithProject(lotIds, projectInfo.projectId);
	}
	
	@Test
	public void testAddProjectThatAlreadyExists() throws ValidationException {
		SlepProject projectInfo = new SlepProject();
		projectInfo.projectId = EXAMPLE_PROJ_ID;
		projectInfo.startDate = new Date();
		projectInfo.slepLotNumbers = new ArrayList<>(1);
		ProjectLotNumber projectLot = new ProjectLotNumber();
		projectLot.lotNumberInfo = new SlepLotNumber();
		projectLot.lotNumberInfo.slepCatalogRef = new SlepCatalogRef();
		projectLot.lotNumberInfo.slepCatalogRef.nsn = "12345-1234-12";
		projectLot.lotNumberInfo.lotNum = "1111";
		projectInfo.slepLotNumbers.add(projectLot);
		
		SlepProject project = new SlepProject();
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.STR_ERR_ENTITY_ALREADY_EXIST);
		manager.addProject(projectInfo);
	}
	
	@Test
	public void testMarkProjectComplete() throws ApplicationException {
		SlepProject projectInfo = getEditProjectInput();
		projectInfo.projectStatusRef.statusDescription = COMPLETED_STATUS.statusDescription;
		
		SlepProject project = getCompletableProject(projectInfo);
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		mockGetProjectStatusList();
		
		manager.editProject(projectInfo);
		
		verify(lotManager).moveProjectIdFromCurrentToPrevious( project.projectId );
	}
	
	@Test
	public void testEditProjectNotExistant() throws ValidationException {
		SlepProject projectInfo = getEditProjectInput();
		when(projectDao.getProjectByProjectId(any())).thenReturn(null);
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
		manager.editProject(projectInfo);
	}
	
	@Test
	public void testProjectNotEditable() throws ValidationException {
		SlepProject projectInfo = getEditProjectInput();
		SlepProject project = new SlepProject();
		project.projectStatusRef = COMPLETED_STATUS;
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.ERR_PROJECT_NOT_EDITABLE);
		manager.editProject(projectInfo);
	}
	
	@Test
	public void testMarkUnreadyProjectComplete() throws ApplicationException {
		SlepProject projectInfo = getEditProjectInput();
		projectInfo.projectStatusRef.statusDescription = COMPLETED_STATUS.statusDescription;
		
		SlepProject project = new SlepProject();
		project.projectStatusRef = INITIATED_STATUS;
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		mockGetProjectStatusList();
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.ERR_PROJECT_NOT_COMPLETABLE);
		manager.editProject(projectInfo);
	}
	
	@Test
	public void testMarkProjectWithUnverifiedLotsComplete() throws ApplicationException {
		SlepProject projectInfo = getEditProjectInput();
		projectInfo.projectStatusRef.statusDescription = COMPLETED_STATUS.statusDescription;
		
		SlepProject project = getCompletableProject(projectInfo);
		project.addLotNumber(new ProjectLotNumber());

		CurrentUserBtRef userRef = new CurrentUserBtRef();
		userRef.id = "";
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		mockGetProjectStatusList();
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.ERR_PROJECT_LOTS_NOT_VERIFIED);
		manager.editProject(projectInfo);
	}
	
	@Test
	public void testMarkProjectCompleteRollbackRequired() throws ApplicationException {
		SlepProject projectInfo = getEditProjectInput();
		projectInfo.projectStatusRef.statusDescription = COMPLETED_STATUS.statusDescription;
		SlepProject project = getCompletableProject();
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(lotManager.moveProjectIdFromCurrentToPrevious(any())).thenThrow(new MongoException("Msg"));
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		mockGetProjectStatusList();
		
		try {
			manager.editProject(projectInfo);
		} catch (MongoException e) {
			
		}
		
		verify(projectDao).update(project);
	}
	
	@Test
	public void testEditProject() throws ApplicationException {
		Date now = new Date();
		
		SlepProject project = getCompletableProjectWithoutLots();
		int idx = 0;
		ProjectLotNumber lot = getProjectLotNumberDO(EXAMPLE_LOT_IDENTIFIERS[idx]);
		lot.id = EXAMPLE_OBJ_IDS[idx];
		lot.fdaDecision = TESTING_STATUS.statusDescription;
		lot.fdaDecisionDate = now;
		lot.newExpirationDate = now;
		lot.verifiedDate = now;
		LotStatus status = new LotStatus();
		status.statusDescription = TESTING_STATUS.statusDescription;
		lot.fdaLotStatusRef = status;
		project.addLotNumber(lot);
		lot = getProjectLotNumberDO(EXAMPLE_LOT_IDENTIFIERS[idx+=2]);
		lot.id = EXAMPLE_OBJ_IDS[idx];
		project.addLotNumber(lot);
		
		//project as it already exists
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		
		idx=0;
		List<SlepLotNumber> lots = new ArrayList<>();
		SlepProject projectInfo = getEditProjectInput();
		addLots(projectInfo, lots, now);
		
		mockCallsForEditProject(lots);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		manager.editProject(projectInfo);
		
		ArrayList<String> updatedIds = new ArrayList<>();
		updatedIds.add(EXAMPLE_OBJ_IDS[1]);
		ArrayList<String> removedIds = new ArrayList<>();
		removedIds.add(EXAMPLE_OBJ_IDS[2]);
		
		verify(projectDao).editProject(any());
		verify(lotManager).removeProjectFromLotNumbers(removedIds);
		verify(lotManager).updateLotNumbersWithProject(updatedIds, projectInfo.projectId);
	}
	
	@Test
	public void testEditProjectNoExistingLots() throws ApplicationException {
		Date now = new Date();
		
		//project as it already exists
		when(projectDao.getProjectByProjectId(any()))
			.thenReturn( getCompletableProjectWithoutLots() );
		
		List<SlepLotNumber> lots = new ArrayList<>();
		SlepProject projectInfo = getEditProjectInput();
		addLots(projectInfo, lots, now);
		
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		mockCallsForEditProject(lots);
		
		manager.editProject(projectInfo);
		
		verify(projectDao).editProject(any());
		verify(lotManager).updateLotNumbersWithProject(any(), any());
	}
	
	@Test
	public void testEditProjectWithInvalidLots() throws ValidationException {
		SlepProject projectInfo = getEditProjectInput();
		SlepProject project = getCompletableProjectWithoutLots();
		
		//project as it already exists
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		manager.editProject(projectInfo);
	}
	
	@Test
	public void testVerifyProjectNotExist() throws ValidationException {
		SlepProject projectInfo = new SlepProject();
		projectInfo.projectId = EXAMPLE_PROJ_ID;
		projectInfo.slepLotNumbers = new ArrayList<>(1);
		projectInfo.slepLotNumbers.add(null);
		when(projectDao.getProjectByProjectId(any())).thenReturn(null);
		
		expectedException.expect(ValidationException.class);
		expectedException.expectMessage(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
		manager.verifyProject(projectInfo);
	}
	
	@Test
	public void testVerifyProject() throws ValidationException {
		SlepProject projectInfo = getVerifyProjectInput();
		SlepProject project = getProjectToVerify();
		
		List<SlepLotNumber> lots = new ArrayList<>();
		
		addLots(projectInfo, lots, new Date());
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(lotManager.getLotNumberListByIds(any())).thenReturn(lots);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		manager.verifyProject(projectInfo);
		verify(lotManager, times(lots.size())).editLotNumber(any(SlepLotNumber.class));
	}
	
	@Test
	public void testVerifyProjectRollbackRequired() throws ValidationException {
		SlepProject projectInfo = getVerifyProjectInput();
		ProjectLotNumber lot = new ProjectLotNumber();
		lot.lotNumberInfo = new SlepLotNumber();
		lot.lotNumberInfo.slepCatalogRef = new SlepCatalogRef();
		lot.lotNumberInfo.slepCatalogRef.nsn = EXAMPLE_LOT_IDENTIFIERS[1].getNsn();
		lot.lotNumberInfo.lotNum = EXAMPLE_LOT_IDENTIFIERS[1].getLotNum();
		projectInfo.slepLotNumbers.add(lot);
		
		SlepProject project = getProjectToVerify();
		Date now = new Date();
		for (int idx=0; idx<2; idx++) {
			ProjectLotNumber projectLot = new ProjectLotNumber();
			projectLot.id = EXAMPLE_OBJ_IDS[idx];
			projectLot.nsn = EXAMPLE_LOT_IDENTIFIERS[idx].getNsn();
			projectLot.lotNum = EXAMPLE_LOT_IDENTIFIERS[idx].getLotNum();
			LotStatus status = new LotStatus();
			status.statusCode = EXTENDED_STATUS.statusCode;
			status.statusDescription = EXTENDED_STATUS.statusDescription;
			projectLot.fdaLotStatusRef = status;
			projectLot.fdaDecision = status.statusDescription;
			projectLot.fdaDecisionDate = now;
			projectLot.newExpirationDate = now;
			project.addLotNumber(projectLot);
		}
		
		List<SlepLotNumber> lotList = new ArrayList<>();
		for (ProjectLotNumber projectLot : project.slepLotNumbers) {
			SlepLotNumber lotNumber = new SlepLotNumber();
			lotNumber.setId(projectLot.id);
			SlepCatalogRef catalogRef = new SlepCatalogRef();
			catalogRef.nsn = projectLot.nsn;
			lotNumber.slepCatalogRef = catalogRef;
			lotNumber.lotNum = projectLot.lotNum;
			lotNumber.currentExpDate = now;
			lotList.add(lotNumber);
		}
		
		when(projectDao.getProjectByProjectId(any())).thenReturn(project);
		when(lotManager.getLotNumberListByIds(any())).thenReturn(lotList);
		when(requestData.hasCurrentUserRef()).thenReturn(true);
		when(requestData.getCurrentUserRef()).thenReturn(new CurrentUserBtRef());
		
		Mockito.doNothing().doThrow(new MongoException("Msg"))
			.when(lotManager).editLotNumber(any(SlepLotNumber.class));
		
		try {
			manager.verifyProject(projectInfo);
		} catch (MongoException e) {
			
		}
		//first for edit, second for rollback
		verify(projectDao, times(2)).editProject(any());
		//for update of first lot and failure on second
		verify(lotManager, times(2)).editLotNumber(any(SlepLotNumber.class));
		//for rollback of first lot
		verify(lotManager, times(1)).updateLotNumber(any());
	}
	
	@Test
	public void testGetProjectStatusList() {
		List<SlepProjectStatus> statuses = new ArrayList<>();
		when(projectStatusDao.getProjectStatuses()).thenReturn(statuses);
		
		Assert.assertNotNull( manager.getProjectStatusList() );
	}
	
	
	private SlepProject getVerifyProjectInput() {
		SlepProject project = new SlepProject();
		project.projectId = EXAMPLE_PROJ_ID;
		project.slepLotNumbers = new ArrayList<>();
		
		project.slepLotNumbers.add( getProjectLotNumber(EXAMPLE_LOT_IDENTIFIERS[0]) );
		
		return project;
	}
	
	private SlepProject getProjectToVerify() {
		SlepProject project = getCompletableProjectWithoutLots();
		
		Date now = new Date();
		ProjectLotNumber lot = getProjectLotNumberDO(EXAMPLE_LOT_IDENTIFIERS[0]);
		lot.id = EXAMPLE_OBJ_IDS[0];
		lot.fdaDecision = TESTING_STATUS.statusDescription;
		lot.fdaDecisionDate = now;
		lot.newExpirationDate = now;
		lot.verifiedDate = now;
		LotStatus status = new LotStatus();
		status.statusDescription = EXTENDED_STATUS.statusDescription;
		status.statusCode = EXTENDED_STATUS.statusCode;
		lot.fdaLotStatusRef = status;
		project.addLotNumber(lot);
		
		return project;
	}
	
	private SlepProject getEditProjectInput() {
		SlepProject project = getVerifyProjectInput();
		project.startDate = new Date();

		ProjectLotNumber lot = getProjectLotNumber(EXAMPLE_LOT_IDENTIFIERS[1]);
		lot.fdaLotStatusRef = new LotStatus();
		project.slepLotNumbers.add(lot);

		project.projectStatusRef = new ProjectStatus();
		
		return project;
	}
	
	private ProjectLotNumber getProjectLotNumber(LotNumberIdentifier lotIdentifier) {
		SlepLotNumber lotInfo = new SlepLotNumber();
		lotInfo.slepCatalogRef = new SlepCatalogRef();
		lotInfo.slepCatalogRef.nsn = lotIdentifier.getNsn();
		lotInfo.lotNum = lotIdentifier.getLotNum();
		lotInfo.lotStatusRef = new LotStatus();

		ProjectLotNumber lot = new ProjectLotNumber();
		lot.lotNumberInfo = lotInfo;
		lot.fdaLotStatusRef = new LotStatus();

		return lot;
	}
	
	private SlepLotNumber getSlepLotNumberDO(String nsn, String lotNum) {
		SlepCatalogRef catalog = new SlepCatalogRef();
		catalog.nsn =nsn;
		
		SlepLotNumber lotNumber = new SlepLotNumber();
		lotNumber.slepCatalogRef = catalog;
		lotNumber.lotNum = lotNum;
		
		return lotNumber;
	}
	
	private ProjectLotNumber getProjectLotNumberDO(LotNumberIdentifier lotIdentifier) {
		ProjectLotNumber lot = new ProjectLotNumber();
		lot.nsn = lotIdentifier.getNsn();
		lot.lotNum = lotIdentifier.getLotNum();
		
		return lot;
	}
	
	private void mockGetProjectStatusList() throws ApplicationException {
		SlepProjectStatus initiated = new SlepProjectStatus();
		initiated.statusCode = INITIATED_STATUS.statusCode;
		initiated.statusDescription = INITIATED_STATUS.statusDescription;
		
		SlepProjectStatus completed = new SlepProjectStatus();
		completed.statusCode = COMPLETED_STATUS.statusCode;
		completed.statusDescription = COMPLETED_STATUS.statusDescription;
		
		List<SlepProjectStatus> statuses = new ArrayList<>();
		statuses.add(initiated);
		statuses.add(completed);
		
		when(projectStatusDao.getProjectStatuses()).thenReturn(statuses);
		
		manager.start();
	}
	
	private SlepProject getCompletableProject() {
		return getCompletableProject(null);
	}
	
	private SlepProject getCompletableProject(SlepProject editInput) {
		SlepProject project = getCompletableProjectWithoutLots();
		
		if (editInput==null) {
			ProjectLotNumber lot = new ProjectLotNumber();
			lot.id = EXAMPLE_OBJ_IDS[0];
			lot.verifiedDate = new Date();
			lot.fdaLotStatusRef = new LotStatus();
			project.addLotNumber(lot);
			
			return project;
		}
		
		for (int idx=0; idx<editInput.slepLotNumbers.size(); idx++) {
			ProjectLotNumber lot = new ProjectLotNumber();
			lot.id = EXAMPLE_OBJ_IDS[idx];
			lot.verifiedDate = new Date();
			lot.fdaLotStatusRef = new LotStatus();
			
			SlepLotNumber lotInfo = editInput.slepLotNumbers.get(idx).lotNumberInfo;
			lot.lotNumberInfo =  getSlepLotNumberDO(lotInfo.slepCatalogRef.nsn, lotInfo.lotNum);
			
			project.addLotNumber(lot);
		}
		
		return project;
	}
	
	private SlepProject getCompletableProjectWithoutLots() {
		SlepProject project = new SlepProject();
		project.setId(EXAMPLE_OBJ_IDS[0]);
		project.projectStatusRef = INITIATED_STATUS;
		project.projectId = EXAMPLE_PROJ_ID;
		project.endDate = new Date();
		project.estimatedFdaCostAmt = 25_000.00;
		project.finalFdaCostAmt = 25_000.00;
		
		return project;
	}
	
	private void addLots(SlepProject projectInfo, List<SlepLotNumber> lots, Date date) {
	    if (projectInfo.projectStatusRef == null) {
	        projectInfo.projectStatusRef = new ProjectStatus();
	    }

		projectInfo.projectStatusRef.statusDescription = INITIATED_STATUS.statusDescription;
		
		int idx=0;
		for (ProjectLotNumber projLotInfo : projectInfo.slepLotNumbers) {
		    projLotInfo.fdaLotStatusRef = new LotStatus();
			projLotInfo.fdaLotStatusRef.statusDescription = EXTENDED_STATUS.statusDescription;
			projLotInfo.fdaDecision = TESTING_STATUS.statusDescription;
			projLotInfo.fdaDecisionDate = date;
			projLotInfo.newExpirationDate = date;
			
			SlepLotNumber lotNumber = getSlepLotNumberDO(projLotInfo.lotNumberInfo.slepCatalogRef.nsn, projLotInfo.lotNumberInfo.lotNum);
			lotNumber.setId(EXAMPLE_OBJ_IDS[idx++]);
			lotNumber.originalExpDate = new Date(date.getTime() - 365*24*60*60*1000);
			lots.add(lotNumber);
		}
	}
	
	private void mockCallsForEditProject(List<SlepLotNumber> lotList) throws ApplicationException {
		//DO lots matching request object
		when(lotManager.getLotNumberListByLotNumberIdentifiers(anyList())).thenReturn(lotList);
		//addable lots
		when(lotManager.getLotNumbersNotInProject(anyList())).thenReturn(lotList);
		
		when(lotManager.getStatusFromCd(TESTING_STATUS.statusCode)).thenReturn(TESTING_STATUS);
		when(lotManager.getStatusFromTx(TESTING_STATUS.statusDescription)).thenReturn(TESTING_STATUS);
		when(lotManager.getStatusFromTx(EXTENDED_STATUS.statusDescription)).thenReturn(EXTENDED_STATUS);
		mockGetProjectStatusList();
	}
}
