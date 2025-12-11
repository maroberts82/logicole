export class COBieFacilityImport {
  public cobieFileImportId: string = '';
  public facilityNumber: string = '';
  public createUserEmail: string = '';
  public createdDate: Date = null;
  public facilityType: string = '';
  public installationName: string = '';
  public siteName: string = '';
  public linearUnitCode: string = '';
  public facilityUnitOfMeasure: string = '';
  public volumeUnitCode: string = '';
  public currencyUnitCode: string = '';
  public grossArea: number = null;
  public externalSystemName: string = '';
  public externalInstallationObjectTypeCode: string = '';
  public externalInstallationObjectId: string = '';
  public externalSiteObjectTypeCode: string = '';
  public externalSiteObjectId: string = '';
  public externalFacilityObjectTypeCode: string = '';
  public externalFacilityObjectId: string = '';
  public facilityName: string = '';
  public installationDescription: string = '';
  public siteDescription: string = '';
  public phaseCode: string = '';

  constructor(obj?: COBieFacilityImport) {
    this.cobieFileImportId = obj && obj.cobieFileImportId || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.createUserEmail = obj && obj.createUserEmail || '';
    this.createdDate = obj && obj.createdDate || null;
    this.facilityType = obj && obj.facilityType || '';
    this.installationName = obj && obj.installationName || '';
    this.siteName = obj && obj.siteName || '';
    this.linearUnitCode = obj && obj.linearUnitCode || '';
    this.facilityUnitOfMeasure = obj && obj.facilityUnitOfMeasure || '';
    this.volumeUnitCode = obj && obj.volumeUnitCode || '';
    this.currencyUnitCode = obj && obj.currencyUnitCode || '';
    this.grossArea = obj && obj.grossArea || null;
    this.externalSystemName = obj && obj.externalSystemName || '';
    this.externalInstallationObjectTypeCode = obj && obj.externalInstallationObjectTypeCode || '';
    this.externalInstallationObjectId = obj && obj.externalInstallationObjectId || '';
    this.externalSiteObjectTypeCode = obj && obj.externalSiteObjectTypeCode || '';
    this.externalSiteObjectId = obj && obj.externalSiteObjectId || '';
    this.externalFacilityObjectTypeCode = obj && obj.externalFacilityObjectTypeCode || '';
    this.externalFacilityObjectId = obj && obj.externalFacilityObjectId || '';
    this.facilityName = obj && obj.facilityName || '';
    this.installationDescription = obj && obj.installationDescription || '';
    this.siteDescription = obj && obj.siteDescription || '';
    this.phaseCode = obj && obj.phaseCode || '';
  }
}
