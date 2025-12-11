package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.general.constants.DateAndTime;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrPurchaseOrderStatusHistory extends PersistedEntity {
    @LcJsonFormatDate
    public Date actionDate;
    public String siteOrgId;
    public String customerOrgId;

    public DmlssEhrPurchaseOrderStatus dmlssOrderStatus;
    public EhrRequestResponse requestInfo;
    public PurchaseOrderStatus ehrOrderStatus;

    public String genesisResponse;

    @LcJsonFormatDate
    public Date receivedFromDmlssDate;
    @LcJsonFormatDate
    public Date sentToGenesisDate;
    @LcJsonFormatDate
    public Date lastSendAttemptDate;

    public String recipientPkiDn;
    public Integer lastResponseCode;
    public String lastResponsePhrase;
}
