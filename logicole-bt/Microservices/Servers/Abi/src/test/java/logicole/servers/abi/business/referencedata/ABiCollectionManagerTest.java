package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.HcpcsImplant;
import logicole.common.datamodels.abi.collection.CollectionInfo;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.exception.FatalProcessingException;
import logicole.servers.abi.dao.staging.CommodityTypeDao;
import logicole.servers.abi.dao.staging.GenericIdUnspscMapDao;
import logicole.servers.abi.dao.staging.HcpcsImplantDao;
import logicole.servers.abi.dao.staging.MmcNsnMapDao;
import logicole.servers.abi.utils.FieldOrderUtility;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ABiCollectionManagerTest {
    @Mock
    private CommodityTypeDao commodityTypeDao;
    @Mock
    private HcpcsImplantDao hcpcsImplantDao;
    @Mock
    private FieldOrderUtility fieldOrderUtility;
    @Mock
    private GenericIdUnspscMapDao genericIdUnspscMapDao;
    @Mock
    private CommodityTypeValidator commodityTypeValidator;
    @Mock
    private GenericIdUnspscMapValidator genericIdUnspscMapValidator;
    @Mock
    private MmcNsnMapDao mmcNsnMapDao;
    @Mock
    private MmcNsnMapValidator mmcNsnMapValidator;


    @InjectMocks
    private ABiCollectionManager mgr;

    @Test
    public void getCollectionListTest() {
        List<String> result = mgr.getCollectionList();
        Assert.assertNotNull(result);
    }

    @Test
    public void getCollectionInfoTest2() {
        CollectionInfo result = mgr.getCollectionInfo("hcpcsImplant");
        Assert.assertNotNull(result);
    }

    @Test
    public void getRecordCountForCollectionTest() {
        Long result = mgr.getRecordCountForCollection("hcpcsImplant");
        Assert.assertNotNull(result);
    }

    @Test(expected = FatalProcessingException.class)
    public void getRecordCountForCollectionTest2() {
        Long result = mgr.getRecordCountForCollection("spankyMcFardle");
    }

    @Test
    public void getCollectionDataTest() {
        List<HcpcsImplant> hlist = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            hlist.add(new HcpcsImplant());
        }

        String hcpcsImplantQueryObject = "{ hcpcsCode: null, implant: null }";

        when(hcpcsImplantDao.getData(any(String.class))).thenReturn(hlist);

        String hj = mgr.getCollectionData("hcpcsImplant", hcpcsImplantQueryObject);
        Assert.assertNotNull(hj);

    }

    @Test
    public void getDownloadCollectionDataTest() {
        List<HcpcsImplant> hlist = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            hlist.add(new HcpcsImplant());
        }

        when(hcpcsImplantDao.getAllData()).thenReturn(hlist);

        byte[] hb = mgr.getDownloadCollectionData("hcpcsImplant");
        Assert.assertNotNull(hb);

    }

    @Test
    public void deleteCollectionRecordTest() {
        doNothing().when(hcpcsImplantDao).deleteById(anyString());
        Long result = mgr.deleteCollectionRecord("hcpcsImplant", "456");
        Assert.assertNotNull(result);

    }

    @Test
    public void upsertCollectionRecordTest() {
        CollectionValidationResult cvr = new CollectionValidationResult();
        cvr.validationMessages = new ArrayList<>();

        Long result = mgr.upsertCollectionRecord("hcpcsImplant", "{ \"spanky\": \"mcfardle\" }");
        Assert.assertNotNull(result);

    }
/*  To be uncommented when ABi is fully removed
    @Test
    public void testGetCollectionListCommodityTypeRemoved() {
        List<String> collectionList = mgr.getCollectionList();
        Assert.assertFalse(collectionList.contains("commodityType"));
    }

    /* to be uncommented after ABi moved to Catalog

    @Test(expected = FatalProcessingException.class)
    public void testGetCollectionInfoCommodityTypeRemoved() {
        CollectionInfo result = mgr.getCollectionInfo("commodityType");
    }

    @Test(expected = FatalProcessingException.class)
    public void testGetRecordCountForCollectionCommodityTypeRemoved() {
        Long result = mgr.getRecordCountForCollection("commodityType");
    }

    @Test(expected = FatalProcessingException.class)
    public void testGetCollectionDataCommodityTypeRemoved() {
        String result = mgr.getCollectionData("commodityType", null);
    }

    @Test(expected = FatalProcessingException.class)
    public void testGetDownloadCollectionDataCommodityTypeRemoved() {
        byte[] result = mgr.getDownloadCollectionData("commodityType");
    }

    @Test(expected = FatalProcessingException.class)
    public void testDeleteCollectionRecordCommodityTypeRemoved() {
        long result = mgr.deleteCollectionRecord("commodityType", "111");
    }

    @Test(expected = FatalProcessingException.class)
    public void testValidateBeforeUpsertCommodityTypeRemoved() {
        CollectionValidationResult result = mgr.validateBeforeUpsert("commodityType", null);
    }

    @Test(expected = FatalProcessingException.class)
    public void testUpsertCollectionRecordCommodityTypeRemoved() {
        long result = mgr.upsertCollectionRecord("commodityType", null);
    }

 */
}
