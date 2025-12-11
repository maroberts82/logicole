import {RoomPhone} from './room-phone.model';

export class RoomCommunication {
  public roomId: string = '';
  public phones: RoomPhone[] = [];

  constructor(obj?: RoomCommunication) {
    this.roomId = obj && obj.roomId || '';
    if (obj && obj.phones) {
      this.phones = [];
      for (let i = 0; i < obj.phones.length; i++) {
        this.phones.push(obj.phones[i]);
      }
    } else {
      this.phones = [];
    }
  }
}
