import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';
import {HazardsBulkUpdate} from '../../../../models/hazards-bulk-update.model';

@Component({
  selector: 'equipment-record-bulk-update-hazards',
  templateUrl: './bulk-update-hazards.component.html',
  styles: []
})
export class BulkUpdateHazardsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hazardOptions: Array<string> = [];
  public availableHazardOptions: Array<string>;
  public isLoadingHazards: boolean = false;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadHazards();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadHazards(): void {
    this.isLoadingHazards = true;
    this.assetService.getHazards().pipe(
      tap(_ => this.isLoadingHazards = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.hazardOptions = results.sort();
      this.getAvailableHazardOptions();
    });
  }

  public initializeHazardsField(): void {
    this.assetManagementBulkUpdateService.hazardsUpdatedValue = [];
    this.addHazardUpdate();
    this.getAvailableHazardOptions();
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public addHazardUpdate(): void {
    const hazardsUpdate: HazardsBulkUpdate = new HazardsBulkUpdate({updateAction: 'ADD'});
    this.assetManagementBulkUpdateService.hazardsUpdatedValue.push(hazardsUpdate);
    this.getAvailableHazardOptions();
  }

  public removeHazardUpdate(index: number): void {
    if (!this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.hazardsUpdatedValue[index])) {
      this.assetManagementBulkUpdateService.hazardsUpdatedValue.splice(index, 1);
    }
    this.getAvailableHazardOptions();
  }

  public getAvailableHazardOptions(): void {
    const unavailableHazardOptions = this.assetManagementBulkUpdateService.hazardsUpdatedValue.map(value => value.hazard);
    this.availableHazardOptions = this.hazardOptions.filter(hazard => unavailableHazardOptions.indexOf(hazard) === -1);
  }

}
