import { Component, OnInit } from '@angular/core';
import {PrintService} from '@lc-common-components';
import {DeliveryListReportComponent} from '../delivery-list-report/delivery-list-report.component';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {RawParams} from '@uirouter/core/lib-esm';
import {Transition} from '@uirouter/core';
import {DeliveryListMultipleReportsComponent} from '../../delivery-list-multiple-reports/delivery-list-multiple-reports.component';

@Component({
  selector: 'lc-delivery-list-print',
  templateUrl: './delivery-list-print.component.html'
})
export class DeliveryListPrintComponent implements OnInit {

  public goPrint: boolean = false;
  private component: string = '';
  public printComponent: boolean = false;
  public routeBackInfo: {routeInfo: RouteInfo, data: RawParams} = {routeInfo: null, data: null};

  constructor(public printService: PrintService,
              private transition: Transition) { }

  public ngOnInit() {
    this.printService.setDocumentFooter('');
    const params = this.transition.params();
     if (params) {
       this.goPrint = params.goPrint;
       this.component = params.component;
       this.component === 'DeliveryListMultipleReportsComponent'
         ? this.printService.setReportComponent(DeliveryListMultipleReportsComponent)
         : this.printService.setReportComponent(DeliveryListReportComponent);
      this.routeBackInfo.routeInfo = RouteConstants.FULFILLMENT_ORDER_FULFILLMENT;
      this.routeBackInfo.data = {fulfillmentManagementActiveTab: params.fulfillmentManagementActiveTab};
     }
    this.printService.displayDocument('Delivery List');
    this.printService.setDocumentFooter('Issued By: ________________________________ Received By: ________________________________');
    if (this.component === 'DeliveryListMultipleReportsComponent') {
      this.printService.setReportComponent(DeliveryListMultipleReportsComponent);
    } else {
      this.printService.setReportComponent(DeliveryListReportComponent);
    }
  }

}
