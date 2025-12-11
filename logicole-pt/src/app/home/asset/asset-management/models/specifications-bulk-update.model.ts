import {Specifications} from './specifications.model';

export class SpecificationsBulkUpdate {
  public updateAction: string;
  public specification: Specifications;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.specification = (obj && obj.hasOwnProperty('specification')) ? obj.specification : new Specifications();
  }
}
