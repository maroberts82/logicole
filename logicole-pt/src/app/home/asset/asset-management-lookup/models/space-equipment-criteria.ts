import {OrganizationRef} from '@lc-app-models';

export class SpaceEquipmentCriteria {
  public id: string;
  public jsn: string;
  public contentName: string;
  public roomCode: string;
  public roomName: string;
  public quantity: number;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.jsn = obj && obj.jsn;
    this.contentName = obj && obj.contentName;
    this.roomCode = obj && obj.roomCode;
    this.roomName = obj && obj.roomName;
    this.quantity = obj && obj.quantity;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
