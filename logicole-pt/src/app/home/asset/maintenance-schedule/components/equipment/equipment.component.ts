import {ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {of, Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetSummary} from '../../../asset-management/models/asset-summary.model';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {LcDataWrapperHelperService} from '../../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {LoggerService} from '@lc-logger-service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssetGroupRef} from '../../models/asset-group-ref.model';
import {MaintenanceProcedureRef} from '../../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-equipment',
  templateUrl: './equipment.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EquipmentComponent implements OnInit, OnChanges, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public maintenanceProcedureRef: MaintenanceProcedureRef;
  @Input()
  public facilityRef: FacilityRef;
  @Input()
  public assetGroupRef: AssetGroupRef;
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
      {name: 'facilityRef.name', label: 'Facility', filterable: true, sortable: true},
      {name: 'facilitySystemRef.description', label: 'System', filterable: true, sortable: true},
      {name: 'facilitySubsystemRef.description', label: 'Subsystem', filterable: true, sortable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly', filterable: true, sortable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', filterable: true, sortable: true},
      {name: 'roomNumberName', label: 'Room Number - Name', filterable: true, sortable: true},
      {name: 'otherLocation', label: 'Other Location', filterable: true, sortable: true}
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
  public assetsLoading: boolean;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private maintenanceScheduleService: MaintenanceScheduleService,
              private utilService: UtilService) {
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
    this.assetsBeingEdited = !this.assetGroupRef;
    this.allAvailableAssetSummaries = [];
    this.assetsLoading = true;
    const assetSummaryMethod = this.getAssetSummaryMethod();
    assetSummaryMethod.pipe(
      takeUntil(this.destroy$),
      finalize(() => this.assetsLoading = false)
    ).subscribe(assetSummaries => {
      if (!this.utilService.isArrayNullOrEmpty(assetSummaries)) {
        assetSummaries.forEach(assetSummary => {
          if (!this.utilService.isStringNullOrEmpty(assetSummary.roomNumber)
            && !this.utilService.isStringNullOrEmpty(assetSummary.roomName)) {
            assetSummary.roomNumberName = assetSummary.roomNumber + ' - ' + assetSummary.roomName;
          } else {
            assetSummary.roomNumberName = '';
          }
        });
      }
      this.allAvailableAssetSummaries = assetSummaries;
      this.assetsDataWrapper.populateDataList(this.allAvailableAssetSummaries);
      if (!this.assetsBeingEdited) {
        this.equipmentSelected.emit(this.allAvailableAssetSummaries);
      } else {
        this.equipmentSelected.emit([]);
      }
    });
  }

  private getAssetSummaryMethod() {
    let assetSummaryMethod;
    const procedureNomenclatureAvailable = this.maintenanceProcedureRef && this.maintenanceProcedureRef.procedureType !== 'Regulatory Compliance';
    if (this.assetGroupRef) {
      assetSummaryMethod = this.maintenanceScheduleService.getAssetSummariesByAssetGroupId(this.assetGroupRef.id);
    } else if (this.facilityRef && procedureNomenclatureAvailable) {
      assetSummaryMethod = this.maintenanceScheduleService.getAssetSummariesByFacilityIdAndProcedureId(this.facilityRef.id, this.maintenanceProcedureRef.id);
    } else if (this.facilityRef) {
      assetSummaryMethod = this.maintenanceScheduleService.getAssetSummariesByFacilityId(this.facilityRef.id);
    } else {
      assetSummaryMethod = of([]);
    }
    return assetSummaryMethod;
  }

  public onAssetSelectedChange(assetId: string, selected: boolean): void {
    this.allAvailableAssetSummaries.filter(asset => asset.id !== assetId).forEach(asset => asset['selected'] = false);
    if (selected) {
      const assetSummaries = this.sortedFilteredDataUpdated.filter(asset => asset.id === assetId);
      this.equipmentSelected.emit(assetSummaries);
    } else {
      this.equipmentSelected.emit(null);
    }

  }

  public trackByAssetId(index: number, assetSummary: AssetSummary): string {
    return assetSummary.id;
  }

}
