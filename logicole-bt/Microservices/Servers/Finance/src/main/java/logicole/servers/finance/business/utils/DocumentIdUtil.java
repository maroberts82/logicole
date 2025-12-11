package logicole.servers.finance.business.utils;

import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DocumentIdUtil {

    public String getDocumentId(FundingSource fundingSource) {
        List<String> values = new ArrayList<>();
        values = addValue(values, fundingSource.sloa.mainAccountCode);
        values = addValue(values, fundingSource.sloa.fundCode);

        String fiscalYear = fundingSource.startFiscalYear;
        if (fiscalYear != null && fiscalYear.length() == 4) {
            values = addValue(values, fiscalYear.substring(2));
        }

        values = addValue(values, fundingSource.sloa.projectIdentifier);
        values = addValue(values, fundingSource.sloa.functionalArea);
        values = addValue(values, fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.ACCOUNTING_CLASSIFICATION));

        return String.join("-", values);
    }

    public String getDocumentId(FundingNode fundingNode) {
        return fundingNode.name;
    }

    public String getDocumentId(FundingNodeChild fundingNodeChild) {
        return fundingNodeChild.name;
    }

    List<String> addValue(List<String> values, String value) {
        if (!StringUtil.isBlankOrNull(value)) {
            values.add(value);
        }
        return values;
    }

}
