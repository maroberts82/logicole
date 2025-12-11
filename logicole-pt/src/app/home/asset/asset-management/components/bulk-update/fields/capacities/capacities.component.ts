import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';
import {CapacitiesBulkUpdate} from '../../../../models/capacities-bulk-update.model';
import {CapacityUnit} from '../../../../models/capacity-unit.model';

@Component({
  selector: 'equipment-record-bulk-update-capacities',
  templateUrl: './capacities.component.html',
  styles: []
})
export class CapacitiesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public capacityUnitsOptions: Array<string> = [];
  public availableCapacityUnitsOptions: Array<string> = [];
  public unavailableCapacityUnitsOptions: Array<string> = [];
  public capacityUpdateId: Array<string> = [];
  public isLoadingCapacityUnits: boolean = false;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadCapacityUnits();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadCapacityUnits(): void {
    this.isLoadingCapacityUnits = true;
    this.assetService.getCapacityUnits().pipe(
      tap(() => this.isLoadingCapacityUnits = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      const sortedCapacityUnits: Array<CapacityUnit> = this.utilService.sortByName(results, 'capacityUnitText');
      this.capacityUnitsOptions = sortedCapacityUnits.map(capacityUnit => capacityUnit.capacityUnitText);
    });
  }

  public initializeCapacitiesField(): void {
    this.assetManagementBulkUpdateService.capacitiesUpdatedValue = [];
    this.addCapacityUpdate();
    this.getAvailableCapacityOptions();
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public addCapacityUpdate(): void {
    const capacitiesUpdate: CapacitiesBulkUpdate = new CapacitiesBulkUpdate({updateAction: 'ADD'});
    this.assetManagementBulkUpdateService.capacitiesUpdatedValue.push(capacitiesUpdate);
    this.getAvailableCapacityOptions();
  }

  public removeCapacityUpdate(index: number): void {
    this.capacityUpdateId[index] = null;
    if (!this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.capacitiesUpdatedValue[index])) {
      this.assetManagementBulkUpdateService.capacitiesUpdatedValue.splice(index, 1);
    }
    this.getAvailableCapacityOptions();
  }

  public getAvailableCapacityOptions(): void {
    this.unavailableCapacityUnitsOptions = this.assetManagementBulkUpdateService.capacitiesUpdatedValue
      .map(value => value.capacity.capacityUnit);
    this.availableCapacityUnitsOptions = this.capacityUnitsOptions
      .filter(capacity => this.unavailableCapacityUnitsOptions.indexOf(capacity) === -1);
  }

}
