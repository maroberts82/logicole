package logicole.common.datamodels.finance.referencedata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.AvailableBalanceConfiguration;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialSystem extends PersistedEntity implements IReferencedData {
    public String name;
    public String description;
    public String status;
    public List<FundingSourceFieldConfig> fields = new ArrayList();
    public List<AvailableBalanceConfiguration> availableBalanceConfigurations = new ArrayList();
    public String defaultAvailableBalanceCalculation;
    public int endFiscalYearMonth;
    public int endFiscalYearDay;
    public int yearsDurationUntilClose;
    public int startFiscalYearMonth;
    public int startFiscalYearDay;
    public List<String> purchaseCardTypes;
    public List<String> purchaseCardSubTypes;
    public List<String> purchaseCardFundingSourceTypes;

    @Override
    @JsonIgnore
    @BsonIgnore
    public FinancialSystemRef getRef() {
        FinancialSystemRef ref = new FinancialSystemRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

    @JsonIgnore
    @BsonIgnore
    public String getDefaultValue(String fieldName) {
        String defaultValue = "";
        if (fieldName == null) {
            return defaultValue;
        }
        Optional<FundingSourceFieldConfig> fieldConfig = fields.stream()
                .filter(field -> field.name.equals(fieldName)).findFirst();

        if (fieldConfig.isPresent()) {
            defaultValue = fieldConfig.get().defaultValue;
        }

        return defaultValue;
    }
}
