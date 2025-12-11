package logicole.common.datamodels.abi.staging;

import java.util.ArrayList;
import java.util.List;

public class FieldValidationStatus {
    public boolean recordHasValidationErrors;
    public List<String> messageList = new ArrayList<>();
    
    public FieldValidationStatus() {

    }
}
