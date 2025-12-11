export class DiscrepancyDistribution {
  public addressee: string;   /* PT: receipt-discrepancy-distribution-addr.enum */
  public quantity: number;

  constructor(obj?: DiscrepancyDistribution) {
    this.addressee = obj && obj.addressee || '';
    this.quantity =  obj && obj.quantity || 0;
  }
}
