import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {AuthoritativeSpaceEquipmentCriteria} from '../../models/authoritative-space-equipment-criteria';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {SpaceEquipmentCriteria} from '../../models/space-equipment-criteria';
import {AssetLookupService} from '../../../services/asset-lookup.service';

@Component({
  selector: 'lc-authoritative-space-and-equipment-criteria',
  templateUrl: './authoritative-space-and-equipment-criteria.component.html'
})
export class AuthoritativeSpaceAndEquipmentCriteriaComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public displayData: AuthoritativeSpaceEquipmentCriteria[];

  @ViewChild('authSecDataWrapper', {static: true})
  public authSecDataWrapper: LcDataWrapperComponent;
  public authSecDataWrapperSettings: LcDataWrapperSettings = {
    id: 'authSecDataWrapper',
    title: 'Authoritative Space Equipment Criteria',
    headerButtons: [],
    dataFields: [
      {label: 'Joint Schedule Number', name: 'jsn', filterable: true, sortable: true},
      {label: 'Content Name', name: 'contentName', filterable: true, sortable: true},
      {label: 'Room Code', name: 'roomCode', filterable: true, sortable: true},
      {label: 'Room Name', name: 'roomName', filterable: true, sortable: true},
      {label: 'Managed By', name: 'managedByNodeRef.name', filterable: true, sortable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Joint Schedule Number', fieldName: 'jsn'},
        {header: 'Content Name', fieldName: 'contentName'},
        {header: 'Room Code', fieldName: 'roomCode'},
        {header: 'Room Name', fieldName: 'roomName'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'authoritativeSpaceEquipmentCriteria',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 500
    }
  };

  constructor(private assetLookupApiService: AssetLookupApiService,
              public assetLookupService: AssetLookupService) {
  }

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData() {
    this.isLoading = true;
    this.assetLookupService.authoritativeSecData = [];
    this.assetLookupApiService.getAllAuthoritativeSpaceEquipmentCriteria()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.assetLookupService.authoritativeSecData = responseData;
        this.authSecDataWrapper.populateDataList(this.assetLookupService.authoritativeSecData);
      });
  }

  public trackById(index: number, data: SpaceEquipmentCriteria): string {
    return data.id;
  }

}
