export class AssetSpace {
  public id: string = '';
  public identifier: string = '';
  public assetType: string = '';
  public isActive: boolean = false;
  public facilitySystem: string = '';
  public facilitySubsystem: string = '';
  public assemblyCategory: string = '';
  public nomenclature: string = '';
  public otherLocation: string = '';
  public isAssetActiveFormatted: string = '';


  constructor(obj?: AssetSpace) {
    this.id = obj && obj.id || '';
    this.identifier = obj && obj.identifier || '';
    this.assetType = obj && obj.assetType || '';
    this.isActive = obj && obj.isActive || false;
    this.facilitySystem = obj && obj.facilitySystem || '';
    this.facilitySubsystem = obj && obj.facilitySubsystem || '';
    this.assemblyCategory = obj && obj.assemblyCategory || '';
    this.nomenclature = obj && obj.nomenclature || '';
    this.otherLocation = obj && obj.otherLocation || '';
    this.isAssetActiveFormatted = obj && obj.isAssetActiveFormatted || '';
  }
}

