package logicole.common.datamodels.finance.output;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class FinanceOutput {
    public Commitment commitment;
    public Credit credit;
    public Expense expense;
    public NSale nSale;
    public Obligation obligation;
    public RSale rSale;
    public Surcharge surcharge;
    @BsonIgnore
    @JsonIgnore
    public TransientProcessingHistory history;
}
