import {OrganizationRef} from '@lc-app-models';

export class AuthoritativeSpaceEquipmentCriteria {
  public id: string;
  public jsn: string;
  public contentName: string;
  public roomCode: string;
  public roomName: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.jsn = obj && obj.jsn;
    this.contentName = obj && obj.contentName;
    this.roomCode = obj && obj.roomCode;
    this.roomName = obj && obj.roomName;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
