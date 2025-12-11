import {InvReturnStatusRef} from './inv-return-status-ref.model';

export class InvReturnHistoryEvent {
  public updatedBy: string;
  public updatedDate: string;
  public updatedStatusRef: InvReturnStatusRef;

  constructor(obj?: InvReturnHistoryEvent) {
    this.updatedBy = obj && obj.updatedBy || '';
    this.updatedDate = obj && obj.updatedDate || '';
    if (obj && obj.updatedStatusRef) {
      this.updatedStatusRef = new InvReturnStatusRef(obj.updatedStatusRef);
    } else {
      this.updatedStatusRef = new InvReturnStatusRef();
    }
  }
}
