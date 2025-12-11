import {ZoneRef} from '../../real-property/space/models/zone-ref.model';

export class ImpactArea {
  public id: string;
  public zoneRef: ZoneRef;
  public pointOfContact: string;
  public date: Date;

  public impactAreaRequired: boolean;
  public isMarkedForDelete: boolean;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.date = obj && obj.date;
    this.pointOfContact = obj && obj.pointOfContact || '';
    this.zoneRef = obj && obj.zoneRef || new ZoneRef();

    this.impactAreaRequired = obj && obj.impactAreaRequired || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
