import {InvPackageUnit} from './inv-package-unit.model';

export class ItemQuantity {
  public onHandQuantity: number;
  public onHandUnit: InvPackageUnit;

  constructor(obj?: any);
  constructor(obj: ItemQuantity) {
    this.onHandQuantity = obj && obj.onHandQuantity || 0;
    this.onHandUnit = obj && obj.onHandUnit || new InvPackageUnit('', 0, '');
  }
}
