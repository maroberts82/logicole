package logicole.common.datamodels.sale.seller;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class CustomerContractDTO {
    public String id;
    public String contractNumber;
    public String businessPartnerName;
    public String contractAwardNumber;
    @LcJsonFormatDate
    public Date contractEffectiveDate;
    @LcJsonFormatDate
    public Date contractExpirationDate;
    public String contractGlobalRegionName;
    public String contractPriorityCode;
    public String endCallNumber;
    public Boolean masterOrderingFacilityIndicator;
    public String primeVendorCode;
    public String sourceOfSupplyCode;
    public String startCallNumber;
    public Float costRecoveryRate;
    public String customerDodaac;
    @LcJsonFormatDate
    public Date customerOrderEffectiveDate;
    @LcJsonFormatDate
    public Date customerOrderExpirationDate;
    public Float distributionFeeRate;
    public String orderingCustomerId;
    @LcJsonFormatDate
    public Date extractDate;
    public String lastCallNum;

    public CustomerContractDTO() {}
    public CustomerContractDTO(CustomerContract customerContract) {
        if (customerContract != null) {
            this.id = customerContract.getId();
            this.contractNumber = customerContract.contractNum;
            this.businessPartnerName = customerContract.busPartnerNm;
            this.contractAwardNumber = customerContract.contractAwardNum;
            this.contractEffectiveDate = customerContract.contractEffectiveDate;
            this.contractExpirationDate = customerContract.contractExpirationDate;
            this.contractGlobalRegionName = customerContract.contractGlobalRegionNm;
            this.contractPriorityCode = customerContract.contractPriorityCd;
            this.endCallNumber = customerContract.endCallNum;
            this.masterOrderingFacilityIndicator = (customerContract.mofInd.equals("Y") ? true : false);
            this.primeVendorCode = customerContract.primeVendorCd;
            this.sourceOfSupplyCode = customerContract.sosCd;
            this.startCallNumber = customerContract.startCallNum;
            this.costRecoveryRate = customerContract.costRecoveryRate;
            this.customerDodaac = customerContract.custDodaac;
            this.customerOrderEffectiveDate = customerContract.customerOrderEffectiveDate;
            this.customerOrderExpirationDate = customerContract.customerOrderExpirationDate;
            this.distributionFeeRate = customerContract.distFeeRate;
            this.orderingCustomerId = customerContract.orderingCustId;
            this.extractDate = customerContract.extractDate;
            this.lastCallNum = customerContract.lastCallNum;
        }
    }
}
