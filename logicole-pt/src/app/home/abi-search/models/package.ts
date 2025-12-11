export class Package {
  public enterprisePackageIdentifier: string = '';
  public gtin: string = '';   // Global Trade Item Number
  public packageUnit: string = '';
  public packageQuantity: Number = 0;
  public packageUnitText: string = '';
  public packageUnitDescription: string = '';
  public doseOrUseCount: Number = 0;
  public innerPackMultiple: Number = 0;
  public gudidIdentifierType: string = '';
  public nsn: Array<string> = [];   // National Stock Number
  public barcodes: Array<string> = [];
  public otherPackageIdentifiers: Array<string> = [];
}
