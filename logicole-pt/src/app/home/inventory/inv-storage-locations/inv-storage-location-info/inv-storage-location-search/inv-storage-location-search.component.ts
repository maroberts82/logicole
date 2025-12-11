import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InventorySystemRef} from '../../../models/inv-system-ref.model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-inv-storage-location-search',
  templateUrl: './inv-storage-location-search.component.html'
})
export class InvStorageLocationSearchComponent implements OnInit, OnChanges {

  @Input()
  public inventorySystemRefs: InventorySystemRef[];

  @Input()
  public showFilterSort: boolean = true;

  @ViewChild('templateSearchWrapper')
  public templateSearchWrapperComponent: LcDataWrapperComponent;

  public templateSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'templateSearchWrapper',
    title: 'Associated Customers',
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'}
      ]
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 5
    }
  };

  public templateSearchWrapperSettingsNoFilterNoSort: LcDataWrapperSettings = {
    id: 'templateSearchWrapper2',
    title: 'Associated Customers',
    dataFields: [
      {label: 'Name', name: 'name', sortable: false, filterable: false}
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 5
    }
  };

  public displayData: InventorySystemRef[];

  constructor(private utilService: UtilService) { }

  public ngOnInit(): void {
    if (this.templateSearchWrapperComponent && this.inventorySystemRefs) {
      this.displayData = this.utilService.deepCopy(this.inventorySystemRefs);
      this.templateSearchWrapperComponent.populateDataList(this.inventorySystemRefs);
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (this.templateSearchWrapperComponent && this.inventorySystemRefs) {
      this.displayData = this.utilService.deepCopy(this.inventorySystemRefs);
      this.templateSearchWrapperComponent.populateDataList(this.inventorySystemRefs);
    }
  }

  public displayUpdated(data: any): void {
    this.displayData = data.length ? data : [];
  }
}
