package logicole.common.datamodels.general.customizabletype;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.user.FunctionalAreaRef;

@JsonIgnoreProperties(value= {"collectionName"})
public class CustomizableType extends PersistedEntity {

    public String collectionName;
    public String displayName;
    public FunctionalAreaRef functionalAreaRef;

}
