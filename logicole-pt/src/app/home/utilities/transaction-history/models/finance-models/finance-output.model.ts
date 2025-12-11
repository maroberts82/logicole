import {Commitment} from './commitment.model';
import {Credit} from './credit.model';
import {Expense} from './expense.model';
import {NSale} from './nsale.model';
import {Obligation} from './obligation.model';
import {RSale} from './rsale.model';
import {Surcharge} from './surcharge.model';

export class FinanceOutput {
  public commitment: Commitment;
  public credit: Credit;
  public expense: Expense;
  public nSale: NSale;
  public obligation: Obligation;
  public rSale: RSale;
  public surcharge: Surcharge;

  constructor(obj?: FinanceOutput) {
    this.commitment = obj && obj.commitment || new Commitment();
    this.credit = obj && obj.credit || new Credit();
    this.expense = obj && obj.expense || new Expense();
    this.nSale = obj && obj.nSale || new NSale();
    this.obligation = obj && obj.obligation || new Obligation();
    this.rSale = obj && obj.rSale || new RSale();
    this.surcharge = obj && obj.surcharge || new Surcharge();
  }
}
