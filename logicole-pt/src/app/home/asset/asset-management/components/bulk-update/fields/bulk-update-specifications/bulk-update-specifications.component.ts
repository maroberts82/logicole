import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';
import {SpecificationsBulkUpdate} from '../../../../models/specifications-bulk-update.model';

@Component({
  selector: 'equipment-record-bulk-update-specifications',
  templateUrl: './bulk-update-specifications.component.html',
  styles: []
})
export class BulkUpdateSpecificationsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public specificationOptions: Array<string> = [];
  public availableSpecificationOptions: Array<string> = [];
  public isLoadingSpecifications: boolean = false;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadSpecifications();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadSpecifications(): void {
    this.isLoadingSpecifications = true;
    this.assetService.getSpecificationsUnits().pipe(
      tap(_ => this.isLoadingSpecifications = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.specificationOptions = results.map(specification => specification.specificationUnitText).sort();
    });
  }

  public initializeSpecificationsField(): void {
    this.assetManagementBulkUpdateService.specificationsUpdatedValue = [];
    this.addSpecificationUpdate();
    this.getAvailableSpecificationOptions();
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public addSpecificationUpdate(): void {
    const specificationsUpdate: SpecificationsBulkUpdate = new SpecificationsBulkUpdate({updateAction: 'ADD'});
    this.assetManagementBulkUpdateService.specificationsUpdatedValue.push(specificationsUpdate);
    this.getAvailableSpecificationOptions();
  }

  public removeSpecificationUpdate(index: number): void {
    if (!this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.specificationsUpdatedValue[index])) {
      this.assetManagementBulkUpdateService.specificationsUpdatedValue.splice(index, 1);
    }
    this.getAvailableSpecificationOptions();
  }

  public getAvailableSpecificationOptions(): void {
    const unavailableSpecificationOptions = this.assetManagementBulkUpdateService.specificationsUpdatedValue
      .map(value => value.specification.specificationUnit);
    this.availableSpecificationOptions = this.specificationOptions
      .filter(specification => unavailableSpecificationOptions.indexOf(specification) === -1);
  }

}
