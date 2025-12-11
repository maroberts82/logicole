import {Component, OnInit, ViewChild} from '@angular/core';
import {FulfillmentActivityService} from './services/fulfillment-activity.service';
import {FulfillmentActivity} from '../models/fulfillment-activity.model';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {LocationService} from '../../inventory/services/location.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';


@Component({
  selector: 'lc-fulfillment-activity',
  templateUrl: './fulfillment-activity.component.html'
})
export class FulfillmentActivityComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public loadingActivity: boolean = false;
  public fulfillmentActivity: Array<FulfillmentActivity> = [];
  public fieldToSearch: any;
  public searchFields = [
    {field: '', label: 'All Fields'},
    {field: 'productDescription', label: 'Product'},
    {field: 'buyerRef.name', label: 'Customer'},
    {field: 'documentNumber', label: 'Document #'}
  ];
  public defaultSortField = 'lastUpdatedDate';
  public sortFields = [
    {name: 'lastUpdatedDate', label: 'Date Updated'},
    {name: 'productDescription', label: 'Product'},
    {name: 'buyerRef.name', label: 'Customer'}
  ];
  public searchingForOwners: boolean = false;
  public sortOrder: string;

  @ViewChild('fulfillmentActivityWrapper')
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'fulfillmentActivityWrapper',
    title: 'Fulfillment Activity',
    titleIcon: 'fas fa-people-carry',
    dataFields: [
      {label: 'Product', name: 'productDescription', sortable: true, filterable: true},
      {label: 'Item ID', name: 'enterpriseProductIdentifier', sortable: true, filterable: true},
      {label: 'Document #', name: 'documentNumber', sortable: true, filterable: true},
      {label: 'Date Updated', name: 'datePlacedDisplay', sortable: true, filterable: true, dataType: 'date'},
      {label: 'Customer', name: 'buyerRef.name', sortable: true, filterable: true}
    ],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    showExport: true,

  };
  public pagingSelections: Array<number> = [5, 10, 25, 50, 100];

  constructor(public locationService: LocationService,
              public datePipe: DmlesDatePipe,
              private fulfillmentActivityService: FulfillmentActivityService) { }

  public ngOnInit() {
    this.loadInventoryOwners();
    this.fieldToSearch =  this.searchFields[0].field;
    this.sortOrder = '-' + this.defaultSortField;
  }

  public collapseHistory(item){
    if (!item.collapsedHistoryFlag) {
      item.collapsedHistoryFlag = true;
    } else {
      item.collapsedHistoryFlag = false;
    }
  }

  public getFulfillmentActivity(){
    this.loadingActivity = true;
    this.fulfillmentActivityService.getFulfillmentActivity(this.locationService.selectedInventorySystemId).then(result => {
      if (result && result.length > 0) {
        this.fulfillmentActivity = result;
        this.formatDatesForSort();
        this.dataWrapper.populateDataList(this.fulfillmentActivity);
      } else {
        this.fulfillmentActivity = [];
      }
      this.loadingActivity = false;
      this.setCollapsedFlags();
    });

  }

  public fulfillmentActivityItemsDataDisplayUpdated(data: any): void {
    this.fulfillmentActivity = data.length ? data : [];
  }

  private formatDatesForSort(): void {
    for (const fulfillmentItem of this.fulfillmentActivity) {
      if (!fulfillmentItem['datePlacedDisplay']) {
        fulfillmentItem['datePlacedDisplay'] = this.datePipe.transform(fulfillmentItem.lastUpdatedDate);
      }
    }
  }

  // This is for the setting the collapsed sections
  public setCollapsedFlags(){
    for (let i = 0; i < this.fulfillmentActivity.length; i++){
      this.fulfillmentActivity[i].collapsedHistoryFlag = true;
    }
  }

  private loadInventoryOwners(){
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
      if (result.length > 0){
        this.getFulfillmentActivity();
      }
        this.searchingForOwners = false;
      },
      error => {
        this.searchingForOwners = false;
      });
  }
}
