export class CustomerContractDTO {
    public id: any;
    public contractNumber: string;
    public businessPartnerName: string;
    public contractAwardNumber: string;
    public contractEffectiveDate: Date;
    public contractExpirationDate: Date;
    public contractGlobalRegionName: string;
    public contractPriorityCode: string;
    public endCallNumber: string;
    public masterOrderingFacilityIndicator: boolean;
    public primeVendorCode: string;
    public sourceOfSupplyCode: string;
    public startCallNumber: string;
    public costRecoveryRate: number;
    public customerDodaac: string;
    public customerOrderEffectiveDate: Date;
    public customerOrderExpirationDate: Date;
    public distributionFeeRate: number;
    public orderingCustomerId: string;
    public extractDate: Date;
    public lastCallNum: string;

    constructor(obj?: any);
    constructor(obj: CustomerContractDTO){
        this.id = obj && obj.id || null;
        this.contractNumber = obj && obj.contractNumber || null;
        this.businessPartnerName = obj && obj.businessPartnerName || null;
        this.contractAwardNumber = obj && obj.contractAwardNumber || null;
        this.contractEffectiveDate = obj && obj.contractEffectiveDate || null;
        this.contractExpirationDate = obj && obj.contractExpirationDate || null;
        this.contractGlobalRegionName = obj && obj.contractGlobalRegionName || null;
        this.contractPriorityCode = obj && obj.contractPriorityCode || null;
        this.endCallNumber = obj && obj.endCallNumber || null;
        this.masterOrderingFacilityIndicator = obj && obj.masterOrderingFacilityIndicator || false;
        this.primeVendorCode = obj && obj.primeVendorCode || null;
        this.sourceOfSupplyCode = obj && obj.sourceOfSupplyCode || null;
        this.startCallNumber = obj && obj.startCallNumber || null;
        this.costRecoveryRate = obj && obj.costRecoveryRate || null;
        this.customerDodaac = obj && obj.customerDodaac || null;
        this.customerOrderEffectiveDate = obj && obj.customerOrderEffectiveDate || null;
        this.customerOrderExpirationDate = obj && obj.customerOrderExpirationDate || null;
        this.distributionFeeRate = obj && obj.distributionFeeRate || null;
        this.orderingCustomerId = obj && obj.orderingCustomerId || null;
        this.extractDate = obj && obj.extractDate || null;
        this.lastCallNum = obj && obj.lastCallNum || null;
    }
}
