import {Room} from './space.model';

export class RoomRecordAudit {
  public roomId: string = '';
  public lastAuditDate: Date;
  public lastAuditBy: string;

  constructor(obj?: Room) {
    this.roomId = obj && obj.id || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';
  }
}
