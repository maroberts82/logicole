package logicole.servers.abi.business;

import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ABiFileManagerTest {

    @Mock
    private ILogger logger;
    @Mock
    private JSONUtil jsonUtil;

    @Mock
    private RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    private BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    private ConfigurationDao configurationDao;
    @Mock
    private SearchHelper searchHelper;

    @Mock
    private AbiTaskHistoryManager aBiTaskHistoryManager;
    @Mock
    private ABiConfigurationManager abiConfigurationManager;
    @Mock
    private TabSeparatedValueToJsonConverter tabSeparatedValueToJsonConverter;
    @Mock
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Mock
    private AbiStagingManager abiStagingManager;
    @Mock
    private WordSubstitutionDao wordSubstitutionDao;

    @Mock
    Configuration configuration;

    String logMessage;
    String prefix;
    String extension;

    @InjectMocks
    private ABiFileManager mgr;

    @Before
    public void before() {
        setup();
    }

    private void setup() {

        logMessage = "This is a test log message";
        prefix = "thisisafilename";
        extension = ".ext";
        CurrentUserBtRef currentUserRef = new CurrentUserBtRef();
        currentUserRef.pkiDn = "pkiDN";
        currentUserRef.id = "100";
        currentUserRef.currentOrgId = "org";
        currentUserRef.fullName = "Spanky Q. McFardle";
        when(requestData.getCurrentUserRef()).thenReturn(currentUserRef);
    }

    @Test
    public void testConvertItemResearchTsvToJson() {
        boolean exceptionThrown = false;
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.argumentList = new ArrayList<>();
        requestRecord.argumentList.add("spanky.mcfardle.txt");
        boolean changeToProperCase = true;
        String tempFileName = "foo.txt.tmp";
        String uploadedFilename = "foo.txt";
        try {
            safeDelete(tempFileName);
            Files.createFile(Paths.get(tempFileName));
            mgr.convertItemResearchTsvToJson(uploadedFilename, tempFileName, changeToProperCase);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
            exceptionThrown = true;
        } finally {
            safeDelete(tempFileName);
        }
        Assert.assertFalse(exceptionThrown);

    }

    @Test
    public void testConvertTsvToJson() {
        boolean exceptionThrown = false;
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.argumentList = new ArrayList<>();
        requestRecord.argumentList.add("spanky.mcfardle.txt");
        boolean changeToProperCase = true;
        String tempFileName = "foo.txt.tmp";
        String uploadedFilename = "foo.txt";
        try {
            safeDelete(tempFileName);
            Files.createFile(Paths.get(tempFileName));
            mgr.convertTsvToJson(uploadedFilename, tempFileName, changeToProperCase);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
            exceptionThrown = true;
        } finally {
            safeDelete(tempFileName);
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testConvertGhxTsvToJson() {
        boolean exceptionThrown = false;
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.argumentList = new ArrayList<>();
        requestRecord.argumentList.add("spanky.mcfardle.txt");
        boolean changeToProperCase = true;
        try {
            mgr.convertGhxTsvToJson(requestRecord, changeToProperCase);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
            exceptionThrown = true;
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testLogUploadMessage() throws ObjectNotFoundException {
        mgr.logUploadMessage(logMessage);
    }

    @Test
    public void testLogUploadError() {
        String message = "foo bar";
        Exception ex = mock(Exception.class);
        mgr.logUploadError(message, ex);
    }

    @Test
    public void testGenerateTempFilename() throws ApplicationException {
        configuration = new Configuration();
        configuration.name = "abiTempDirectory";
        configuration.value = "c:";

        String filename = configuration.value + prefix + extension;

        System.out.println(filename);
        when(abiConfigurationManager.getConfigurationByName("abiTempDirectory")).thenReturn(configuration);
        String result = mgr.generateTempFilename(prefix, extension);
    }

    @Test
    public void testDeleteUploadHistory() {
        mgr.deleteUploadHistory();
    }

    @Test
    public void testDeleteConvertedFile() {
        String tempFileName = "foo.txt.tmp";
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.requestType = StagingRequestType.PROCESS_SCRIPT_PRO_UPLOAD;
        requestRecord.argumentList = new ArrayList<>();
        requestRecord.argumentList.add(tempFileName);
        mgr.deleteConvertedFile(requestRecord);
    }

    @Test
    public void testValidateScriptProUploadFile() {
        boolean exceptionThrown = false;
        String tempFileName = "foo.txt.tmp";
        String uploadedFileName = "foo.txt";
        try {
            safeDelete(tempFileName);
            Files.createFile(Paths.get(tempFileName));
            mgr.validateScriptProUploadFile(uploadedFileName, tempFileName);
        } catch (Exception ex) {
            System.out.print(ex.getMessage());
            ex.printStackTrace();
            exceptionThrown = true;
        } finally {
            safeDelete(tempFileName);
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testProcessDataUploadFile() {
        boolean exceptionThrown = false;
        String tempFileName = "foo.txt.tmp";
        String uploadedFileName = "foo.txt";
        try {
            safeDelete(tempFileName);
            Files.createFile(Paths.get(tempFileName));
            EABiUploadType abiUploadType = EABiUploadType.PACKAGING_WORKSHEET;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);

            abiUploadType = EABiUploadType.STAGING_EDITING_SPREADSHEET;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.ECRI;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.HCPCS_IMPLANT;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.COMMODITY_TYPE;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.GENERIC_ID_UNSPSC_MAP;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.MMC_NSN_MAP;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
            abiUploadType = EABiUploadType.ITEM_RESEARCH;
            mgr.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
        } catch (Exception ex) {
            System.out.print(ex.getMessage());
            ex.printStackTrace();
            exceptionThrown = true;
        } finally {
            safeDelete(tempFileName);
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testConvertJsonToGhxObject() {
        boolean threwException = false;
        try {
            StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
            requestRecord.argumentList = new ArrayList<>();
            requestRecord.argumentList.add("foo");
            mgr.convertJsonToGHXObject(requestRecord);
        } catch (Exception ex) {
            System.out.print(ex.getMessage());
            ex.printStackTrace();
            threwException = true;
        }
        Assert.assertFalse(threwException);

    }

    @Test
    public void testConvertJsonToScriptProObject() {
        boolean threwException = false;
        try {
            StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
            requestRecord.argumentList = new ArrayList<>();
            requestRecord.argumentList.add("foo");
            mgr.convertJsonToScriptProObject(requestRecord);
        } catch (Exception ex) {
            System.out.print(ex.getMessage());
            ex.printStackTrace();
            threwException = true;
        }
        Assert.assertFalse(threwException);
    }

    @Test
    public void testGetFormattedTextTile() {
        String givenText = "this is the test string";
        String expected = "This Is The Test String";
        String result = mgr.getFormattedTextTitle(givenText);
        Assert.assertEquals(result, expected);
    }

    @Test
    public void testGetFormattedTextLower() {
        String givenText = "THIS IS THE TEST STRING";
        String expected = "This is the test string";
        String result = mgr.getFormattedTextLower(givenText);
        Assert.assertEquals(result, expected);
    }

    private void safeDelete(String tempFileName) {
        try {
            Files.deleteIfExists(Paths.get(tempFileName));
        } catch (Exception ex) {
        }
    }
}
