package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AllowanceItemImport extends PersistedEntity {

    public String id;
    public String serialReference;
    public String itemId;
    public String minimumQuantityAllowance;
    public String criticalCode;
    public String criticalQuantity;
    public String fileName;
    public String uploadedBy;
    public String processingStatus;
    public List<String> errors = new ArrayList<>();
    public List<String> notifications = new ArrayList<>();
}
