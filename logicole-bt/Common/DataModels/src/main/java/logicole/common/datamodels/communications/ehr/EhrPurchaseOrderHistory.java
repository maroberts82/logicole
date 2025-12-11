package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrder;
import logicole.common.datamodels.ehr.product.PurchaseOrderResponse;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrPurchaseOrderHistory extends PersistedEntity {
    @LcJsonFormatDate
    public Date actionDate;
    public String siteOrgId;
    public String customerOrgId;

    public EhrPurchaseOrder purchaseOrder;
    public PurchaseOrderResponse response;
    public EhrRequestResponse requestInfo;
    public DmlssEhrPurchaseOrder dmlssOrder;

    @LcJsonFormatDate
    public Date receivedFromGenesisDate;
    @LcJsonFormatDate
    public Date sentToDmlssDate;
    @LcJsonFormatDate
    public Date lastSendAttemptDate;

    public String sendingPkiDn;
    public Integer lastResponseCode;
    public String lastResponsePhrase;
}
