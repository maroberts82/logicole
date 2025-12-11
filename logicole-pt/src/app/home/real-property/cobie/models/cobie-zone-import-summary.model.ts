import {COBieImportBase} from './cobie-import-base.model';
import {FacilityRef} from '../../models/facility-ref.model';

export class COBieZoneImportSummary extends COBieImportBase {
  public id: string = '';
  public zoneName: string = '';
  public zoneCategory: string = '';
  public zoneDescription: string = '';

  public roomNumbers: string[] = [];
  public facilityRef: FacilityRef = null;

  // PT ONLY
  public selected: boolean = false;

  constructor(obj?: COBieZoneImportSummary) {
    super(obj);
    this.id = obj && obj.id || '';
    this.zoneName = obj && obj.zoneName || '';
    this.zoneCategory = obj && obj.zoneCategory || '';
    this.zoneDescription = obj && obj.zoneDescription || null;
    this.roomNumbers = obj && obj.roomNumbers || [];
    this.facilityRef = obj && obj.facilityRef || null;
    this.selected = obj && obj.selected || false;
  }
}
