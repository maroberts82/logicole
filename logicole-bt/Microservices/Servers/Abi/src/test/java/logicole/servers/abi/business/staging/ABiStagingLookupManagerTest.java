package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.PackageUnit;
import logicole.servers.abi.business.ABiConfigurationManager;
import logicole.servers.abi.business.packageunit.PackageUnitManager;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ABiStagingLookupManagerTest {

    @Mock
    private AbiStagingLookupDao abiStagingLookupDao;
    @Mock
    private PackageUnitDao packageUnitDao;
    @Mock
    private CommodityTypeDao commodityTypeDao;
    @Mock
    private CommodityClassDao commodityClassDao;
    @Mock
    private AbiBrandGenericListDao abiBrandGenericListDao;
    @Mock
    private AbiDeaCodeListDao abiDeaCodeListDao;
    @Mock
    private AbiDosageFormListDao abiDosageFormListDao;
    @Mock
    private ABiConfigurationManager abiConfigurationManager;
    @Mock
    private AbiGudidIdentifierTypeListDao abiGudidIdentifierTypeListDao;
    @Mock
    private AbiNetContentTextListDao abiNetContentTextListDao;

    @InjectMocks
    private AbiStagingLookupManager mgr;
    @InjectMocks
    private PackageUnitManager packageUnitManager;

    @Test
    public void testGetProductStatusList() {
        mgr.getProductStatusList();
        verify(abiStagingLookupDao).getProductStatusList();
    }

    @Test
    public void testGetDisposableReusableList() {
        mgr.getDisposableReusableList();
        verify(abiStagingLookupDao).getDisposableReusableList();
    }

    @Test
    public void testGetSterileNonSterileList() {
        mgr.getSterileNonSterileList();
        verify(abiStagingLookupDao).getSterileNonSterileList();
    }

    @Test
    public void testGetHazardCodeList() {
        mgr.getHazardCodeList();
        verify(abiStagingLookupDao).getHazardCodeList();
    }

    @Test
    public void testGetLatexCodeList() {
        mgr.getLatexCodeList();
        verify(abiStagingLookupDao).getLatexCodeList();
    }

    @Test
    public void testGetGenderList() {
        mgr.getGenderList();
        verify(abiStagingLookupDao).getGenderList();
    }

    @Test
    public void testGetBrandGenericList() {
        mgr.getBrandGenericList();
        verify(abiBrandGenericListDao).getBrandGenericList();
    }

    @Test
    public void testGetDeaCodeList() {
        mgr.getDeaCodeList();
        verify(abiDeaCodeListDao).getDeaCodeList();
    }

    @Test
    public void testGetDrugCategoryCodeListgetDosageFormList() {
        mgr.getDosageFormList();
        verify(abiDosageFormListDao).getDosageFormList();
    }

    @Test
    public void testGetDrugCategoryCodeList() {
        mgr.getDrugCategoryCodeList();
        verify(abiStagingLookupDao).getDrugCategoryCodeList();
    }

    @Test
    public void testGetDocumentTypeList() {
        mgr.getDocumentTypeList();
        verify(abiConfigurationManager).getDocumentTypes();
    }

    @Test
    public void testGetPackageUnitList() {
        List<PackageUnit> list = new ArrayList<>();
        when(packageUnitDao.getPackageUnitList()).thenReturn(list);
        packageUnitManager.getPackageUnitList();
        verify(packageUnitDao).getPackageUnitList();
    }

    @Test
    public void testGetCommodityTypeList() {
        mgr.getCommodityTypeList();
        verify(commodityTypeDao).getCommodityTypeList();
    }

    @Test
    public void testGetCommodityClassList() {
        mgr.getCommodityClassList("DA");
        verify(commodityClassDao).getCommodityClasses("DA");
    }

    @Test
    public void testGetGudidIdentifierTypeList() {
        mgr.getGudidIdentifierTypeList();
        verify(abiGudidIdentifierTypeListDao).getGudidIdentifierTypeList();
    }

    @Test
    public void testGetNetContentTextList() {
        mgr.getNetContentTextList();
        verify(abiNetContentTextListDao).getNetContentTextList();
    }
}
