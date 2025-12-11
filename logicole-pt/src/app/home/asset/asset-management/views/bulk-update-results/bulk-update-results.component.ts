import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetManagementBulkUpdateResult} from '../../models/asset-management-bulk-update-result.model';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {AssetService} from '../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../services/asset-management-bulk-update.service';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-results',
  templateUrl: './bulk-update-results.component.html',
  styles: []
})
export class BulkUpdateResultsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingResults: boolean = true;
  public assetManagementBulkUpdateResults: Array<AssetManagementBulkUpdateResult> = [];

  public successfulUpdates: Array<AssetManagementBulkUpdateResult> = [];
  public failedUpdates: Array<AssetManagementBulkUpdateResult> = [];
  public hasFailedUpdates: boolean;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    switch (this.assetManagementBulkUpdateService.selectedBulkUpdateType) {
      case this.assetManagementBulkUpdateService.RECORD_STATUS_TYPE:
        this.getBulkUpdateRecordStatusResults();
        break;
      case this.assetManagementBulkUpdateService.ASSEMBLY_TYPE:
        this.getBulkUpdateAssemblyResults();
        break;
      case this.assetManagementBulkUpdateService.ADDITIONAL_TYPE:
        this.getBulkUpdateAdditionalResults();
        break;
      case this.assetManagementBulkUpdateService.AUDIT_TYPE:
        this.getBulkUpdateAuditResults();
        break;
      case this.assetManagementBulkUpdateService.CAPACITIES_TYPE:
        this.getBulkUpdateCapacitiesResults();
        break;
      case this.assetManagementBulkUpdateService.CONDITION_ASSESSMENT_TYPE:
        this.getBulkUpdateConditionAssessmentResults();
        break;
      case this.assetManagementBulkUpdateService.CONDITION_INFORMATION_TYPE:
        this.getBulkUpdateConditionInformationResults();
        break;
      case this.assetManagementBulkUpdateService.CUSTOM_FIELDS_TYPE:
        this.getBulkUpdateCustomFieldResults();
        break;
      case this.assetManagementBulkUpdateService.LOCATION_TYPE:
        this.getBulkUpdateLocationResults();
        break;
      case this.assetManagementBulkUpdateService.PRODUCT_INFORMATION_TYPE:
        this.getBulkUpdateProductInformationResults();
        break;
      case this.assetManagementBulkUpdateService.COST_INFORMATION_TYPE:
        this.getBulkUpdateCostInformationResults();
        break;
      case this.assetManagementBulkUpdateService.WARRANTY_INFORMATION_TYPE:
        this.getBulkUpdateWarrantyResults();
        break;
      case this.assetManagementBulkUpdateService.MAINTENANCE_CONTRACT_INFORMATION_TYPE:
        this.getBulkUpdateMaintenanceContractInformationResults();
        break;
      case this.assetManagementBulkUpdateService.SPECIFICATIONS_TYPE:
        this.getBulkUpdateSpecificationResults();
        break;
      case this.assetManagementBulkUpdateService.HAZARDS_TYPE:
        this.getBulkUpdateHazardsResults();
        break;
      case this.assetManagementBulkUpdateService.REMOVE_RECORDS_TYPE:
        this.getBulkUpdateRemoveRecordsResults();
        break;
      case this.assetManagementBulkUpdateService.REFERENCE_DOCUMENT_TYPE:
        this.getBulkUpdateReferencesResults();
        break;
      case this.assetManagementBulkUpdateService.STANDARDS_TYPE:
        this.getBulkUpdateStandardsResults();
        break;
      case this.assetManagementBulkUpdateService.SPACE_ROOMS_TYPE:
        this.getBulkUpdateSpaceRoomsResults();
        break;
      case this.assetManagementBulkUpdateService.SPACE_ZONES_TYPE:
        this.getBulkUpdateSpaceZonesResults();
        break;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToEquipmentManagement() {
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS);
  }

  private updateHasErrors(result: AssetManagementBulkUpdateResult) {
    return result.errorMessages && result.errorMessages.length > 0;
  }

  private getBulkUpdateRecordStatusResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateRecordStatus().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateReferencesResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateReferences().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateStandardsResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateStandards().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateRemoveRecordsResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateRemoveRecords().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateLocationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateLocation().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateAssemblyResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateAssembly().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateAdditionalResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateAdditional().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateAuditResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateAudit().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateCapacitiesResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateCapacities().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateProductInformationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateProductInformation().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateCostInformationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateCostInformation().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateWarrantyResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateWarranty().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateMaintenanceContractInformationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateMaintenanceContractInformation().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateCustomFieldResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateCustomFields().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateConditionAssessmentResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateConditionAssessment().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateConditionInformationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateConditionInformation().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateHazardsResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateHazards().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateSpecificationResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateSpecifications().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateSpaceRoomsResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateSpaceRooms().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getBulkUpdateSpaceZonesResults(): void {
    this.isLoadingResults = true;
    this.assetManagementBulkUpdateService.updateSpaceZones().pipe(
      tap(_ => this.isLoadingResults = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assetManagementBulkUpdateResults = results.map(result => new AssetManagementBulkUpdateResult(result));
      this.updateSuccessFailedUpdates();
      this.assetManagementBulkUpdateService.clearBulkUpdateFields();
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private updateSuccessFailedUpdates(): void {
    this.successfulUpdates = this.assetManagementBulkUpdateResults.filter(result => !this.updateHasErrors(result));
    this.failedUpdates = this.assetManagementBulkUpdateResults.filter(result => this.updateHasErrors(result));
    this.hasFailedUpdates = this.failedUpdates.length > 0;
  }

}
