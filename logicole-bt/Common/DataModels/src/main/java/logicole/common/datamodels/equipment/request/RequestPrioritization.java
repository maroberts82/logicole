package logicole.common.datamodels.equipment.request;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestPrioritization extends PersistedEntity implements Comparable<RequestPrioritization>{

    public Integer sequence;
    public String equipmentRequestId;
    public String equipmentRequestTitle;
    public String equipmentRequestNumber;
    public String approvedOrgId;
    public String submittedByOrgId;
    public String customer;
    public String criticalCode;
    public MonetaryValue requestTotal;
    public String equipmentForwardType;
    public Date sentForProcurementDate;
    public String nomenclature;
    public String requestStatus;
    public String requestDmlssStatus;
    @BsonIgnore
    public boolean selected;

    @Override
    public int compareTo(RequestPrioritization rp) {
        return this.sequence.compareTo(rp.sequence);
    }
}
