package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssSupplier extends PersistedEntity {
    public String dmlssSiteName;
    public String siteDodaac;
    public String sosCode;
    public String sosTypeCode;
    public String dmlssSosSupplierName;
    public String dmlssLatestReceipt;
    public String dmlssSupplierName;
    public String logicoleSupplierName;
}
