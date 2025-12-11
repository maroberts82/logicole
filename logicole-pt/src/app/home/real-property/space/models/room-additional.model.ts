import {Room} from './space.model';
import {TagRef} from '../../../../models/tag-ref.model';

export class RoomAdditional {
  public roomId: string = '';
  public tagRefList: Array<TagRef> = [];
  public signageName: string = '';
  public isVacant: boolean = false;

  constructor(obj?: Room) {
    this.roomId = obj && obj.id || '';
    this.tagRefList = obj && obj.tagRefList || [];
    this.signageName = obj && obj.signageName || '';
    this.isVacant = obj && obj.isVacant || false;
  }
}
