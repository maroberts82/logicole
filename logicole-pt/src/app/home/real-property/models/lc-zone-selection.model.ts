import {Zone} from '../space/models/zone.model';

export class LcZoneSelection extends Zone {
  public isRecordActiveFormatted: string;
  public selected: boolean;

  constructor(obj?: LcZoneSelection) {
    super(obj);
    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.selected = obj && obj.selected || false;
  }
}
