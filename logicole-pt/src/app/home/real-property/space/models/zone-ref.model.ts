import {ZoneTypeRef} from './zone-type-ref.model';

export class ZoneRef {
  public id: string;
  public name: string;
  public description: string;
  public zoneTypeRef: ZoneTypeRef;
  public hashValue: number;

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.zoneTypeRef = obj && obj.zoneTypeRef || new ZoneTypeRef();
    this.hashValue = obj && obj.hashValue || 0;

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}

