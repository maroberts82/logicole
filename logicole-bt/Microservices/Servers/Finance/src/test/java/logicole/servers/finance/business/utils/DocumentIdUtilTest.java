package logicole.servers.finance.business.utils;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class DocumentIdUtilTest {

    @InjectMocks
    private DocumentIdUtil documentIdUtil;

    @Test
    public void testFundingSource() {
        FundingSource fundingSource = new FundingSource();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountCode = "ma";
        fundingSource.sloa.fundCode = "fc";
        fundingSource.startFiscalYear = "2022";
        fundingSource.sloa.projectIdentifier = "pi";
        fundingSource.sloa.functionalArea = "fa";
        fundingSource.setFinancialSystemField(EFundingSourceFieldName.ACCOUNTING_CLASSIFICATION.getJsonValue(), "ac");
        fundingSource.sloa.mainAccountCode = "mac";

        String val = documentIdUtil.getDocumentId(fundingSource);

        assertEquals("mac-fc-22-pi-fa-ac", val);

    }
}
