import {Note} from '@lc-app-models';

export class CatalogNote extends Note {
  public associatedRecordId: string;

  // PT only
  public firstAndLastName: string;

  constructor(obj?: CatalogNote) {
    super(obj);
    this.associatedRecordId = obj && obj.associatedRecordId || '';
    this.firstAndLastName = obj && obj.firstName + ' ' + obj.lastName || '';
  }
}
