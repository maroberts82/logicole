export class PackagingDetail {
  public enterprisePackageIdentifier: string;
  public gtin: string;
  public otherPackageIdentifiers: string[] = [];
  public packageUnit: string;
  public packageQuantity: number;
  public gudidIdentifierType: string;
  public barcodes: string[] = [];
  public packageUnitText: string;
  public packageUnitDescription: string;
  public doseOrUseCount: number;
  public innerPackMultiple: number;
  public nsn: string[] = [];
}
