import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvShipment} from '../models/inv-shipment.model';
import {InvShipper} from '../models/inv-shipper.model';
import {InvShipmentItem} from '../models/inv-shipment-item.model';
import {InvShipmentTrackingHistoryEvent} from '../models/inv-shipment-tracking-history-event.model';
import {InvShippingApiService} from './inv-shipping-api.service';

@Injectable(
  {providedIn: 'root'}
)
export class InvShippingService {

  private selectedShipment: InvShipment;
  private selectedShipper: InvShipper;
  private selectedShipmentItem: InvShipmentItem;

  constructor(private logger: LoggerService,
              private invShippingApiService: InvShippingApiService) {
    this.logger.debug(`starting InvShippingService`);
  }

  public getInShipments(): Observable<InvShipment[]> {
    this.logger.debug(`InvShippingService getInShipments()`);
    return this.invShippingApiService.getInShipments();
}

  public getSelectedShipment(): InvShipment {
    return this.selectedShipment;
  }

  public setSelectedShipment(value: InvShipment) {
    // this.logger.debug(`saved this.selectedOutShipment = ${JSON.stringify(this.selectedShipment)}`);
    this.selectedShipment = value;
  }

  public getOutShipments(): Observable<InvShipment[]> {
    // this.logger.debug(`InvShippingService getOutShipments()`);
    return this.invShippingApiService.getOutShipments();
  }

  public getSelectedShipper(): InvShipper {
    return this.selectedShipper;
  }

  public setSelectedShipper(value: InvShipper) {
    // this.logger.debug(`saved this.selectedShipper = ${JSON.stringify(value)}`);
    this.selectedShipper = value;
    if (this.selectedShipment && this.selectedShipment.shipperName === null) {
      this.selectedShipment.shipperName = value.name;
    }
  }

  public getShippers(): Observable<InvShipper[]> {
    this.logger.debug(`InvShippingService getShippers()`);
    return this.invShippingApiService.getShippers();
  }

  public getShipper(name: string): Observable<InvShipper> {
    this.logger.debug(`InvShippingService getShipper('${name}')`);
    return this.invShippingApiService.getShipperByName(name);
  }

  public getSelectedShipmentItem(): InvShipmentItem {
    return this.selectedShipmentItem;
  }

  public setSelectedShipmentItem(value: InvShipmentItem) {
    this.selectedShipmentItem = value;
    // this.logger.debug(`saved this.selectedShipmentItem = ${JSON.stringify(this.selectedShipmentItem)}`);
  }

  public getShipmentItems(): InvShipmentItem[] {
    return this.selectedShipment.shipmentItems;
  }

  public getShipmentTrackingHistoryEvents(): InvShipmentTrackingHistoryEvent[] {
    return this.selectedShipment.trackingHistory;
  }
}
