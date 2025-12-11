export class AbiPackagingDetail {
  public enterprisePackageIdentifier: string;
  public gtin: string;
  public otherPackageIdentifiers: Array<string>;
  public packageUnit: string;
  public packageQuantity: number;
  public gudidIdentifierType: string;
  public barcodes: Array<string>;
  public packageUnitText: string;
  public packageUnitDescription: string;
  public doseOrUseCount: number;
  public innerPackMultiple: number;
  public nsn: Array<string>;

  constructor() {
    this.otherPackageIdentifiers = [];
    this.barcodes = [];
    this.nsn = [];
  }
}
