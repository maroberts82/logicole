import {Assemblage} from '../models/assemblage.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';

export class AssemblageFundsServiceMock {

  constructor() { }

  hasFunding(assemblage: Assemblage): boolean {
    return true;
  }

  mapExpenseCentersDisplayText(ref: FundingNodeRef) {
    const fund: FundingNodeRef[] = [];
    return fund;
  }
}
