package logicole.servers.abi.business.packageunit;

import logicole.common.datamodels.abi.*;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PackageUnitManagerTest {
    @InjectMocks
    private PackageUnitManager mgr;

    @Mock
    private PackageUnitDao packageUnitDao;

    @Test
    public void testSetBaseDao() {
        mgr.setBaseDao();
    }

    @Test
    public void testGetPackageUnitByDodPackUnit() {
        String dodPackUnit = "aa";
        PackageUnit result = mgr.getPackageUnitByDodPackUnit(dodPackUnit);
    }

    @Test
    public void testGetPackageUnitByAnsiPackUnit() {
        String ansiPackUnit = "bbb";
        PackageUnit result = mgr.getPackageUnitByAnsiPackUnit(ansiPackUnit);
    }

    @Test
    public void testGetPackageUnitList() {
        List<PackageUnit> list = new ArrayList<>();
        when(packageUnitDao.getPackageUnitList()).thenReturn(list);
        mgr.getPackageUnitList();
        verify(packageUnitDao).getPackageUnitList();
    }

    @Test
    public void testGetSizeUnitList() {
        List<PackageUnit> list = new ArrayList<>();
        mgr.getPackageUnitList();
        verify(packageUnitDao).getPackageUnitList();
    }

    @Test
    public void testGetWeightUnitList() {
        List<PackageUnit> list = new ArrayList<>();
        mgr.getPackageUnitList();
        verify(packageUnitDao).getPackageUnitList();
    }
}