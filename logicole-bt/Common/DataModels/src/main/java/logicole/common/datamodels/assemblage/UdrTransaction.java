package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY, content= JsonInclude.Include.NON_NULL)
public class UdrTransaction extends PersistedEntity {
        public Integer transactionId;
        public String tableName;
        public String transactionType;
        public List<FieldValue> keyFields;
        public List<FieldValue> dataFields;

}
