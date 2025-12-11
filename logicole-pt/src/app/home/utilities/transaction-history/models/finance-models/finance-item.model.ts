import {Product} from '@lc-app-models';
import {Item} from '../../../../catalog/models/item.model';
import {Catalog} from '../../../../catalog/models/catalog.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {FmFinanceItem} from './fm-finance-item.model';

export class FinanceItem {
  public quantity: number;
  public amount: number;
  public documentNumber: string;
  public lineNumber: number;
  public fiscalYear: number;
  public product: Product;
  public item: Item;
  public isReimbursable: boolean;
  public isReversal: boolean;
  public isStocked: boolean;
  public customerItemSourcing: Catalog;
  public commodityCodeRef: CommodityCodeRef;
  public fmFinanceItem: FmFinanceItem;

  constructor(obj?: FinanceItem) {
    this.quantity = obj && obj.quantity || 0;
    this.amount = obj && obj.amount || null;
    this.documentNumber = obj && obj.documentNumber || '';
    this.lineNumber = obj && obj.lineNumber || 0;
    this.fiscalYear = obj && obj.fiscalYear || 0;
    this.product = obj && obj.product || new Product();
    this.item = obj && obj.item || new Item();
    this.isReimbursable = obj && obj.isReimbursable || false;
    this.isReversal = obj && obj.isReversal || false;
    this.isStocked = obj && obj.isStocked || false;
    this.customerItemSourcing = obj && obj.customerItemSourcing || new Catalog();
    this.fmFinanceItem = obj && obj.fmFinanceItem || new FmFinanceItem();
  }
}
