import {DueOut} from './dueout.model';

export class FulfillmentRecord {
  public enterpriseProductIdentifier: string;
  public packageUnitDescription: string;
  public productDescription: string;
  public availableInventoryQuantity: number;
  public onHandQuantity: number;
  public buyerGroups: Array<DueOut>;

  // PT Only
  public selected: boolean;
  // needed for table wrapper to sort/filter the nested array buyerGroup's properties
  public priorityCodeForViewSort: string;

  constructor(obj?: FulfillmentRecord) {
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.productDescription = obj && obj.productDescription || '';
    this.availableInventoryQuantity = obj && obj.availableInventoryQuantity || null;
    this.onHandQuantity = obj && obj.onHandQuantity || null;
    this.buyerGroups = obj && obj.buyerGroups || [];

    this.selected = obj && obj.selected || false;
    this.priorityCodeForViewSort = obj && obj.priorityCodeForViewSort || '';
  }
}

