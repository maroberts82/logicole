import {Injectable} from '@angular/core';
import {Assemblage} from '../models/assemblage.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';

@Injectable({
  providedIn: 'root'
})
export class AssemblageFundsService {

  constructor() { }

  hasFunding(assemblage: Assemblage): boolean {
    return assemblage.expenseCenter && assemblage.expenseCenter.name && assemblage.expenseCenter.name.length > 0;
  }

  mapExpenseCentersDisplayText(ref: FundingNodeRef) {
    return {
      ...ref,
      displayText: `${ref.name}`
    };
  }
}
