package logicole.common.datamodels.receipt;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

public class Discrepancy {

    @LcJsonFormatDate
    public boolean isRodOnly;
    public String atFault;
    public boolean isConsequential;
    public Integer dueInQuantity;
    public Integer billedQuantity;
    public Integer shippedQuantity;
    public Integer discrepancyQuantity;
    public String reason;
    public String actionCode;
    public String discrepancyCode;
    public String invoiceNumber;
    public Date invoiceDate;
    public String createdBy;
    public Date createdDate;
    public List<DiscrepancyDistribution> distributionDetail;
}
