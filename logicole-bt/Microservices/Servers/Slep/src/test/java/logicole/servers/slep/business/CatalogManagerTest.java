package logicole.servers.slep.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import logicole.common.datamodels.slep.SlepNsnStatus;
import logicole.common.general.exception.ValidationException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepCatalog;
import logicole.common.datamodels.slep.SlepCatalogRef;
import logicole.servers.slep.dao.CatalogDao;

@RunWith(MockitoJUnitRunner.class)
public class CatalogManagerTest {

    @Mock private CatalogDao catalogDao;
    
    @InjectMocks private CatalogManager manager;
    
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }
    
    @Test
    public void testGetCatalogList() {
        APIFetchListFilter filter = mock(APIFetchListFilter.class);
        SlepCatalog cat = mock(SlepCatalog.class);
        
        List<SlepCatalog> slepCatalogs = new ArrayList<>();
        slepCatalogs.add( cat );
        
        when(catalogDao.getCatalogs(any(APIFetchListFilter.class))).thenReturn(slepCatalogs);
        
        List<SlepCatalog> nsns = manager.getCatalogList(filter);
        
        Assert.assertNotNull(nsns);
    }
    @Test
    public void testGetCatalogListNull() {
        APIFetchListFilter filter = mock(APIFetchListFilter.class);
        SlepCatalog cat = mock(SlepCatalog.class);

        List<SlepCatalog> slepCatalogs = new ArrayList<>();
        slepCatalogs.add( cat );

        when(catalogDao.getCatalogs(any(APIFetchListFilter.class))).thenReturn(null);

        List<SlepCatalog> nsns = manager.getCatalogList(filter);

        Assert.assertEquals(nsns, new ArrayList<SlepCatalog>()); //returns an empty list and not a null
    }
    
    @Test
    public void testGetCatalogsByNsns() {
        List<SlepCatalog> slepCatalogs = new ArrayList<>();
        when(catalogDao.getCatalogsByNsns(any())).thenReturn(slepCatalogs);
        
        List<String> nsns = new ArrayList<>(1);
        nsns.add("6505-01-554-4282");
        List<SlepCatalog> result = manager.getCatalogsByNsns(nsns);
        
        Assert.assertNotNull(result);
    }
    
    @Test
    public void getCatalogRefByNsn() {
        SlepCatalogRef ref = mock(SlepCatalogRef.class);
        when(catalogDao.getCatalogRefByNsn(anyString())).thenReturn(ref);
        
        String nsn = "6505-01-554-4282";
        SlepCatalogRef result = manager.getCatalogRefByNsn(nsn);
        
        Assert.assertNotNull(result);
    }
    
    @Test
    public void testGetCatalogRefList() {
        List<SlepCatalogRef> refs = new ArrayList<>();
        when(catalogDao.getSlepNsns()).thenReturn(refs);
        
        List<SlepCatalogRef> result = manager.getCatalogRefList();
        
        Assert.assertNotNull(result);
        verify(catalogDao).getSlepNsns();
    }
    
    @Test
    public void testGetTestableNsns() {
        String nsn = "6505-01-554-4282";
        
        List<SlepCatalogRef> refs = new ArrayList<>(1);
        SlepCatalogRef ref = new SlepCatalogRef();
        ref.nsn = nsn;
        refs.add(ref);
        
        when(catalogDao.getSlepNsns()).thenReturn(refs);
        
        List<String> result = manager.getTestableNsns();
        
        Assert.assertEquals( nsn, result.get(0) );
        verify(catalogDao).getSlepNsns();
    }
    
    @Test
    public void testGetNsnCatalogMap() {
        List<SlepCatalog> catalogList = new ArrayList<>(1);
        String nsn = "6505-01-554-4282";
        
        SlepCatalog slepCatalog = new SlepCatalog();
        slepCatalog.nsn = nsn;
        catalogList.add(slepCatalog);

        Map<String, SlepCatalog> result = manager.getNsnCatalogMap(catalogList);
        
        Assert.assertEquals(catalogList.get(0), result.get(nsn));
    }

    @Test
    public void testGetCatalogById() {
        String nsn = "6505-01-554-4282";
        String id = "424e00095333014000750052";

        SlepCatalog slepCatalog = new SlepCatalog();
        slepCatalog.nsn = nsn;

        when(catalogDao.findById(anyString())).thenReturn(slepCatalog);
        SlepCatalog result = manager.getCatalogById(id);

        Assert.assertEquals( nsn, result.nsn);
    }

    @Test
    public void testAddableCatalogRefList() {
        String nsn = "6505-01-554-4282";
        List<SlepCatalogRef> catalogList = new ArrayList<>(1);
        SlepCatalogRef slepCatalogRef = new SlepCatalogRef();
        slepCatalogRef.nsn = nsn;
        catalogList.add(slepCatalogRef);

        when(catalogDao.getAddableSlepNsns()).thenReturn(catalogList);
        List<SlepCatalogRef> result = manager.getAddableCatalogRefList();

        Assert.assertEquals( result.get(0).nsn, nsn);
    }

    @Test (expected= ValidationException.class)
    public void testAddCatalogAlreadyExists() throws ValidationException {
        String nsn = "6505-01-554-4282";
        String nomenclature = "testNomenclature";
        List<SlepCatalog> catalogList = new ArrayList<>(1);
        SlepCatalog slepCatalog = new SlepCatalog();
        slepCatalog.nsn = nsn;
        slepCatalog.nomenclature = nomenclature;
        slepCatalog.nsnStatus = SlepNsnStatus.ACTIVE;
        slepCatalog.unitPrice = 1.00;
        slepCatalog.unitOfIssueCode = "BA";
        slepCatalog.unitOfIssueQty = 5;
        catalogList.add(slepCatalog);

        try {
            manager.addCatalog(slepCatalog);
        } catch (Exception e){
            throw new ValidationException(e.getMessage());
        }
    }

    @Test (expected= ValidationException.class)
    public void testEditCatalogDoesNotExist() throws ValidationException {
        String nsn = "6505-01-554-4282";
        String nomenclature = "testNomenclature";
        List<SlepCatalog> catalogList = new ArrayList<>(1);
        SlepCatalog slepCatalog = new SlepCatalog();
        slepCatalog.nsn = nsn;
        slepCatalog.nomenclature = nomenclature;
        slepCatalog.nsnStatus = SlepNsnStatus.ACTIVE;
        slepCatalog.unitPrice = 1.00;
        slepCatalog.unitOfIssueCode = "BA";
        slepCatalog.unitOfIssueQty = 5;
        catalogList.add(slepCatalog);

        try {
            manager.editCatalog(slepCatalog);
        } catch (Exception e){
            throw new ValidationException(e.getMessage());
        }
    }

    @Test
    public void testGetNewCatalog(){
        SlepCatalog slepCatalog = new SlepCatalog();
        manager.getNewCatalog(slepCatalog);
    }
}
