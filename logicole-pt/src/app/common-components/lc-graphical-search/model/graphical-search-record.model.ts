import {FacilityRef} from '../../../home/real-property/models/facility-ref.model';
import {Room} from '../../../home/real-property/space/models/space.model';
import {FloorRef} from '../../../home/real-property/space/models/floor-ref.model';
import {SiteRef} from '../../../home/real-property/models/site-ref.model';

export class GraphicalSearchRecord {

  public siteRef: SiteRef = null;
  public facilityRef: FacilityRef = null;
  public floorRef: FloorRef = null;
  public roomList: Array<Room> = [];
  public numberOfRooms: number = 0;
  public floorPlanName: string = '';

  constructor(obj?: GraphicalSearchRecord) {
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.roomList = obj && obj.roomList || [];
    this.numberOfRooms = obj && obj.numberOfRooms || 0;
    this.floorPlanName = obj && obj.floorPlanName || '';
  }
}
