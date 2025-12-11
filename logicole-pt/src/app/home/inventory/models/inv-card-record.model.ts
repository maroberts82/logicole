import {InvRecord} from './inv-record.model';

export class InvCardRecord {
  public selected: boolean;
  public record: InvRecord;

  constructor(obj?: any);
  constructor(obj: InvCardRecord) {
    this.selected = obj && obj.selected || false;
    this.record = obj && obj.record || new InvRecord();
  }
}
