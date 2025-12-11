import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {MilitaryStandard1691Summary} from '../../models/military-standard-1691-summary';
import {RouteConstants} from '@lc-constants/*';
import {AssetLookupService} from '../../../services/asset-lookup.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-military-standard-1691',
  templateUrl: './military-standard-1691.component.html'
})
export class MilitaryStandard1691Component implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public displayData: MilitaryStandard1691Summary[];

  @ViewChild('milStd1691DataWrapper', {static: true})
  public milStd1691DataWrapper: LcDataWrapperComponent;
  public milStd1691DataWrapperSettings: LcDataWrapperSettings = {
    id: 'milStd1691DataWrapper',
    title: 'Military Standard 1691',
    headerButtons: [],
    dataFields: [
      {label: 'Joint Schedule Number', name: 'jsn', filterable: true, sortable: true},
      {label: 'Description', name: 'description', filterable: true, sortable: true},
      {label: 'Nomenclature', name: 'nomenclature', filterable: true, sortable: true},
    ],
    exportSettings: {
      columns: [
        {header: 'Joint Schedule Number', fieldName: 'jsn'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Nomenclature', fieldName: 'nomenclature'},
      ],
      generateHeaders: true,
      fileName: 'militaryStandard1691',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private assetLookupApiService: AssetLookupApiService,
              public assetLookupService: AssetLookupService,
              private stateNavigationService: StateNavigationService) {}

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.isLoading = true;
    this.assetLookupService.milStd1691Data = [];
    this.assetLookupApiService.getAllMilitaryStandard1691()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.assetLookupService.milStd1691Data = responseData;
        this.milStd1691DataWrapper.populateDataList(this.assetLookupService.milStd1691Data);
      });
  }

  public trackById(index: number, data: MilitaryStandard1691Summary): string {
    return data.id;
  }

  public view1691RecordDetails(record: MilitaryStandard1691Summary): void {
    this.assetLookupService.selectedId = record.id;
    this.stateNavigationService.navigateToState(RouteConstants.ASSET_LOOKUP_1691_DETAILS);
  }

}
