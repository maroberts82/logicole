package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseClassificationEntity extends PersistedEntity {
    public String cancelReason;
    public String rejectReason;
    public UserProfileRef enteredBy;
    @LcJsonFormatDate
    public Date enteredDateTime;
    public Boolean isActive;
    public OrganizationRef managedByNodeRef;
    public List<Note> notes = new ArrayList<>();
    public UserProfileRef reviewedBy;
    @LcJsonFormatDate
    public Date reviewedDateTime;
    public EClassificationRequestStatus status;
    @LcJsonFormatDate
    public Date updatedDateTime;
    public String updatedBy;
}
