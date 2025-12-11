import {ETransactionType} from './e-transaction-type';

export class AreaType {
  public type: ETransactionType;
  public area: string;

  constructor (eTransactionType: ETransactionType, area: string) {
    this.type = eTransactionType;
    this.area = area;
  }

}
