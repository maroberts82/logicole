package logicole.common.datamodels.abi.collection;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class CollectionValidationResult {
    //Only add Failure validationMessages.  No success messages of any kind.
    public List<String> validationMessages;

    public CollectionValidationResult() {
        validationMessages = new ArrayList<>();
    }

    @JsonIgnore
    public boolean isValid(){
        if ( validationMessages == null || !validationMessages.isEmpty() ) {
            return false;
        } else {
            return true;
        }
    }
}
