import {InvDestructionMethod} from '../models/inv-destruction-method.model';
import {InvRecord} from '../models/inv-record.model';
import {InvAccountabilityRecord} from '../models/inv-accountability-record.model';
import {InvReturn} from '../inv-return/models/inv-return.model';
import { of } from 'rxjs';

export class AccountabilityServiceMock {

  // Acct
  public getAccountabilityLogsByItemLocationId(itemLocationId: string) {
    return [];
  }

  // Acct
  public getDestructionMethods() {
    return [];
  }

  // Acct
  public getGainTypes() {
    return [];
  }

  // Acct
  public getLossTypes() {
    return [];
  }

  // Acct
  public recordCommercialReturn(accountabilityRecord: InvAccountabilityRecord) {
    return of(new InvReturn());
  }

  // Acct
  public recordCustomerReturn(accountabilityRecord: InvAccountabilityRecord) {
    return 0;
  }

  // Acct
  public recordDestruction(accountabilityRecord: InvAccountabilityRecord) {
    return 0;
  }

  // Acct
  public recordGain(accountabilityRecord: InvAccountabilityRecord) {
    return 0;
  }

  // Acct
  public recordLoss(accountabilityRecord: InvAccountabilityRecord) {
    return 0;
  }

  // Acct
  public recordTransfer(accountabilityRecord: InvAccountabilityRecord) {
    return of(new InvRecord());
  }

  // Acct
  public retrieveDestructionMethods() {
    return of([new InvDestructionMethod()]);
  }

  // Acct
  public retrieveGainTypes() {
  }

  // Acct
  public retrieveLossTypes() {
  }


}



