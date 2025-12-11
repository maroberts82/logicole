package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.servers.communications.dao.EntityGlobalLocationNumberDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EntityGlobalLocationNumberManagerTest {
    @Mock
    private EntityGlobalLocationNumberDao entityGlobalLocationNumberDao;

    @Spy
    @InjectMocks
    private EntityGlobalLocationNumberManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void getEntityGlobalLocationNumberByIdTest() {
        String id = new ObjectId().toHexString();
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberById(id)).thenReturn(eGLN);

       EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberById(id);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberByEntityTest() {
        String entityIdentifier = "OMI";
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByEntityIdentifier(entityIdentifier)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberByEntityIdentifier(entityIdentifier);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberByDunsTest() {
        String duns = "007941230";
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByDuns(duns)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberByDuns(duns);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberByGlnTest() {
        String gln = "007941230";
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByGln(gln)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberByGln(gln);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberByNodeIdTest() {
        String nodeId = new ObjectId().toHexString();
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberByNodeId(nodeId)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberByNodeId(nodeId);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberBySellerIdTest() {
        String sellerId = new ObjectId().toHexString();
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberBySellerId(sellerId)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.getEntityGlobalLocationNumberBySellerId(sellerId);

        Assert.assertNotNull(xxx);
    }

    @Test
    public void getEntityGlobalLocationNumberLisTest() {
        List<EntityGlobalLocationNumber> eGLNList = new ArrayList<>();
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        eGLNList.add(eGLN);

        when(entityGlobalLocationNumberDao.getEntityGlobalLocationNumberList()).thenReturn(eGLNList);

        List<EntityGlobalLocationNumber> xxxList = spy.getEntityGlobalLocationNumberList();

        Assert.assertNotNull(xxxList);
    }

    @Test
    public void saveEntityGlobalLocationNumberTest() {
        String id = new ObjectId().toHexString();
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        eGLN.setId(id);

        when(entityGlobalLocationNumberDao.saveEntityGlobalLocationNumber(eGLN)).thenReturn(eGLN);

        EntityGlobalLocationNumber xxx = spy.saveEntityGlobalLocationNumber(eGLN);

        Assert.assertNotNull(xxx);
    }
}
