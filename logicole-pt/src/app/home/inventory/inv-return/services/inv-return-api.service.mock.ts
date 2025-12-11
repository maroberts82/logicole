import {Observable, of} from 'rxjs';
import {InvReturn} from '../models/inv-return.model';
import {InvShipper} from '../../inv-shipping/models/inv-shipper.model';

export class InvReturnApiServiceMock {


  public cancelReturn(invReturn: InvReturn) {
    return of();
  }

  public completeReturn(invReturn: InvReturn) {
    return of();
  }

  public getDestructionMethods() {
    return of();
  }

  public getReturnById(id: String) {
    return of();
  }

  public getReturnsByOrgId(orgId: String) {
    return of(new Array<InvReturn>());
  }

  public getReturnTypes() {
    return of();
  }

  public saveReturnInfo(ivnReturn: InvReturn) {
    return of();
  }

  public saveReturnPickupInfo(invReturn: InvReturn) {
    return of();
  }

  public saveReturnDispositionInfo(invReturn: InvReturn, type: string) {
    return of();
  }

  public getSelectedReturn():  Observable<InvReturn> {
    return of( new InvReturn());
  }

}
