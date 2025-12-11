import {COBieImportBase} from './cobie-import-base.model';

export class COBieZoneImport extends COBieImportBase {
  public zoneName: string = '';
  public zoneCategory: string = '';
  public spaceNames: string = '';
  public zoneDescription: string = '';

  constructor(obj?: COBieZoneImport) {
    super(obj);
    this.zoneName = obj && obj.zoneName || '';
    this.zoneCategory = obj && obj.zoneCategory || '';
    this.spaceNames = obj && obj.spaceNames || '';
    this.zoneDescription = obj && obj.zoneDescription || null;
  }
}
