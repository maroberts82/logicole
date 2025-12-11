import {Standards} from '../../../work-orders/models/standards.model';

export class StandardsBulkUpdate {
  public updateAction: string;
  public standards: Standards;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.standards = (obj && obj.hasOwnProperty('standards')) ? obj.standards : new Standards();
  }
}
