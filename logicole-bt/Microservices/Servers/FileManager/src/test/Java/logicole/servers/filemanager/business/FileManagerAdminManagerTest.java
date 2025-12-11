
package logicole.servers.filemanager.business;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.RequestData;
import logicole.servers.filemanager.dao.FileManagerFileDao;
import logicole.servers.filemanager.utils.NamingUtil;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FileManagerAdminManagerTest {

    @Spy
    @InjectMocks
    private FileManagerAdminManager managerSpy;
    @Mock
    private RequestData requestData;
    @Mock
    private FileManagerFileDao fileManagerFileDao;
    @Mock
    private FileManager FileManager;
    @Mock
    private FileManager mockFile;
    @Mock
    private InputStream inputStrea;
    @Mock
    private NamingUtil namingUtil;
    @Mock
    private FileUtil fileUtil;

    @Mock
    private FileConfigurationManager fileConfigurationManager;

    private List<String> forbidden = new ArrayList<>();
    private String nodeRefId;


    @BeforeClass
    public static void beforeClass() {

    }

    @AfterClass
    public static void afterClass() {
    }

    @Before
    public void setup() {
        mockFile = mock(FileManager.class);
        forbidden.add("exe");
        nodeRefId = "abcdef";
    }

    @After
    public void after() {
    }


    @Test
    public void removeFileTest() throws IOException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        FileManager mockFile = mock(FileManager.class);
        String fileId = "1234";
        Integer lhash = 123;
        mockFile.isManaged = true;
        mockFile.filePath = "\\000\\000\\000\\999";
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        managerSpy.createNewFileManagerFile(mockFile, mockFile.filePath, lhash, nodeRefId);
        when(managerSpy.getRootFilePath(mockFile.isManaged)).thenReturn("\\Workspace\\LogiColeFileRepository\\managed");
        when(fileManagerFileDao.findById(fileId)).thenReturn(mockFile);
        managerSpy.removeFile(fileId);
    }

    @Test
    public void createNewFileManagerTest() {
        String filePath = "\\workspace";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        FileManager fmDO = mock(FileManager.class);
        Integer lhash = 123;
        fmDO.isManaged = true;
        fmDO.uploadedFileName = "test.txt";
        fmDO.fileSize = 1L;
        fmDO.uploadDateTime = new Date();
        fmDO.filePath = filePath;
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        managerSpy.createNewFileManagerFile(fmDO, filePath, lhash, nodeRefId);
    }

    @Test //(expected = FileNotFoundException.class)
    public void getBase64ManagedFileTest() throws Exception {
        String fileId = "1234";
        when(fileManagerFileDao.findById(fileId)).thenReturn(FileManager);
        FileManager.isManaged = true;
        FileManager.filePath = "C:\\workspace\\";
        byte[] bytes = new byte[0];
        when(fileUtil.readFileToByteArray(any())).thenReturn(bytes);
        String b64Img = "";
        when(fileUtil.base64EncodeString(bytes)).thenReturn(b64Img);
        managerSpy.getBase64ManagedFile("1234");

        verify(fileManagerFileDao).findById(fileId);
        verify(fileUtil).readFileToByteArray(any());
        verify(fileUtil).base64EncodeString(bytes);
    }

    @Test(expected = FileNotFoundException.class)
    public void getBase64ManagedFileNotFoundTest() throws Exception {
        String fileId = "1234";
        managerSpy.getBase64ManagedFile("1234");
    }

    @Test
    public void createDirectoriesTest() {
        boolean dirExists = false;
        String filePath = "\\workspace\\testingxxx\\";
        managerSpy.createDirectories(filePath);
        java.io.File directoryFile = new java.io.File(filePath);

        if (directoryFile.exists() && directoryFile.isDirectory()) {
            dirExists = true;
        }

        assertEquals(true, dirExists);
    }

    @Test(expected = FatalProcessingException.class)
    public void createDirectoriesNullTest() {
        managerSpy.createDirectories(null);
    }

    @Test
    public void getFileInfoTest() {
        String fileId = "1234";
        FileManager file = mock(FileManager.class);
        FileManager.isManaged = true;
        FileManager.filePath = "C:\\workspace\\";
        when(fileManagerFileDao.findById(fileId)).thenReturn(FileManager);
        managerSpy.getFileInfo(fileId);
    }

    @Test
    public void uploadManagedTest() throws ApplicationException {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Test, User";
        currentUserBtRef.id = "3333333333";
        String path = "C:\\Workspace\\LogiColeFileRepository";
        String nfs = "test.txt";
        String filepath = "\\testing";
        byte[] content = {};
        String[] filePathArray = new String[2];
        filePathArray[0] = filepath;
        filePathArray[1] = nfs;

        java.io.File file = new java.io.File(managerSpy.cleanPath(path + filepath + "\\" + nfs));
        if (file.exists()) {
            file.delete();
        }

        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(namingUtil.generateUniqueFilePath()).thenReturn(filePathArray);
        when(fileConfigurationManager.getFileRepoManagedPath()).thenReturn(path);
        List<String> forbiddenList = new ArrayList<>();
        doReturn(forbiddenList).when(managerSpy).getForbiddenFileExtensions();

        managerSpy.uploadManaged(nfs, nodeRefId, content);

        verify(managerSpy).getForbiddenFileExtensions();
    }

    @Test
    public void getUploadingDirTest() {
        String path = "C:\\Workspace\\LogiColeFileRepository\\managed";
        when(fileConfigurationManager.getFileRepoManagedPath()).thenReturn(path);
        String uploadingDir = managerSpy.getUploadingDir(true);

        assertEquals("C:\\Workspace\\LogiColeFileRepository\\managed\\uploading", uploadingDir);
    }

    @Test
    public void getUploadingDirFalseTest() {
        String uploadingDir = "C:\\Workspace\\LogiColeFileRepository\\unmanaged\\uploading";
        String path = "C:\\Workspace\\LogiColeFileRepository\\unmanaged";
        when(fileConfigurationManager.getFileRepoUnmanagedPath()).thenReturn(path);

        assertEquals(managerSpy.getUploadingDir(false), uploadingDir);
    }

    @Test
    public void uploadUnManaged2Test() throws ApplicationException {
        String fileName = "test.txt";
        String filepath = "\\workspace";
        doReturn(mockFile).when(managerSpy).uploadUnManaged(fileName, nodeRefId, inputStrea, filepath);
        managerSpy.uploadUnManaged(fileName, nodeRefId, inputStrea, filepath);
    }

    @Test(expected = NullPointerException.class)
    public void uploadUnManagedTest() throws ApplicationException {
        byte[] content = {};
        String filename = "test.txt";
        String rel = "workspace";
        Integer hash = 1;

        mockFile.uploadedFileName = "test.txt";
        FileManager fileManager = new FileManager();
        fileManager.setId(ObjectId.get().toHexString());
        fileManager.uploadedFileName = filename;
        FileManager retFileManager = new FileManager();
        retFileManager.uploadedFileName = fileManager.uploadedFileName;
        when(managerSpy.createNewFileManagerFile(retFileManager, "workspace\\test.txt", hash, nodeRefId)).thenReturn(fileManager);
        FileManager request = new FileManager();
        when(fileManagerFileDao.insert(request)).thenReturn(null);
        managerSpy.uploadUnManaged(filename, nodeRefId, content, rel);
        verify(managerSpy).uploadUnManaged(filename, nodeRefId, content, rel);
    }

    @Test(expected = ApplicationException.class)
    public void uploadUnManagedFileTest() throws ApplicationException {
        String nfs = "index.html";
        String rel = "index.html";
        managerSpy.uploadUnManagedFile(nfs, rel, nodeRefId);
    }

    @Test
    public void cleanPathTest() {
        String filepath = "path";
        managerSpy.cleanPath(filepath);
    }

    @Test
    public void getManagedFile() {
        String fileId = "";
        FileManager.isManaged = true;
        FileManager.filePath = "C:\\workspace\\";

        managerSpy.getUploadedFile(fileId);

        assertEquals(true, FileManager.isManaged);
    }

    @Test
    public void testVerifyFileNameEmpty() {
        String filename = "";
        List<String> forbiddenList = new ArrayList<>();
        doReturn(forbiddenList).when(managerSpy).getForbiddenFileExtensions();

        managerSpy.verifyFileName(filename);
        // if no exception then OK
        verify(managerSpy, times(1)).getForbiddenFileExtensions();
    }

    @Test
    public void testVerifyFileNameWindowsOK() {
        List<String> forbiddenList = new ArrayList<>();
        doReturn(forbiddenList).when(managerSpy).getForbiddenFileExtensions();
        String filename = "abc.docx";
        managerSpy.verifyFileName(filename);
        filename = "/test/abc.docx";
        managerSpy.verifyFileName(filename);
        // if no exception then OK
        verify(managerSpy, times(2)).getForbiddenFileExtensions();
    }

    @Test(expected = RuntimeException.class)
    public void testVerifyFileNameWindowsFail() {
        String filename = "abc.exe";
        List<String> forbiddenList = new ArrayList<>();
        forbiddenList.add("exe");
        doReturn(forbiddenList).when(managerSpy.getForbiddenFileExtensions());

        managerSpy.verifyFileName(filename);
        verify(managerSpy).getForbiddenFileExtensions();
    }

    @Test(expected = RuntimeException.class)
    public void testVerifyFileNameWindowsFail2() {
        String filename = "test/abc.exe";
        List<String> forbiddenList = new ArrayList<>();
        forbiddenList.add("exe");
        doReturn(forbiddenList).when(managerSpy.getForbiddenFileExtensions());

        managerSpy.verifyFileName(filename);
    }

    @Test
    public void testVerifyFileNameOnly() {
        String filename = "thisfile.txt";
        List<String> forbiddenList = new ArrayList<>();
        doReturn(forbiddenList).when(managerSpy).getForbiddenFileExtensions();

        managerSpy.verifyFileName(filename);
        verify(managerSpy).getForbiddenFileExtensions();
    }
}