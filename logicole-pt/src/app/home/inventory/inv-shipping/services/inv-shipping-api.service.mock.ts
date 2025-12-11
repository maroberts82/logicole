import {Observable, of} from 'rxjs';
import {InvShipper} from '../models/inv-shipper.model';

export class InvShippingApiServiceMock {

  public getShipments() {
    return of();
  }

  public getShipmentById(id: string) {
    return of();
  }

  public getInShipments() {
    return of();
  }

  public getOutShipments() {
    return of();
  }

  public getShippers() {
    return of( new Array<InvShipper>());
  }

  public getShipperById(id: string) {
    return of();
  }

  public getShipperByName(name: string) {
    return of();
  }

  public getSelectedShipper(): Observable<InvShipper> {
    return of( new InvShipper());
  }

}
