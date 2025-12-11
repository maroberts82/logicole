package logicole.servers.catalog.business;

import logicole.common.datamodels.abi.ControlledInventoryItemCode;
import logicole.common.datamodels.abi.Destruction;
import logicole.common.datamodels.catalog.CommodityClass;
import logicole.common.datamodels.catalog.SpecialHandling;
import logicole.servers.catalog.dao.CommodityClassDao;
import logicole.servers.catalog.dao.ControlledInventoryItemCodeDao;
import logicole.servers.catalog.dao.DestructionDao;
import logicole.servers.catalog.dao.SpecialHandlingDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CatalogLookupDataManagerTest {

    @Mock
    private CommodityClassDao commodityClassDao;

    @Mock
    private DestructionDao destructionDao;

    @Mock
    private SpecialHandlingDao specialHandlingDao;

    @Mock
    private ControlledInventoryItemCodeDao controlledInventoryItemCodeDao;

    @InjectMocks
    private CatalogLookupDataManager mgr;

    @Test
    public void testGetCommodityClasses() {
        mgr.getCommodityClasses();
        verify(commodityClassDao).findAll();
    }

    @Test
    public void testCreateCommodityClass() {
        CommodityClass commodityClass = mock(CommodityClass.class);
        mgr.createCommodityClass(commodityClass);
        verify(commodityClassDao).insert(commodityClass, true);
    }

    @Test
    public void testUpdateCommodityClass() {
        CommodityClass commodityClass = mock(CommodityClass.class);
        mgr.updateCommodityClass(commodityClass);
        verify(commodityClassDao).update(commodityClass);
    }

    @Test
    public void testDeleteCommodityClass() {
        CommodityClass commodityClass = mock(CommodityClass.class);
        mgr.deleteCommodityClass(commodityClass);
        verify(commodityClassDao).delete(commodityClass);
    }

    @Test
    public void testGetSpecialHandlings() {
        mgr.getSpecialHandlings();
        verify(specialHandlingDao).findAll();
    }

    @Test
    public void testCreateSpecialHandling() {
        SpecialHandling specialHandling = mock(SpecialHandling.class);
        mgr.createSpecialHandling(specialHandling);
        verify(specialHandlingDao).insert(specialHandling);
    }

    @Test
    public void testUpdateSpecialHandling() {
        SpecialHandling specialHandling = mock(SpecialHandling.class);
        mgr.updateSpecialHandling(specialHandling);
        verify(specialHandlingDao).update(specialHandling);
    }

    @Test
    public void testDeleteSpecialHandling() {
        SpecialHandling specialHandling = mock(SpecialHandling.class);
        mgr.deleteSpecialHandling(specialHandling);
        verify(specialHandlingDao).delete(specialHandling);
    }

    @Test
    public void testGetItemDestruction() {
        String code = "a";
        String description = "description for a";
        mgr.getItemDestruction(code, description);
        verify(destructionDao).insert(any());
    }

    @Test
    public void testGetItemControlledInventoryCode() {
        String code = "A";
        ControlledInventoryItemCode result = mgr.getItemControlledInventoryCode(code);
        verify(controlledInventoryItemCodeDao).getByCode(code);
    }

    @Test
    public void testGetControlledInventoryCodes() {
        List<ControlledInventoryItemCode> result = mgr.getControlledInventoryCodes();
        verify(controlledInventoryItemCodeDao).findAll();
    }

    @Test
    public void testCreateControlledInventoryItemCode() {
        ControlledInventoryItemCode controlledInventoryItemCode = mock(ControlledInventoryItemCode.class);
        mgr.createControlledInventoryItemCode(controlledInventoryItemCode);
        verify(controlledInventoryItemCodeDao).insert(controlledInventoryItemCode);
    }

    @Test
    public void testUpdateControlledInventoryItemCode() {
        ControlledInventoryItemCode controlledInventoryItemCode = mock(ControlledInventoryItemCode.class);
        ControlledInventoryItemCode result = mgr.updateControlledInventoryItemCode(controlledInventoryItemCode);
        verify(controlledInventoryItemCodeDao).update(controlledInventoryItemCode);
    }

    @Test
    public void testDeleteControlledInventoryItemCode() {
        ControlledInventoryItemCode controlledInventoryItemCode = mock(ControlledInventoryItemCode.class);
        mgr.deleteControlledInventoryItemCode(controlledInventoryItemCode);
        verify(controlledInventoryItemCodeDao).delete(controlledInventoryItemCode);
    }

}
