package logicole.common.datamodels.dmlss.transactionhistory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentArchiveTransactions extends PersistedEntity {
    public Integer loanDaysQuantity;
    public Integer newItemCount;
    public Integer oldItemCount;
    public Integer quantity;
    public Integer authQuantity;

    public MonetaryValue accmDepreciationAmount;
    public MonetaryValue discountAmount;
    public MonetaryValue installationAmount;
    public MonetaryValue newAcquisitionAmount;
    public MonetaryValue oldAcquisitionAmount;
    public MonetaryValue otherCostAmount;
    public MonetaryValue purchaseAmount;
    public MonetaryValue tradeInAmount;
    public MonetaryValue transportationAmount;
    public MonetaryValue upgradesAmount;

    public String acquisitionFundCode;
    public String atsSentCode;
    public String authReference;
    public String contractNumber;
    public String contractorName;
    public String customer;
    public String documentNumber;
    public String dodaac;
    public String drmoAdpeCode;
    public String drmoCiiCode;
    public String drmoDemilitarizationCode;
    public String drmoDispAuthorityCode;
    public String drmoPreciousMetalsCode;
    public String drmoReclamationCode;
    public String dueinDocumentNumber;
    public String dueoutDocumentNumber;
    public String emOrgSerial;
    public String emOrganizationIdentifier;
    public String loanCustomerOrganizationId;
    public String loanCustomerOrganizationName;
    public String loanExternalOrganizationName;
    public String lossAppropriation;
    public String lossForm;
    public String lossRemarks;
    public String lossShipTo;
    public String manufacturerCommonModelId;
    public String manufacturerDivisionName;
    public String manufacturerModel;
    public String manufacturerName;
    public String manufacturerSerial;
    public String meEcn;
    public String meIUID;
    public String newAccountCode;
    public String newCustomerOrganizationId;
    public String newCustomerOrganizationName;
    public String newEquipmentOwnership;
    public String newFederalSupplyCode;
    public String newItemId;
    public String newManufacturerCageCode;
    public String newManufacturerDivisionName;
    public String newManufacturerDunsCode;
    public String newManufacturerModel;
    public String newManufacturerName;
    public String newManufacturerSerial;
    public String newMriCode;
    public String newOrganizationId;
    public String newOrganizationName;
    public String newOwnerCode;
    public String nomenclatureText;
    public String oldAccountCode;
    public String oldCustomerOrganizationId;
    public String oldCustomerOrganizationName;
    public String oldEquipmentOwnership;
    public String oldFederalSupplyCode;
    public String oldItemId;
    public String oldManufacturerCageCode;
    public String oldManufacturerDivisionName;
    public String oldManufacturerDunsCode;
    public String oldManufacturerModel;
    public String oldManufacturerName;
    public String oldManufacturerSerial;
    public String oldMriCode;
    public String oldNomenclatureText;
    public String oldOrganizationId;
    public String oldOrganizationName;
    public String oldOwnerCode;
    public String oldPocName;
    public String oldUnitOfPurchaseCode;
    public String pocName;
    public String printCode;
    public String receivedDocumentNumber;
    public String reversalUserId;
    public String ricDodaac;
    public String routingIdentifierCode;
    public String salesCode;
    public String salesCodeText;
    public String tradingPartnerCode;
    public String transactionCode;
    public String transactionDescription;
    public String transactionReasonType;
    public String transactionReasonTypeCode;
    public String transactionReversed;
    public String transactionSerial;
    public String transportBarcodeSerial;
    public String userId;
    public String vaNewLocationCode;
    public String vaOldLocationCode;
    
    @LcJsonFormatDate
    public Date acquisitionDate;
    @LcJsonFormatDate
    public Date dbcasTransmissionDate;
    @LcJsonFormatDate
    public Date dfasHoldDate;
    @LcJsonFormatDate
    public Date dfasTransmissionDate;
    @LcJsonFormatDate
    public Date equipmentLoanDate;
    @LcJsonFormatDate
    public Date occurredDate;
    @LcJsonFormatDate
    public Date printDate;
    @LcJsonFormatDate
    public Date reportDate;
    @LcJsonFormatDate
    public Date reversalOccurredDate;
    @LcJsonFormatDate
    public Date vaFmsSentDate;
}
