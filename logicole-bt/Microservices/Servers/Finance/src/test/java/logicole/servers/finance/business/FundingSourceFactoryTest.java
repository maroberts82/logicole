package logicole.servers.finance.business;

import logicole.common.datamodels.finance.AvailableBalanceConfiguration;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingSourceFactoryTest {
    @Spy
    @InjectMocks
    private FundingSourceFactory spy;
    @Mock
    private FinanceAdminManager financeAdminManager;
    @Mock
    private FinanceCommonUtil financeCommonUtil;
    @Mock
    private FundingNodeManager fundingNodeManager;

    private static final EFundingSourceType TYPE = EFundingSourceType.APPROPRIATION;

    @Test(expected=Exception.class)
    public void createFundingSource_NoMethod_Exception() throws Exception {
        FundingSource newFs = new FundingSource();
        FinancialSystemRef fsr = new FinancialSystemRef();
        fsr.name = "GFEBS";
        newFs.financialSystemRef = fsr;
        String financialSystemName = "GFEBS";
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = "doesNotExist";
        fieldConfigList.add(fsfc);
        FinancialSystem finsys = new FinancialSystem();
        finsys.fields = fieldConfigList;

        spy.createFundingSource(newFs);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test(expected=Exception.class)
    public void createFundingSource_InvalidBalanceCalc_Exception() throws Exception {
        FundingSource newFs = new FundingSource();
        FinancialSystemRef fsr = new FinancialSystemRef();
        String name = "GFEBS";
        fsr.name = name;
        newFs.financialSystemRef = fsr;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = null;
        fieldConfigList.add(fsfc);

        FinancialSystem financialSystem = new FinancialSystem();
        financialSystem.fields = fieldConfigList;
        doThrow(new Exception()).when(spy).getAvailableBalanceCalculation(any(FundingSource.class), eq(financialSystem));

        spy.createFundingSource(newFs);

        verify(financeAdminManager).getFinancialSystemById(anyString());
        verify(spy).getAvailableBalanceCalculation(any(FundingSource.class), eq(financialSystem));
    }

    @Test(expected=Exception.class)
    public void createFundingSource_InvalidField_Exception() throws Exception {
        FundingSource newFs = new FundingSource();
        FinancialSystemRef fsr = new FinancialSystemRef();
        String name = "GFEBS";
        fsr.name = name;
        newFs.financialSystemRef = fsr;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = null;
        fieldConfigList.add(fsfc);

        FinancialSystem financialSystem = new FinancialSystem();
        financialSystem.fields = fieldConfigList;
        String calc = "calc";
        String startFistcalYear = "2018";

        spy.createFundingSource(newFs, startFistcalYear, true);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void createFundingSource_AccountingField() throws Exception {
        FundingSource newFs = new FundingSource();
        newFs._id = ObjectId.get();
        newFs.sloa = new SLOA();
        newFs.startFiscalYear = "2018";
        newFs.sloa.mainAccountCode = "0130";
        newFs.sloa.departmentRegular = "097";
        newFs.sloa.availabilityType = "";
        newFs.sloa.reimbursable = "R";
        newFs.duration = 1;
        FundingSourceField field1 = new FundingSourceField();
        field1.name = "fund";
        field1.value = "";
        newFs.financialSystemFields.add(field1);
        FundingSourceField field2 = new FundingSourceField();
        String limitCode = "AA";
        field2.name = "limitCode";
        field2.value = limitCode;
        newFs.financialSystemFields.add(field2);
        FinancialSystemRef fsr = new FinancialSystemRef();
        fsr.id = ObjectId.get().toHexString();
        fsr.name = "GFEBS";
        newFs.financialSystemRef = fsr;
        String financialSystemName = "GFEBS";
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.type = "ACCOUNTING";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = "createGfebsFund";
        fieldConfigList.add(fsfc);
        String fundId = "0130AA1A18";
        FinancialSystem finsys = new FinancialSystem();
        finsys.setId(ObjectId.get().toHexString());
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        //doReturn(limitCode).when(spy).lookupLimitCode(any(FundingSource.class));
        String startFistcalYear = "2018";

        FundingSource retVal = spy.createFundingSource(newFs, startFistcalYear, true);

        String retValStr = retVal.getFinancialSystemField("fund");
        verify(financeAdminManager).getFinancialSystemById(anyString());
        //verify(spy).lookupLimitCode(any(FundingSource.class));

        assertEquals(retValStr, fundId);
    }

    @Test
    public void createFundingSource_SloaField() throws Exception {
        FundingSource newFs = new FundingSource();
        newFs._id = ObjectId.get();
        newFs.sloa = new SLOA();
        newFs.startFiscalYear = "2018";
        newFs.sloa.mainAccountCode = "2020";
        newFs.sloa.departmentRegular = "021";
        newFs.sloa.availabilityType = "";
        newFs.sloa.reimbursable = "D";
        newFs.duration = 1;
        FundingSourceField field1 = new FundingSourceField();
        field1.name = "fund";
        field1.value = "";
        newFs.financialSystemFields.add(field1);
        FundingSourceField field2 = new FundingSourceField();
        String limitCode = "AA";
        field2.name = "limitCode";
        field2.value = limitCode;
        newFs.financialSystemFields.add(field2);
        FinancialSystemRef fsr = new FinancialSystemRef();
        fsr.id = ObjectId.get().toHexString();
        fsr.name = "GFEBS";
        newFs.financialSystemRef = fsr;
        String financialSystemName = "GFEBS";
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "activity";
        fsfc.type = "SLOA";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = "createGfebsFund";
        fieldConfigList.add(fsfc);
        String fundId = "20201AD18";
        FinancialSystem finsys = new FinancialSystem();
        finsys._id = ObjectId.get();
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        String startFistcalYear = "2018";

        FundingSource retVal = spy.createFundingSource(newFs, startFistcalYear, true);

        String retValStr = retVal.sloa.activity;
        verify(financeAdminManager).getFinancialSystemById(anyString());
        assertEquals(retValStr, fundId);
    }

    @Test
    public void createFundingSource_UnknownFieldType() throws Exception {
        FundingSource newFs = new FundingSource();
        newFs._id = ObjectId.get();
        newFs.sloa = new SLOA();
        newFs.startFiscalYear = "2018";
        newFs.sloa.mainAccountCode = "2020";
        newFs.sloa.departmentRegular = "021";
        newFs.sloa.availabilityType = "";
        newFs.sloa.reimbursable = "D";
        newFs.duration = 1;
        FundingSourceField field1 = new FundingSourceField();
        field1.name = "fund";
        field1.value = "";
        newFs.financialSystemFields.add(field1);
        FundingSourceField field2 = new FundingSourceField();
        String limitCode = "AA";
        field2.name = "limitCode";
        field2.value = limitCode;
        newFs.financialSystemFields.add(field2);
        FinancialSystemRef fsr = new FinancialSystemRef();
        fsr.name = "GFEBS";
        newFs.financialSystemRef = fsr;
        fsr.id = ObjectId.get().toHexString();
        String financialSystemName = "GFEBS";
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.type = "TEST";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = "createGfebsFund";
        fieldConfigList.add(fsfc);
        FinancialSystem finsys = new FinancialSystem();
        finsys._id = ObjectId.get();
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        String startFistcalYear = "2018";
        doNothing().when(spy).buildField(any(), any());

        FundingSource retVal = spy.createFundingSource(newFs, startFistcalYear, true);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test(expected=Exception.class)
    public void createFundingSource_SloaField_NotFound() throws Exception {
        FundingSource newFs = new FundingSource();
        newFs.sloa = new SLOA();
        newFs.startFiscalYear = "2018";
        newFs.sloa.mainAccountCode = "8927";
        newFs.sloa.departmentRegular = "097";
        newFs.sloa.availabilityType = "X";
        newFs.sloa.reimbursable = "R";
        newFs.duration = 0;
        FundingSourceField field1 = new FundingSourceField();
        field1.name = "fund";
        field1.value = "";
        newFs.financialSystemFields.add(field1);
        FundingSourceField field2 = new FundingSourceField();
        String limitCode = "AA";
        field2.name = "limitCode";
        field2.value = limitCode;
        newFs.financialSystemFields.add(field2);
        FinancialSystemRef fsr = new FinancialSystemRef();
        fsr.name = "GFEBS";
        newFs.financialSystemRef = fsr;
        String financialSystemName = "GFEBS";
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig fsfc = new FundingSourceFieldConfig();
        fsfc.name = "fund";
        fsfc.type = "SLOA";
        fsfc.autoGenerate = true;
        fsfc.generateMethod = "createGfebsFund";
        fieldConfigList.add(fsfc);
        FinancialSystem finsys = new FinancialSystem();
        finsys.fields = fieldConfigList;

        String startFistcalYear = "2018";

        spy.createFundingSource(newFs, startFistcalYear, true);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void getNewFundingSource_NoConfig() throws Exception {
        String defaultValue = "TEST";
        FundingNodeConfig fundingNodeConfig = null;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig field1 = new FundingSourceFieldConfig();
        field1.name = "limitCode";
        field1.type = "ACCOUNTING";
        field1.defaultValue = "";
        fieldConfigList.add(field1);
        FundingSourceFieldConfig field2 = new FundingSourceFieldConfig();
        field2.name = "businessEventType";
        field2.type = "SLOA";
        field2.defaultValue = defaultValue;
        fieldConfigList.add(field2);
        EFundingSourceType type = EFundingSourceType.APPROPRIATION;
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys.setId(ObjectId.get().toHexString());
        finsys.fields = fieldConfigList;

        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, type, subType);
        when(financeAdminManager.getFinancialSystemById(anyString())).thenReturn(finsys);

        spy.newFundingSource(type, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void getNewFundingSource_NotSloa() throws Exception {
        FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfig.hasSLOA = false;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig field1 = new FundingSourceFieldConfig();
        field1.name = "limitCode";
        field1.type = "ACCOUNTING";
        field1.defaultValue = "";
        fieldConfigList.add(field1);
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys.setId(ObjectId.get().toHexString());
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, TYPE, subType);

        spy.newFundingSource(TYPE, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void getNewFundingSource_EmptyList(){
        FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfig.hasSLOA = true;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys._id = ObjectId.get();

        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, TYPE, subType);

        spy.newFundingSource(TYPE, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void getNewFundingSource_NoDefaultValue() throws Exception {
        String defaultValue = "";
        FundingSource newFundingSource = new FundingSource();
        newFundingSource._id = ObjectId.get();
        FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfig.hasSLOA = true;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig field1 = new FundingSourceFieldConfig();
        field1.name = "limitCode";
        field1.type = "ACCOUNTING";
        field1.defaultValue = "";
        fieldConfigList.add(field1);
        FundingSourceFieldConfig field2 = new FundingSourceFieldConfig();
        field2.name = "businessEventType";
        field2.type = "SLOA";
        field2.defaultValue = defaultValue;
        fieldConfigList.add(field2);
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys._id = ObjectId.get();
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, TYPE, subType);

        spy.newFundingSource(TYPE, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test(expected=Exception.class)
    public void getNewFundingSource_FieldNotFound() throws Exception {
        String defaultValue = "TEST";
        FundingSource newFundingSource;
        FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfig.hasSLOA = true;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig field1 = new FundingSourceFieldConfig();
        field1.name = "limitCode";
        field1.type = "ACCOUNTING";
        field1.defaultValue = "";
        fieldConfigList.add(field1);
        FundingSourceFieldConfig field2 = new FundingSourceFieldConfig();
        field2.name = "noSuchField";
        field2.type = "SLOA";
        field2.defaultValue = defaultValue;
        fieldConfigList.add(field2);
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, TYPE, subType);

        newFundingSource = spy.newFundingSource(TYPE, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
    }

    @Test
    public void getNewFundingSource() throws Exception {
        String defaultValue = "TEST";
        FundingSource newFundingSource;
        FundingNodeConfig fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfig.hasSLOA = true;
        List<FundingSourceFieldConfig> fieldConfigList = new ArrayList<>();
        FundingSourceFieldConfig field1 = new FundingSourceFieldConfig();
        field1.name = "limitCode";
        field1.type = "ACCOUNTING";
        field1.defaultValue = "";
        fieldConfigList.add(field1);
        FundingSourceFieldConfig field2 = new FundingSourceFieldConfig();
        field2.name = "businessEventType";
        field2.type = "SLOA";
        field2.defaultValue = defaultValue;
        fieldConfigList.add(field2);
        EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;
        String financialSystem = "GFEBS";
        FinancialSystem finsys = new FinancialSystem();
        finsys._id = ObjectId.get();
        finsys.fields = fieldConfigList;

        doReturn(finsys).when(financeAdminManager).getFinancialSystemById(anyString());
        doReturn(fundingNodeConfig).when(fundingNodeManager).getFundingNodeConfigByType(financialSystem, TYPE, subType);

        newFundingSource = spy.newFundingSource(TYPE, subType, financialSystem);

        verify(financeAdminManager).getFinancialSystemById(anyString());
        assertEquals(newFundingSource.sloa.businessEventType, defaultValue);
    }

    @Test
    public void getAvailableBalanceCalculationMatchTest() {
        String code = "a";
        String defaultCalc = "default";
        String name = "name";

        FinancialSystem fSys = new FinancialSystem();
        AvailableBalanceConfiguration abc = new AvailableBalanceConfiguration();
        abc.codes = new ArrayList<>();
        abc.codes.add(code);
        abc.name = name;

        fSys.defaultAvailableBalanceCalculation = defaultCalc;
        fSys.availableBalanceConfigurations.add(abc);

        FundingSource newFs = new FundingSource();
        newFs.sloa = new SLOA();
        newFs.sloa.fundCode = code;

        String val = spy.getAvailableBalanceCalculation(newFs, fSys);

        assertNotNull(val);
        assertEquals(name, val);
    }

    @Test
    public void getAvailableBalanceCalculationDefaultTest() {
        String code = "a";
        String code2 = "b";
        String defaultCalc = "default";
        String name = "name";

        FinancialSystem fSys = new FinancialSystem();
        AvailableBalanceConfiguration abc = new AvailableBalanceConfiguration();
        abc.codes = new ArrayList<>();
        abc.codes.add(code);
        abc.name = name;

        fSys.defaultAvailableBalanceCalculation = defaultCalc;
        fSys.availableBalanceConfigurations.add(abc);

        FundingSource newFs = new FundingSource();
        newFs.sloa = new SLOA();
        newFs.sloa.fundCode = code2;

        String val = spy.getAvailableBalanceCalculation(newFs, fSys);

        assertNotNull(val);
        assertEquals(defaultCalc, val);
    }
}
