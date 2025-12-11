import {Component, OnInit} from '@angular/core';
import {PrintService} from '@lc-common-components';
import {PickListReportComponent} from '../pick-list-report/pick-list-report.component';
import {Transition} from '@uirouter/core';
import {PicklistMultipleReportsComponent} from '../../reprint-picklist/picklist-multiple-reports/picklist-multiple-reports.component';
import {PickListReprintReportComponent} from '../../reprint-picklist/pick-list-reprint-report/pick-list-reprint-report.component';
import {PicklistManagementService} from '../services/picklist-management.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RawParams} from '@uirouter/core/lib-esm';
import {RouteConstants, RouteInfo} from '@lc-constants/*';

@Component({
  selector: 'lc-pick-list-print',
  templateUrl: './pick-list-print.component.html'
})
export class PickListPrintComponent implements OnInit {

  public goPrint: boolean = false;
  private component: string = '';
  public reprintComponent: boolean = false;
  public routeBackInfo: {routeInfo: RouteInfo, data: RawParams} = {routeInfo: null, data: null};

  constructor(public printService: PrintService,
              public picklistManagementService: PicklistManagementService,
              private transition: Transition) {
  }

  public ngOnInit() {
    this.printService.setDocumentFooter('');
    const params = this.transition.params();
    if (params) {
      this.goPrint = params.goPrint;
      this.component = params.component;
      this.routeBackInfo.routeInfo = RouteConstants.FULFILLMENT_ORDER_FULFILLMENT;
      this.routeBackInfo.data = {fulfillmentManagementActiveTab: params.fulfillmentManagementActiveTab};
    }
    if (this.component === 'PickListReprintReportComponent' || this.component === 'PicklistMultipleReportsComponent') {
      this.printService.displayDocument('Confirmed Pick List Report');
      this.printService.setReportComponent(PickListReprintReportComponent);
      this.reprintComponent = true;
    } else {
      this.component = 'PickListReportComponent';
      this.printService.displayDocument('Pick List Report');
      this.printService.setDocumentFooter('Picked By: ________________________________');
      this.printService.setReportComponent(PickListReportComponent);
      this.reprintComponent = false;
    }

    if (this.reprintComponent) {
      this.component === 'PicklistMultipleReportsComponent'
        ? this.printService.setReportComponent(PicklistMultipleReportsComponent)
        : this.printService.setReportComponent(PickListReprintReportComponent);
    }
  }
}
