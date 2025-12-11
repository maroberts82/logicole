package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcessRequest {
    public String  excessRequestId;     //  NOT an _id!
    public Integer excessReportIndex;   //  Index of the report in the excessReports array
    public OrganizationRef requestingOrgRef;
    public Integer requestedQty;
    public Boolean isRequestForLog = true;
    @LcJsonFormatDate
    public Date requestDate;
    @LcJsonFormatDate
    public Date    dispositionDate;
    public String  shippingStatus;
    @LcJsonFormatDate
    public Date    shippingStatusDate;
    public Integer delinquentDaysQty;
    public Integer shippedQty;
    public Integer receivedQty;
    public String  tcnGbl;
    public String  shipmentMode;
    @LcJsonFormatDate
    public Date    shipmentDate;
    @LcJsonFormatDate
    public Date    receiptDate;
    public Boolean isActive = true;
    public UpdateRef createdByRef;
    @LcJsonFormatDate
    public Date    createdDate;
    public UpdateRef updatedByRef;
    @LcJsonFormatDate
    public Date    updatedDate;
}
