import {SpaceType} from './space-type.model';

export class RoomCodeDropdown {
  public optionValue: string;
  public code: string;
  public roomType: SpaceType;

  constructor(obj?: RoomCodeDropdown) {
    this.optionValue = obj && obj.optionValue || null;
    this.code = obj && obj.code || null;
    this.roomType = obj && obj.roomType || new SpaceType();
  }
}
