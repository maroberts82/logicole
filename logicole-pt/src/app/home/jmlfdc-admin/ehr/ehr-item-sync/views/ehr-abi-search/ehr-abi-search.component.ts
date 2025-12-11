import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {EhrSearchCriteria} from '../../../models/ehr-search-criteria.model';
import {AbiCatalogRecord} from '../../models/abi-catalog-record.model';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {NotificationService} from '../../../../../../services/core';

@Component({
  selector: 'lc-ehr-abi-search',
  templateUrl: './ehr-abi-search.component.html',
  styleUrls: []
})
export class EhrAbiSearchComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ehrAbiSearch: EhrSearchCriteria;
  public abiSearchResults: Array<AbiCatalogRecord> = [];
  public searchingAbi: boolean = false;

  @ViewChild('ehrAbiSearchForm')
  public ehrAbiSearchForm: NgForm;

  @ViewChild('abiSearchWrapper', {static: true})
  public abiSearchWrapperComponent: LcDataWrapperComponent;
  public abiSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'abiSearchWrapper',
    title: 'ABi Records',
    titleIcon: 'fas fa-cubes',
    filterSettings: {
      fields: [
        'enterpriseProductIdentifier',
        'manufacturer',
        'manufacturerCatalogNumber',
        'ehrIndicator',
        'longItemDescription',
        'hcpcsCode',
        'unspscCode',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'ehrIndicator', label: 'EHR Indicator'},
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'hcpcsCode', label: 'HCPCS Code'},
        {name: 'unspscCode', label: 'UNSPSC Code'},
      ],
      sortDirection: '',
      defaultSortField: 'enterpriseProductIdentifier'
    },
    exportSettings: {
      columns: [
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ehrIndicator', header: 'EHR Indicator'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'hcpcsCode', header: 'HCPCS Code'},
        {fieldName: 'unspscCode', header: 'UNSPSC Code'},
      ],
      generateHeaders: true,
      fileName: 'abiRecords',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(private ehrItemSyncService: EhrItemSyncService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.ehrAbiSearch = new EhrSearchCriteria();
    this.abiSearchResults = [];
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public abiSearch(): void {
    if (this.ehrAbiSearchForm.valid) {
      this.searchingAbi = true;
      this.ehrItemSyncService.getAbiRecordsByEHRSearchCriteria(this.ehrAbiSearch)
        .pipe(takeUntil(this.destroy$))
        .subscribe((records) => {
          this.abiSearchResults = records;
          this.abiSearchWrapperComponent.populateDataList(this.abiSearchResults);
          this.searchingAbi = false;
        }, () => {
          this.searchingAbi = false;
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.ehrAbiSearchForm));
    }
  }

  public abiSearchDataDisplayUpdated(data: any): void {
    this.abiSearchResults = data.length ? data : [];
  }

  public trackActiveData(index: number, data: AbiCatalogRecord) {
    return data.id;
  }

  public activeDataSelected(data: AbiCatalogRecord): void {
    this.ehrItemSyncService.selectedABiRecord = data;
    this.navigationService.navigateTo(RouteConstants.EHR_ITEM_SYNC_ABI_DETAILS);
  }

}
