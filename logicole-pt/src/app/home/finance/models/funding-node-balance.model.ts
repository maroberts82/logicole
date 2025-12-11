import {Balances} from './balances.model';
import {FundingNodeRef} from './funding-node-ref.model';

export class FundingNodeBalance {

  public ref: FundingNodeRef = new FundingNodeRef();
  public balances: Balances = new Balances();

  constructor(obj?: FundingNodeBalance) {
    this.ref = obj && obj.ref || null;
    this.balances = obj && obj.balances || null;
  }
}
