package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerContract extends PersistedEntity {
    public String contractNum;
    public String busPartnerNm;
    public String contractAwardNum;
    @LcJsonFormatDate
    public Date contractEffectiveDate;
    @LcJsonFormatDate
    public Date contractExpirationDate;
    public String contractGlobalRegionNm;
    public String contractPriorityCd;
    public String endCallNum;
    public String mofInd;
    public String primeVendorCd;
    public String sosCd;
    public String startCallNum;
    public Float costRecoveryRate;
    public String custDodaac;
    @LcJsonFormatDate
    public Date customerOrderEffectiveDate;
    @LcJsonFormatDate
    public Date customerOrderExpirationDate;
    public Float distFeeRate;
    public String orderingCustId;
    @LcJsonFormatDate
    public Date extractDate;
    public String lastCallNum;
}
