import {Room} from './space.model';
import {FacilityRef} from '../../models/facility-ref.model';
import {FloorRef} from './floor-ref.model';
import {ZoneRef} from './zone-ref.model';

export class RoomHeader {
  public roomId: string = '';
  public facilityRef: FacilityRef;
  public identifier: string = '';
  public localName: string = '';
  public localNumber: string = '';
  public floorRef: FloorRef;
  public zoneRefs: ZoneRef[] = [];
  public isRecordActive: boolean = false;

  constructor(obj?: Room) {
    this.roomId = obj && obj.id || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.identifier = obj && obj.identifier || '';
    this.localName = obj && obj.localName || '';
    this.localNumber = obj && obj.localNumber || '';
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.isRecordActive = obj && obj.isRecordActive || false;

    if (obj && obj.zoneRefs) {
      this.zoneRefs = [];
      for (let i = 0; i < obj.zoneRefs.length; i++) {
        this.zoneRefs.push(new ZoneRef(obj.zoneRefs[i]));
      }
    } else {
      this.zoneRefs = [];
    }
  }
}
