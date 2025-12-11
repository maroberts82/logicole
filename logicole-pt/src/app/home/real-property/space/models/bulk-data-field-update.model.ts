import {BulkFieldUpdateValue} from './bulk-field-update-value.model';

export class BulkDataFieldUpdate {
  public dataName: string = '';
  public dataValues: BulkFieldUpdateValue[] = [];

  constructor(obj?: BulkDataFieldUpdate) {
    this.dataName = obj && obj.dataName || '';
    if (obj && obj.dataValues) {
      this.dataValues = [];
      for (let i = 0; i < obj.dataValues.length; i++) {
        this.dataValues.push(obj.dataValues[i]);
      }
    } else {
      this.dataValues = [];
    }
  }
}
