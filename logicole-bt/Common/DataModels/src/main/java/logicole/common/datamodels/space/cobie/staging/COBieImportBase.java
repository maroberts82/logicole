package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieImportBase extends PersistedEntity {
    public String cobieFileImportId;
    public String createUserEmail;
    @LcJsonFormatDate
    public Date createdDate;
    public String externalSystemName;
    public String externalObjectTypeCode;
    public String externalObjectId;
    public Boolean selectIndicator;
    public String statusCode;
    public String processErrorMessage;
}
