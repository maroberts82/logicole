package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.general.util.CdiUtil;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingSourceValidatorTest {

    @Mock
    private CdiUtil cdiUtil;

    @InjectMocks
    @Spy
    private FundingSourceValidator fundingSourceValidator;

    @Test
    public void getValidationNameTest() {
        FundingSource fundingSource = new FundingSource();
        fundingSource.financialSystemRef = new FinancialSystemRef();
        String name = "name";
        fundingSource.financialSystemRef.name = name;
        String type = "type";
        fundingSource.type = EFundingSourceType.APPROPRIATION;
        fundingSource.subType = EFundingSourceSubType.ADMINISTRATIVE;

        String result = fundingSourceValidator.getValidationName(fundingSource);

        assertNotNull(result);
        String expected = name + "-" + type + "-" + EFundingSourceSubType.ADMINISTRATIVE + "-" + FundingSourceValidator.VALIDATOR;
        assertEquals(expected, result);

    }

    @Test
    public void validateFundingSourceTest() {

        FundingSource fundingSource =  new FundingSource();
        FinanceValidationGroup group = new FinanceValidationGroup();

        List<FinanceValidationRef> vals = new ArrayList<>();
        List<IFundingSourceValidation> iVals = new ArrayList<>();

        when(fundingSourceValidator.getValidators(vals)).thenReturn(iVals);

        fundingSourceValidator.validateFundingSource(fundingSource, group);

        verify(fundingSourceValidator).getValidators(vals);

    }
}
