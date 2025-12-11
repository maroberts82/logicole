import {Zone} from '../../../real-property/space/models/zone.model';
import {TextValue} from '../../../../models/text-value.model';

export class ZonesBulkUpdate {
  public updateAction: string;
  public zoneId: string;

  // PT Only
  public zoneOption: TextValue;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.zoneId = obj && obj.zoneId || '';
    this.zoneOption = (obj && obj.hasOwnProperty('zoneOption')) ? obj.zoneOption : new TextValue();
  }
}
