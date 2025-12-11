import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {InvShipper} from '../models/inv-shipper.model';
import {InvShippingService} from '../services/inv-shipping.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-inv-shippers',
  templateUrl: './inv-shippers.component.html'
})
export class InvShippersComponent implements OnInit {

  public shippers: InvShipper[];

  @ViewChild('shipperWrapperComponent', { static: true })
  public shipperWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'shippersWrapper',
    title: 'Shippers',
    dataFields: [
      {name: 'name', label: 'Shipper', sortable: true, filterable: true, exportable: true},
      {name: 'shipperPointOfContact.firstName', label: 'First Name', sortable: true, filterable: true, exportable: true},
      {name: 'shipperPointOfContact.lastName', label: 'LastName', sortable: true, filterable: true, exportable: true},
      {name: 'shipperPhone', label: 'Phone', sortable: true, filterable: true, exportable: true},
      {name: 'shipperPointOfContact.email', label: 'Email', sortable: true, filterable: true, exportable: true},
      {name: 'shipperUrl', label: 'URL', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'active', sortable: true, filterable: true, exportable: true},

    ],
    exportSettings: {
      columns: [
        {header: 'Shipper', fieldName: 'name' },
        {header: 'First Name', fieldName: 'shipperPointOfContact.firstName' },
        {header: 'LastName', fieldName: 'shipperPointOfContact.lastName' },
        {header: 'Phone', fieldName: 'shipperPhone' },
        {header: 'Email', fieldName: 'shipperPointOfContact.email' },
        {header: 'URL', fieldName: 'shipperUrl' },
        {header: 'active', fieldName: 'isActive' },


      ],
      generateHeaders: true,
      fileName: 'shippers',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };


  constructor(private logger: LoggerService,
              private invShippingService: InvShippingService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.getShippers();
  }

  public goToInventoryShipping(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPING);
  }

  private getShippers(): void {
    this.invShippingService.getShippers()
      .subscribe((shippers) => {
          this.shippers = shippers;
        }
      );
  }

  public goToAddShipper() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPER_ADD);
  }

  public lcGridGoToRowDetails(row) {
    // this.logger.debug(`goToShipperDetails row = ${JSON.stringify(row)}`);
    this.invShippingService.setSelectedShipper(row);
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPER_DETAILS);
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
    this.getShippers();
  }

  public trackShippers(index: number, record: InvShipper) {
    return record.id;
  }

  public populateDataWrapper() {
    this.shipperWrapperComponent.populateDataList(this.shippers);
  }

  public dataDisplayUpdated(data: InvShipper[]): void {
    if (data && data.length > 0) {
      this.shippers = data || [];
    }
  }

}
