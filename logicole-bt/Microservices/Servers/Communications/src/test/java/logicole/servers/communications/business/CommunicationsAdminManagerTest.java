package logicole.servers.communications.business;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.communications.dao.ImageDataCommunicationsDao;
import logicole.servers.communications.dao.ProcessCodeCommunicationsDao;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsAdminManagerTest {

    @Mock
    private ProcessCodeCommunicationsDao processCodeCommunicationsDao;
    @Mock
    private ProcessCode processCode;
    @Mock
    private ImageDataCommunicationsDao imageDataCommunicationsDao;
    @Mock
    private ImageData imageData;
    @Mock
    private ObjectMapper objectMapper;

    @Spy
    @InjectMocks
    private CommunicationsAdminManager communicationsAdminManagerSpy;

    @BeforeClass
    public static void beforeClass() {
    }

    @AfterClass
    public static void afterClass() {
    }

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @After
    public void after() {
    }

    @Test
    public void getProcessCodeListTest() {
        List<ProcessCode> processCodes = new ArrayList<>();
        processCodes.add(new ProcessCode());

        when(processCodeCommunicationsDao.getProcessCodeList()).thenReturn(processCodes);
        processCodes = communicationsAdminManagerSpy.getProcessCodeList();

        Assert.assertTrue(!processCodes.isEmpty());
    }

    @Test
    public void getProcessCodeListByProcessCodeTest() {
        List<ProcessCode> processCodes = new ArrayList<>();
        processCodes.add(new ProcessCode());

        when(processCodeCommunicationsDao.getProcessCodeListByProcessCode("FMTFAIL")).thenReturn(processCodes);
        processCodes = communicationsAdminManagerSpy.getProcessCodeListByProcessCode("FMTFAIL");

        Assert.assertTrue(!processCodes.isEmpty());
    }

    @Test
    public void getProcessCodeByProcessCodeTest() {
        ProcessCode processCode = new ProcessCode();

        when(processCodeCommunicationsDao.getProcessCodeByProcessCode("FMTFAIL")).thenReturn(processCode);
        processCode = communicationsAdminManagerSpy.getProcessCodeByProcessCode("FMTFAIL");

        Assert.assertTrue(processCode != null);
    }

    @Test
    public void getProcessCodeByIdTest() {
        ProcessCode processCode = new ProcessCode();

        when(processCodeCommunicationsDao.getProcessCodeByProcessCode("5aeb07254a15c268cd14a884")).thenReturn(processCode);
        processCode = communicationsAdminManagerSpy.getProcessCodeByProcessCode("5aeb07254a15c268cd14a884");

        Assert.assertTrue(processCode != null);
    }

    @Test
    public void getImageDataByIdTest() {
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");

        when(imageDataCommunicationsDao.getImageDataById("5b86875231a75b357093075b")).thenReturn(imageData);

        communicationsAdminManagerSpy.getImageDataById("5b86875231a75b357093075b");

        verify(communicationsAdminManagerSpy).getImageDataById(anyString());
        verify(imageDataCommunicationsDao).getImageDataById(anyString());
    }

    @Test
    public void getImageDataByResponseUuidTest() {
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";

        when(imageDataCommunicationsDao.getImageDataByResponseUuid("5293fb29-bc78-4694-aaf3-767084d7c9ba")).thenReturn(imageData);

        communicationsAdminManagerSpy.getImageDataByResponseUuid("5293fb29-bc78-4694-aaf3-767084d7c9ba");

        verify(communicationsAdminManagerSpy).getImageDataByResponseUuid(anyString());
        verify(imageDataCommunicationsDao).getImageDataByResponseUuid(anyString());
    }

    @Test
    public void saveInsertImageDataTest() {
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";

        when(imageDataCommunicationsDao.insert(imageData)).thenReturn(imageData);

        communicationsAdminManagerSpy.saveImageData(imageData);

        verify(communicationsAdminManagerSpy).saveImageData(imageData);
        verify(imageDataCommunicationsDao, times(0)).update(imageData);
        verify(imageDataCommunicationsDao, times(1)).insert(imageData);
    }

    @Test
    public void saveUpdateImageDataTest() {
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");

        communicationsAdminManagerSpy.saveImageData(imageData);

        verify(communicationsAdminManagerSpy).saveImageData(imageData);
        verify(imageDataCommunicationsDao, times(0)).update(imageData);
        verify(imageDataCommunicationsDao, times(1)).insert(imageData);
    }

    @Test
    public void getImageDataListNullsTest() {
        List<ImageData> imageDataList = new ArrayList<>();
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";
        imageData.subtype = ERequestSubtype.CMMS_WORKORDER;
        imageData.type = ERequestType.CMMS;

        imageDataList.add(imageData);

        when(imageDataCommunicationsDao.getImageDataList(null, null, null, null, null)).thenReturn(imageDataList);

        List<ImageData> imageDataList1 = communicationsAdminManagerSpy.getImageDataList(null, null, null, null, null);

        verify(communicationsAdminManagerSpy).getImageDataList(null, null, null, null, null);
        verify(imageDataCommunicationsDao).getImageDataList(null, null, null, null, null);
        Assert.assertTrue(!imageDataList1.isEmpty());
    }

    @Test
    public void getImageDataListTypeTest() {
        List<ImageData> imageDataList = new ArrayList<>();
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";
        imageData.subtype = ERequestSubtype.CMMS_WORKORDER;
        imageData.type = ERequestType.CMMS;

        imageDataList.add(imageData);

        when(imageDataCommunicationsDao.getImageDataList(null, null, "CMMS", null, null)).thenReturn(imageDataList);

        List<ImageData> imageDataList1 = communicationsAdminManagerSpy.getImageDataList(null, null, "CMMS", null, null);

        verify(communicationsAdminManagerSpy).getImageDataList(null, null, "CMMS", null, null);
        verify(imageDataCommunicationsDao).getImageDataList(null, null, "CMMS", null, null);
        Assert.assertTrue(!imageDataList1.isEmpty());
    }

    @Test
    public void getImageDataListSubtypeTest() {
        List<ImageData> imageDataList = new ArrayList<>();
        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";
        imageData.subtype = ERequestSubtype.CMMS_WORKORDER;
        imageData.type = ERequestType.CMMS;

        imageDataList.add(imageData);

        when(imageDataCommunicationsDao.getImageDataList(null, null, "CMMS", "CMMS_WORKORDER", null)).thenReturn(imageDataList);

        List<ImageData> imageDataList1 = communicationsAdminManagerSpy.getImageDataList(null, null, "CMMS", "CMMS_WORKORDER", null);

        verify(communicationsAdminManagerSpy).getImageDataList(null, null, "CMMS", "CMMS_WORKORDER", null);
        verify(imageDataCommunicationsDao).getImageDataList(null, null, "CMMS", "CMMS_WORKORDER", null);
        Assert.assertTrue(!imageDataList1.isEmpty());
    }
}
