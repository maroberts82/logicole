
package logicole.servers.equipment.business;


import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.equipment.request.Comment;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.process.Review;
import logicole.common.datamodels.equipment.workflow.process.WorkflowLevelProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.equipment.dao.EquipmentRequestDao;
import logicole.servers.equipment.dao.WorkflowDefinitionDao;
import logicole.servers.equipment.dao.WorkflowProcessingDao;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

public class WorkflowProcessingBaseTest {

    static final String DMLSS_STATUS_SEND = "Sending equipment request to DMLSS";

    @Mock
    protected UserProfile user;
    @Mock
    protected CurrentUserBT currentUserBT;
    @Mock
    protected Comment commentDO;
    @Mock
    protected EquipmentRequest equipRequest;
    @Mock
    protected EquipmentRequest equipRequestDO;
    @Mock
    protected EquipmentRequestDao equipRequestDao;
    @Mock
    protected WorkflowBuilderHelper workflowBuilderHelper;
    @Mock
    protected WorkflowProcessing wfProcessing;
    @Mock
    protected Review reviewDO;
    @Mock
    protected WorkflowDefinition wfDefinitionDO;
    @Mock
    protected WorkflowLevelProcessing currentLevelProcessingDO;
    @Mock
    protected ObjectMapper objectMapper;
    @Mock
    protected RequestValidator requestValidator;
    @Mock
    protected WorkflowHistoryManager wfHistoryMgr;
    @Mock
    protected EquipmentRequestManager equipRequestManager;
    @Mock
    protected UserProfile userProfile;
    @Mock
    protected EquipmentRequestNotificationManager nerNotificationMngr;
    @Mock
    protected WorkflowBuilder workflowBuilder;
    @Mock
    protected WorkflowDefinitionDao workflowDefinitionDao;
    @Mock
    protected ILogger logger;
    @Mock
    protected WorkflowProcessingDao workflowProcessingDao;
    @Mock
    protected RequestPrioritizationManager requestPrioritizationManager;

    @InjectMocks
    @Spy
    protected WorkflowProcessingManager wpmSpy;

    @InjectMocks
    @Spy
    protected WorkflowDefinitionManager wfdmSpy;

    public String comment = "comment";
    public Integer currentLevelId = 0;
    public String currentLevelName = "currentLevelName";
    public String currentNodeId = "currentNodeId";
    public String firstName = "FirstName";
    public String lastName = "LastName";
    public String fullName = firstName + " " + lastName;
    public String processComment = "processComment";
    public String requestId = "requestId";
    public String reviewDisplayName = "reviewDisplayName";
    public String reviewRole = "reviewRole";
    public String reviewStatus = "reviewStatus";
    public String workflow = "workflow";
    public String apiId = "apiId";
    public String catalogID = "cid";
    public String catalogName = "cn";
    public String deviceCode = "dc";
    public String id = "id";
    public String levelID = "lid";
    public Integer levelIdInt = 1;
    public String serviceName = "sn";
    public String totalCost = "1";


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

}