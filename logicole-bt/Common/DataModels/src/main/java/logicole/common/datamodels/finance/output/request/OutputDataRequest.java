package logicole.common.datamodels.finance.output.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OutputDataRequest extends PersistedEntity {

    public final Date requestDate = new Date();
    public FinancialSystemRef financialSystemRef;
    public EFinanceOutputRequestType financeOutputRequestType;
    public List<OutputData> outputData = new ArrayList<>();
}
