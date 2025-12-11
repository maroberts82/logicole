import {FundingSourceFieldConfig} from './funding-source-field-config.model';

export class FinancialSystem {
  public id: string;
  public name: string;
  public description: string;
  public status: string;
  public fields: Array<FundingSourceFieldConfig> = [];


  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.description = obj && obj.description;
    this.status = obj && obj.status;
    this.fields = obj && obj.fields;

  }
}
