package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.FileData;
import logicole.common.datamodels.equipment.request.RequestInformation;
import logicole.common.datamodels.equipment.request.Submitter;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.equipment.dao.*;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

public class EquipmentRequestManagerBaseTest {

    @Mock
    protected ILogger logger;

    @Mock
    protected DeviceDao deviceDao;
    @Mock
    protected FileData fileData;
    @Mock
    protected EquipmentRecordManager equipmentRecordManager;
    @Mock
    protected EquipmentRequestDao equipmentRequestDao;
    @Mock
    protected EquipmentTraineeTypeDao equipmentTraineeTypeDao;
    @Mock
    protected TraineeLocationTypeDao traineeLocationTypeDao;
    @Mock
    protected SiteNerCustomerDao siteNerCustomerDao;
    @Mock
    protected EquipmentManufacturerDao equipmentManufacturerDao;
    @Mock
    protected EquipmentMountingTypeDao equipmentMountingTypeDao;
    @Mock
    protected EquipmentOptionCategoryDao equipmentOptionCategoryDao;
    @Mock
    protected EquipmentRequestFilterManager equipmentRequestFilterManager;
    @Mock
    protected EquipmentRequestReasonDao equipmentRequestReasonDao;
    @Mock
    protected WorkflowProcessingManager wfpMgr;
    @Mock
    protected ObjectMapper objectMapper;
    @Mock
    protected EquipmentRequestTypeDao equipmentRequestTypeDao;
    @Mock
    protected CriticalCodeDao criticalCodeDao;
    @Mock
    protected LiteratureTypeDao literatureTypeDao;
    @Mock
    protected EquipmentRequest equipmentRequest;
    @Mock
    protected RequestInformation requestInformation;
    @Mock
    protected Submitter submitter;
    @Mock
    protected WorkflowProcessing wfProcessing;
    @Mock
    protected CurrentUserBtRef currentUserBtRef;

    @InjectMocks
    protected EquipmentRequestManager emm;

    @InjectMocks
    @Spy
    protected EquipmentRequestFilterManager mgrSpy;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        requestInformation.submitter = submitter;
        equipmentRequest.requestInformation = requestInformation;
    }
}
