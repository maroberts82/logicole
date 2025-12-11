import {ReferenceDocument} from './reference-document.model';

export class ReferenceBulkUpdate {
  public updateAction: string;
  public referenceDocument: ReferenceDocument;
  public updatedReferenceDocument: ReferenceDocument;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.referenceDocument = (obj && obj.hasOwnProperty('referenceDocument')) ? obj.referenceDocument : new ReferenceDocument();
    this.updatedReferenceDocument = (obj && obj.hasOwnProperty('updatedReferenceDocument')) ? obj.updatedReferenceDocument : new ReferenceDocument();
  }
}
