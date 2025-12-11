package logicole.servers.organization.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.general.tree.VersionRef;
import logicole.common.datamodels.organization.NodeImportStatus;
import logicole.servers.organization.dao.OrganizationDao;
import logicole.servers.organization.dao.OrganizationTypeDao;
import logicole.servers.organization.dao.TreeVersionDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.FileInputStream;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NodeImportManagerTest {

    @Mock
    private OrganizationDao organizationDao;
    @Mock
    private OrganizationTypeDao organizationTypeDao;
    @Mock
    private OrganizationManager organizationManager;
    @Mock
    private FileInputStream fileInputStream;
    @Mock
    private TreeVersionDao treeVersionDao;
    @Mock
    private TreeVersion tv;

    @Spy
    @InjectMocks
    private NodeImportManager nodeImportManager;

    @Test
    public void processImportFileTest_fileNotFound() {
        String uploadedBy = "Uploader, Perfect";
        String purpose = "Add Organizations";
        String parentNodeTypeName = "Service";
        NodeImportStatus returnValue;
        String absolutePath = "";
        Attachment nodeImportRequest = new Attachment();
        ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);

        nodeImportRequest.fileRef = new FileRef();
        nodeImportRequest.fileRef.uploadedBy = uploadedBy;
        nodeImportRequest.fileRef.uploadDateTime = Date.from(utc.toInstant());
        TreeVersion treeVersion = new TreeVersion();
        treeVersion.purpose = purpose;
        treeVersion.versionNumber = 1;
        treeVersion._id = new ObjectId();
        VersionRef versionRef = new VersionRef();

//        when(treeVersionDao.createNewVersion(any())).thenReturn(treeVersion);

        returnValue = nodeImportManager.processImportFile(absolutePath, purpose, parentNodeTypeName, nodeImportRequest);

        Assert.assertEquals(uploadedBy, returnValue.importedBy);
        Assert.assertTrue(returnValue.nodeStatuses.get(0).contains("file not found"));
    }
}
