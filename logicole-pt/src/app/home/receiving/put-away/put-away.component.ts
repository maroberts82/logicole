import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {PutAwayService} from './services/putaway.service';
import {PutAway} from '../models/put-away.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LocationService} from '../../inventory/services/location.service';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-put-away',
  templateUrl: 'put-away.component.html'
})
export class PutAwayComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchText: string;
  public searchingForOwners: boolean = false;
  public filterText: string;
  public loadingPutAwayRequests: boolean = false;
  public putAwayRequests: PutAway[] = [];
  public minExpirationDate: Date = new Date();
  public maxDate: Date = new Date();
  public minManufacturerDate: Date = new Date();
  public putAwayDisplayList: PutAway[] = [];

  @ViewChild('putAwayItemsManagementComponentWrapper', {static: true})
  public putAwayItemsManagementWrapperComponent: LcDataWrapperComponent;
  public putAwayItemsManagementWrapperSettings: LcDataWrapperSettings = {
    id: 'putAwayItemsManagementComponentWrapper',
    title: 'Put-Away Items',
    titleIcon: 'fas fa-dolly-flatbed',
    dataFields: [
      {name: 'itemDescription', label: 'Item Name', filterable: true, sortable: true},
      {name: 'enterpriseProductIdentifier', label: 'Item Number', filterable: true, sortable: true},
      {name: 'createdDateFormatted', label: 'Received Date', filterable: true, sortable: true, dataType: 'date'},
      {name: 'queuedForPutQty', label: 'Quantit', filterable: true, sortable: true},
      {name: 'packageUnitDescription', label: 'Package Description', filterable: true, sortable: true},
      {name: 'unitPrice', label: 'Unit Price', filterable: true, sortable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'itemDescription', label: 'Item Name'},
        {name: 'enterpriseProductIdentifier', label: 'Item Number'},
        {name: 'createdDateFormatted', label: 'Received Date'},
        {name: 'queuedForPutQty', label: 'Quantity'},
        {name: 'packageUnitDescription', label: 'Package Description'},
        {name: 'unitPrice', label: 'Unit Price'},
      ],
      sortDirection: '-',
      defaultSortField: 'createdDateFormatted'
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public putAwayItemsManagementPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private putawayService: PutAwayService,
              public locationService: LocationService,
              private datePipe: DmlesDatePipe){ }

  public ngOnInit() {
    const year = this.minExpirationDate.getFullYear();
    this.maxDate.setFullYear(year + 10);
    this.minManufacturerDate.setFullYear(year - 10);

    this.loadInventoryOwners();
  }

  public getPutAwayRequests(){
    this.loadingPutAwayRequests = true;
    // TODO check this - does the service have a selected system? Use: getCurrentUserInventorySystem()
    this.putawayService.getPutAwayRequestbyInventoryOwner(this.locationService.selectedInventorySystemId).then(result => {
      this.putAwayRequests = result.map(putAway => {
        putAway.createdDateFormatted = this.datePipe.transform(putAway.createdDate);
        return putAway;
      });
      this.loadingPutAwayRequests = false;
      this.putAwayItemsManagementWrapperComponent.populateDataList(this.putAwayRequests);
    });
  }

  public loadInventoryOwners(){
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
        if (result.length > 0){
          this.getPutAwayRequests();
        }
        this.searchingForOwners = false;
      },
      error => {
        this.searchingForOwners = false;
      });
  }

  public putAwayItemsManagementDataDisplayUpdated(data: any): void {
    this.putAwayRequests = data.length ? data : [];
  }

  public trackByPutAwayId(index: number, putAway: PutAway) {
    return putAway.id;
  }
}
