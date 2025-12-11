package logicole.common.datamodels.finance.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.organization.OrganizationRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class ResponseGroup {

    public FundingNodeRef fundingNodeRef;
    public List<ResponseItem> responseItems = new ArrayList<>();
    public List<ProcessingBalance> endingBalances = new ArrayList<>();
    public OrganizationRef currentNodeRef;
    public int errorCount;
    public EBusinessEventType eventType;

    public void addError(FinanceItem financeItem, String errorText) {
        ResponseItem responseItem = new ResponseItem();
        responseItem.item = financeItem;
        responseItem.errorMessage = errorText;
        responseItems.add(responseItem);
        errorCount++;
    }

    public void addErrors(FinanceItem financeItem) {
        for (String error: financeItem.errors) {
            ResponseItem responseItem = new ResponseItem();
            responseItem.item = financeItem;
            responseItem.errorMessage = error;
            responseItems.add(responseItem);
            errorCount++;
        }
    }

    @JsonIgnore
    @BsonIgnore
    public String getUniqueErrors() {
        List<String> list = new ArrayList<>();
        responseItems.forEach(item -> {
            if (item.errorMessage != null && !list.contains(item.errorMessage)) {
                list.add(item.errorMessage);
            }
        });

        return String.join(", ", list);
    }
}
