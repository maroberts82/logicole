import {FacilityRef} from '../../models/facility-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {COBieImportBase} from './cobie-import-base.model';

export class COBieFloorImportSummary extends COBieImportBase {
  public id: string = '';
  public cobieFloorName: string = '';
  public floorCategory: string = '';
  public floorElevation: string = '';
  public floorHeight: string = '';
  public floorDescription: string = '';

  public siteRef: SiteRef = null;
  public facilityRef: FacilityRef = null;

  // PT ONLY
  public selected: boolean = false;

  constructor(obj?: COBieFloorImportSummary) {
    super(obj);
    this.id = obj && obj.id || '';
    this.cobieFloorName = obj && obj.cobieFloorName || '';
    this.floorCategory = obj && obj.floorCategory || '';
    this.floorElevation = obj && obj.floorElevation || '';
    this.floorHeight = obj && obj.floorHeight || '';
    this.floorDescription = obj && obj.floorDescription || '';
    this.siteRef = obj && obj.siteRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.selected = obj && obj.selected || false;
  }
}
