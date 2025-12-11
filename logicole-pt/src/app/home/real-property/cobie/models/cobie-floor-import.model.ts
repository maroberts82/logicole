import {COBieImportBase} from './cobie-import-base.model';

export class COBieFloorImport extends COBieImportBase {
  public cobieFloorName: string = '';
  public floorCategory: string = '';
  public floorDescription: string = '';
  public floorElevation: number = null;
  public floorHeight: number = null;

  constructor(obj?: COBieFloorImport) {
    super(obj);
    this.cobieFloorName = obj && obj.cobieFloorName || '';
    this.floorCategory = obj && obj.floorCategory || '';
    this.floorDescription = obj && obj.floorDescription || '';
    this.floorElevation = obj && obj.floorElevation || null;
    this.floorHeight = obj && obj.floorHeight || null;
  }
}
