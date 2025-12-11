export class PackagingDetail {
  public enterprisePackageIdentifier: string;
  public gtin: string;
  public barcodes: Array<string>;
  public packageUnit: string;
  public packageQuantity: number;
  public packageUnitText: string;
  public packageUnitDescription: string;
  public innerPackMultiple: number;
  public nsn: Array<string>;
  public doseOrUseCount: number;
  public otherPackageIdentifiers: Array<string>;




  public gudidIdentifierType: string;
  public packCubeUomCd: string;
  public packCubeVol: number;

  public packLengthDm: number;
  public packLengthUomCd: string;

  public packGrossWeight: number;
  public packGrossWeightUomCd: string;

  public packHeightDm: number;
  public packHeightUomCd: string;

  public packWidthDm: number;
  public packWidthUomCd: string;



  constructor(obj?: any);
  constructor(obj: PackagingDetail) {
    this.enterprisePackageIdentifier = obj && obj.enterprisePackageIdentifier || null;
    this.gtin = obj && obj.gtin || null;
    this.barcodes = obj && obj.barcodes || [];
    this.packageUnit = obj && obj.packageUnit || null;
    this.packageQuantity = obj && obj.packageQuantity || null;
    this.packageUnitText = obj && obj.packageUnitText || null;
    this.packageUnitDescription = obj && obj.packageUnitDescription || null;
    this.nsn = obj && obj.nsn || [];
    this.doseOrUseCount = obj && obj.doseOrUseCount || null;
    this.otherPackageIdentifiers = obj && obj.otherPackageIdentifiers || [];

    this.gudidIdentifierType = obj && obj.gudidIdentifierType || null;
    this.packCubeUomCd = obj && obj.packCubeUomCd || null;
    this.packCubeVol = obj && obj.packCubeVol || null;

    this.packLengthDm = obj && obj.packLengthDm || null;
    this.packLengthUomCd = obj && obj.packLengthUomCd || null;

    this.packGrossWeight = obj && obj.packGrossWeight || null;
    this.packGrossWeightUomCd = obj && obj.packGrossWeightUomCd || null;

    this.packHeightDm = obj && obj.packHeightDm || null;
    this.packHeightUomCd = obj && obj.packHeightUomCd || null;

    this.packWidthDm = obj && obj.packWidthDm || null;
    this.packWidthUomCd = obj && this.packWidthUomCd || null;
  }
}
