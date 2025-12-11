package logicole.servers.abi.business.item;

import logicole.common.datamodels.catalog.CatalogNote;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.business.item.ItemChangeHistoryManager;
import logicole.servers.abi.business.item.ItemNotesManager;
import logicole.servers.abi.dao.item.ItemNotesDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ItemNotesManagerTest {
    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    private SearchHelper searchHelper;

    @Mock
    private ItemNotesDao itemNotesDao;
    @Mock
    private ItemChangeHistoryManager itemChangeHistoryManager;
    @Mock
    private StringUtil stringUtil;

    @InjectMocks
    private ItemNotesManager itemNotesManager;

    @Before
    public void before() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Spanky McFardle, Esquire";
        currentUserBtRef.currentOrgId = "McFardle Industries";
        currentUserBtRef.pkiDn = "pkidn.for.spanky";
        currentUserBtRef.orgTypeId = "commercial";
        currentUserBtRef.correlationId = "spanky.corr";
        currentUserBtRef.organizationRef = new OrganizationRef();
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void testGetNotesByAssociatedRecordId() {
        List<CatalogNote> result = itemNotesManager.getNotesByAssociatedRecordId("spanky");
    }

    @Test
    public void testAddNote() {

        CatalogNote newNote = mock(CatalogNote.class);
        CatalogNote result = itemNotesManager.addNote(newNote);
    }

    @Test
    public void testDeleteNote() {
        CatalogNote noteToDelete = mock(CatalogNote.class);
        itemNotesManager.deleteNote(noteToDelete);
    }

    @Test
    public void testUpdateNote() {
        CatalogNote updatedNote = mock(CatalogNote.class);
        updatedNote._id = ObjectId.get();
        CatalogNote previousNote = mock(CatalogNote.class);
        when(itemNotesDao.findById(anyString())).thenReturn(previousNote);
        CatalogNote result = itemNotesManager.updateNote(updatedNote);
    }
}
