import {Component, Input, OnInit} from '@angular/core';
import { Subject } from 'rxjs';
import {DeliveryList} from '../../../models/delivery-list.model';
import {DeliveryListItem} from '../../../models/delivery-list-item.model';
import {DeliverylistManagementService} from '../../services/deliverylist-management.service';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-delivery-list-report',
  templateUrl: './delivery-list-report.component.html',
  styles: []
})
export class DeliveryListReportComponent implements OnInit {

  @Input() public deliveryListId: string = '';
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public gettingData = true;

  public deliveryList: DeliveryList;


  public shipAddress: string;

  constructor(public deliverylistManagementService: DeliverylistManagementService) {
  }

  public ngOnInit() {
    this.loadData(this.deliveryListId ? this.deliveryListId : this.deliverylistManagementService.deliveryListId);
  }

  private loadData(deliveryListId: string) {
    this.gettingData = true;
    this.deliverylistManagementService.getDeliveryListDataById(deliveryListId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(dList => {
        this.deliveryList = dList;
        this.gettingData = false;
        // this.setShippingAddressDisplay(dList);
        this.deliveryList.barcodeValue = this.deliveryList.name.substring(8);
      });
  }

  public trackActiveData(index: number, data: DeliveryListItem) {
    return data.id;
  }

/*  private setShippingAddressDisplay(deliveryList: DeliveryList) {
    const newLine = '\n';
    if (deliveryList.shippingAddress) {
      this.shipAddress = deliveryList.shippingAddress.title + newLine;
      this.shipAddress += deliveryList.shippingAddress.line1 + newLine;
      this.shipAddress += deliveryList.shippingAddress.line2 + newLine;
      this.shipAddress += deliveryList.shippingAddress.city + newLine;
      this.shipAddress += deliveryList.shippingAddress.state + newLine;
      this.shipAddress += deliveryList.shippingAddress.zip + newLine;
      this.shipAddress += deliveryList.shippingAddress.country;
    }

  }*/
}
