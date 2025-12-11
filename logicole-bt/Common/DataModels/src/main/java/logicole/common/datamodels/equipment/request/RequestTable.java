package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestTable {
    public String id;
    public String title;
    public String reqNumber;
    public Integer quantity;
    public Float total;
    public String reviewStatus;
    public String status;
    public String submittedBy;
    public String submittedByOrg;
    @LcJsonFormatDate
    public Date submissionDate;
    public String customer;
    public String reviewerOrg;
    public String reviewerOrgType;
    @LcJsonFormatDate
    public Date updatedDate;
    public String dmlssStatus;
    public String nomenclature;
    public String deviceCode;
}
