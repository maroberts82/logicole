package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.user.PhoneNumber;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Contact {
    public String contactId;
    public Boolean isDefault;
    public String firstName;
    public String lastName;
    public String title;
    public String dutyTitle;
    public String rankGrade;
    public List<PhoneNumber> phoneNumbers;
    public String email;
    public String website;
    public Boolean isPrimary;
    public String division;
    public boolean isQualityControlInspector;
    public boolean isQualityAssuranceEvaluator;
    public boolean isDeleted;
}
