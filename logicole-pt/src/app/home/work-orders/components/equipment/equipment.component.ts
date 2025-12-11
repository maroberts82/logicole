import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Observable, of, Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {finalize, takeUntil} from 'rxjs/operators';
import {WorkOrdersService} from '../../services/work-orders.service';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {AssetSummary} from '../../../asset/asset-management/models/asset-summary.model';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {ActiveStatus} from '../../../../models/active-status.enum';

@Component({
  selector: 'lc-new-wo-equipment',
  templateUrl: './equipment.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EquipmentComponent implements OnInit, OnChanges, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public facilityRef: FacilityRef;
  @Output()
  public equipmentSelected: EventEmitter<AssetSummary[]> = new EventEmitter<AssetSummary[]>();

  @ViewChild('assetsDataWrapper')
  public assetsDataWrapper: LcDataWrapperComponent;
  public assetsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assetsDataWrapper',
    title: 'Real Property Equipment',
    isInnerObject: true,
    dataFields: [
      {name: 'identifier', label: 'Equipment Identifier', filterable: true, sortable: true},
      {name: 'facilitySystemRef.description', label: 'System', filterable: true, sortable: true},
      {name: 'facilitySubsystemRef.description', label: 'Subsystem', filterable: true, sortable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly', filterable: true, sortable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', filterable: true, sortable: true},
      {name: 'roomNumber', label: 'Room Number', filterable: true, sortable: true},
      {name: 'otherLocation', label: 'Other Location', filterable: true, sortable: true},
      {name: 'assetGroupRef.assetGroupName', label: 'Equipment Group', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };
  public displayAssetList: AssetSummary[] = [];
  public sortedFilteredDataUpdated: AssetSummary[] = [];
  public assetsBeingEdited: boolean;
  public areAllAssetsSelected: boolean;
  private allAvailableAssetSummaries: AssetSummary[];
  public assetsLoading: boolean = false;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private workOrderService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.assetsBeingEdited = true;
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && (changes.maintenanceProcedureRef || changes.facilityRef || changes.assetGroupRef)) {
      this.populateAssetList();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateAssetList(): void {
    this.allAvailableAssetSummaries = [];
    if (this.facilityRef?.id) {
      this.assetsLoading = true;
      this.workOrderService.getAssetSummariesByFacilityId(this.facilityRef.id, ActiveStatus.ACTIVE)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.assetsLoading = false))
        .subscribe(assetSummaries => {
          this.allAvailableAssetSummaries = assetSummaries;
          this.assetsDataWrapper.populateDataList(this.allAvailableAssetSummaries);
          if (!this.assetsBeingEdited) {
            this.equipmentSelected.emit(this.allAvailableAssetSummaries);
          } else {
            this.equipmentSelected.emit([]);
          }
        });
    } else {
      this.assetsDataWrapper?.populateDataList(this.allAvailableAssetSummaries);
    }
  }

  public onSelectAllAssetsSwitchClick(): void {
    this.sortedFilteredDataUpdated.forEach(asset => {
      asset['selected'] = this.areAllAssetsSelected;
    });
    this.onAssetSelectedChange();
  }

  public onAssetSelectedChange(): void {
    const assetSummaries = this.sortedFilteredDataUpdated.filter(asset => asset['selected']);
    this.equipmentSelected.emit(assetSummaries);
  }

  public trackByAssetId(index: number, assetSummary: AssetSummary): string {
    return assetSummary.id;
  }

}
