import {Zone} from '../../space/models/zone.model';

export class RequirementZone extends Zone {
  public isRecordActiveFormatted: string;
  public selected: boolean;

  constructor(obj?: RequirementZone) {
    super();
    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.selected = obj && obj.selected || false;
  }
}
