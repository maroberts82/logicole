import {Floor} from '../../real-property/space/models/floor.model';

export class FloorRooms {
  public workOrderId: string;
  public facilityId: string;
  public floor: Floor;
  public roomNumbers: string[];
}
