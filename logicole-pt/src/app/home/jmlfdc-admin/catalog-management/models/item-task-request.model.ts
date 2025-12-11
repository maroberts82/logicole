import { ItemTaskRequestDetail } from './item-task-request-detail.model'

export class ItemTaskRequest {
  public id: string;
  public requestName: string;
  public pkiDn: string;
  public requestDate: Date;
  public requestType: string;
  public argumentList: Array<string>;
  public status: string;
  public details: Array<ItemTaskRequestDetail>;

  // PT Only
  public selected: boolean = false;
  public showDetails: boolean = false;

  constructor(obj?: ItemTaskRequest) {
    this.id = obj && obj.id;
    this.requestName = obj && obj.requestName;
    this.pkiDn = obj && obj.pkiDn;
    this.requestDate = obj && obj.requestDate;
    this.requestType = obj && obj.requestType;
    this.status = obj && obj.status;
    this.argumentList = obj && obj.argumentList || [];
    this.details = obj && obj.details || [];
  }
}
