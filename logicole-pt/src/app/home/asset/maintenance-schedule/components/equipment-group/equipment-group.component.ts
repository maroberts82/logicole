import {ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, Output, SimpleChanges, ViewChild} from '@angular/core';
import {of, Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LcDataWrapperHelperService} from '../../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {LoggerService} from '@lc-logger-service';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssetGroup} from '../../../asset-management/models/asset-group.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {MaintenanceProcedureRef} from '../../../maintenance-procedures/models/maintenance-procedure-ref.model';

@Component({
  selector: 'lc-equipment-group',
  templateUrl: './equipment-group.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EquipmentGroupComponent implements OnChanges, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public maintenanceProcedureRef: MaintenanceProcedureRef;
  @Input()
  public facilityRef: FacilityRef;
  @Output()
  public equipmentGroupSelected: EventEmitter<AssetGroup> = new EventEmitter<AssetGroup>();

  @ViewChild('assetGroupsDataWrapper')
  public assetGroupsDataWrapper: LcDataWrapperComponent;
  public assetGroupsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assetGroupsDataWrapper',
    title: 'Real Property Equipment Group',
    isInnerObject: true,
    dataFields: [
      {name: 'assetGroupName', label: 'Equipment Group', filterable: true, sortable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };
  public displayAssetGroupList: AssetGroup[] = [];
  public sortedFilteredDataUpdated: AssetGroup[] = [];
  private allAvailableAssetGroups: AssetGroup[];
  public assetGroupsLoading: boolean;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private maintenanceScheduleService: MaintenanceScheduleService) {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && (changes.maintenanceProcedureRef || changes.facilityRef)) {
      this.populateAssetGroupList();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateAssetGroupList(): void {
    this.allAvailableAssetGroups = [];
    this.assetGroupsLoading = true;
    const assetGroupsMethod = this.getAssetGroupMethod();
    assetGroupsMethod.pipe(
      takeUntil(this.destroy$),
      finalize(() => this.assetGroupsLoading = false)
    ).subscribe(assetGroups => {
      this.allAvailableAssetGroups = assetGroups;
      this.assetGroupsDataWrapper.populateDataList(this.allAvailableAssetGroups);
    });
  }

  private getAssetGroupMethod() {
    let assetGroupsMethod;
    const procedureNomenclatureAvailable = this.maintenanceProcedureRef && this.maintenanceProcedureRef.procedureType !== 'Regulatory Compliance';
    if (this.facilityRef && procedureNomenclatureAvailable) {
      assetGroupsMethod = this.maintenanceScheduleService.getAssetGroupsByFacilityIdAndProcedureId(this.facilityRef.id, this.maintenanceProcedureRef.id);
    } else if (this.facilityRef) {
      assetGroupsMethod = this.maintenanceScheduleService.getAssetGroupsByFacilityId(this.facilityRef.id);
    } else {
      assetGroupsMethod = of([]);
    }
    return assetGroupsMethod;
  }

  public onAssetGroupSelectedChange(assetGroupId: string, selected: boolean): void {
    this.allAvailableAssetGroups.filter(assetGroup => assetGroup.id !== assetGroupId).forEach(assetGroup => assetGroup['selected'] = false);
    if (selected) {
      const group = this.allAvailableAssetGroups.find(assetGroup => assetGroup.id === assetGroupId);
      this.equipmentGroupSelected.emit(group);
    } else {
      this.equipmentGroupSelected.emit(null);
    }
  }

  public trackByAssetGroupId(index: number, assetGroup: AssetGroup): string {
    return assetGroup.id;
  }

}
