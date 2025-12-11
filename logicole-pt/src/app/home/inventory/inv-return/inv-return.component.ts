import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {InvReturnService} from './services/inv-return.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InvReturn} from './models/inv-return.model';
import {LocationService} from '../services/location.service';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'inv-return',
  templateUrl: './inv-return.component.html'
})
export class InvReturnComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventoryReturnWrapperComponent', { static: true })
  public inventoryReturnWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'inventoryReturnsWrapper',
    title: 'Inventory Returns',
    dataFields: [
      {name: 'itemId', label: 'Item ID', sortable: true, filterable: true, exportable: true},
      {name: 'longItemDescription', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'itemLocationName', label: 'Location', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfInventory', label: 'Unit of Measure', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfInventoryPrice', label: 'Unit of Measure Price', sortable: true, filterable: true, exportable: true},
      {name: 'callNumber', label: 'Call Number', sortable: true, filterable: true, exportable: true},
      {name: 'returnQuantity', label: 'Return Quantity', sortable: true, filterable: true, exportable: true},
      {name: 'returnStatusRef.name', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'returnReason', label: 'Reason', sortable: true, filterable: true, exportable: true},

    ],
    exportSettings: {
      columns: [
        {header: 'Item ID', fieldName: 'itemId'},
        {header: 'Description', fieldName: 'longItemDescription' },
        {header: 'Location', fieldName: 'itemLocationName' },
        {header: 'Unit of Measure', fieldName: 'unitOfInventory' },
        {header: 'Unit of Measure Price', fieldName: 'unitOfInventoryPrice' },
        {header: 'Call Number', fieldName: 'callNumber' },
        {header: 'Return Quantity', fieldName: 'returnQuantity'},
        {header: 'Status', fieldName: 'returnStatusRef.name'},
        {header: 'Reason', fieldName: 'returnReason'},



      ],
      generateHeaders: true,
      fileName: 'Manage_Return_Items',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };


  constructor(private logger: LoggerService,
              public invReturnService: InvReturnService,
              private locationService: LocationService,
              private loginService: LoginService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.locationService.getCurrentUserInventorySystem()
      .pipe(takeUntil(this.destroy$))
      .subscribe((invOwner) => {
      this.locationService.setSelectedSystem(invOwner);
      if (invOwner) {
        this.getReturns();
      }
    });
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
    this.getReturns();
  }

  private getReturns(): void {
    this.invReturnService.refreshReturns();
  }

  public lcGridGoToRowDetails(row) {
    // this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invReturnService.setSelectedReturn(row);
    if (row.returnStatusRef.name === 'Ready for Pickup') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_PICKUP_DETAILS);
    } else if (row.returnStatusRef.name === 'Disposition Pending') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_ACTION_TYPE_DETAILS);
    } else if (row.returnStatusRef.name === 'Final Review') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_FINAL_REVIEW);
    } else if (row.returnStatusRef.name === 'Complete') {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_COMPLETE);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_FINAL_REVIEW);
    }
  }


  public trackInventoryReturns(index: number, record: InvReturn) {
    return record.id;
  }

  public populateDataWrapper() {
    this.inventoryReturnWrapperComponent.populateDataList(this.invReturnService.invReturns);
  }

  public dataDisplayUpdated(data: InvReturn[]): void {
    if (data && data.length > 0) {
      this.invReturnService.invReturns = data || [];
    }
  }

}
