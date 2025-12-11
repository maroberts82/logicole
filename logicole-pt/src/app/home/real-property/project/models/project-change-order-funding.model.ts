import {RealPropertyFunding} from '../../models/real-property-funding.model';

export class ProjectChangeOrderFunding {
  public fundedFiscalYear: string = '';
  public fundedChangeOrderDate: Date;
  public actualChangeOrderAmt: number;
  public estimateChangeOrderAmt: number;
  public fundingInfo: RealPropertyFunding;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;
  public hasActualAmountFieldError: boolean = false;
  public hasFundedDateFieldError: boolean = false;
  public id: string;

  constructor(obj?: ProjectChangeOrderFunding) {
    this.fundedFiscalYear = obj && obj.fundedFiscalYear || '';
    this.fundedChangeOrderDate = obj && obj.fundedChangeOrderDate || null;
    this.actualChangeOrderAmt = obj && obj.actualChangeOrderAmt || 0;
    this.estimateChangeOrderAmt = obj && obj.estimateChangeOrderAmt || 0;
    this.fundingInfo = obj && obj.fundingInfo ? new RealPropertyFunding(obj.fundingInfo) : null;

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.hasActualAmountFieldError = obj && obj.hasActualAmountFieldError || false;
    this.hasFundedDateFieldError = obj && obj.hasFundedDateFieldError || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
