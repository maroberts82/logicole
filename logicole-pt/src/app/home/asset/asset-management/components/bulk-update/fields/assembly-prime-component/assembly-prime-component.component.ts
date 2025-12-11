import {Component, OnDestroy, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';
import {PrimeComponent} from '../../../../models/prime-component.model';
import {Subject} from 'rxjs';

@Component({
  selector: 'equipment-record-bulk-update-assembly-prime-component',
  templateUrl: './assembly-prime-component.component.html',
  styles: []
})
export class AssemblyPrimeComponentComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public primeComponentOptions: Array<string> = [];
  public isLoadingPrimeComponents: boolean = false;
  public allSameFacilityId: string = null;
  public allPmPerformedWithPrimeComponent: boolean = false;
  private selectedAssetIdentifierList: Array<string>;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.init();
    this.allSameFacilityId = this.assetManagementBulkUpdateService.getAllSameFacilityId();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private init(): void {
    this.assetManagementBulkUpdateService.getSelectedAssets().pipe(
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.allPmPerformedWithPrimeComponent = results
        .map(record => record.maintenanceInformation.isMaintenancePerformedOnParentAsset)
        .every(field => field === true);
      this.selectedAssetIdentifierList = results.map(record => record.identifier);
      if (this.allSameFacilityId !== null) {
        this.loadPrimeComponents();
      }
    });
  }

  public loadPrimeComponents(): void {
    const assetId = this.assetManagementBulkUpdateService.selectedAssets[0].id;
    this.getPrimeComponents(assetId, this.allSameFacilityId);
  }

  public getPrimeComponents(assetId: string, facilityId: string): void {
    this.isLoadingPrimeComponents = true;
    this.assetService.getPrimeComponents(assetId, facilityId).pipe(
      tap(() => this.isLoadingPrimeComponents = false),
      takeUntil(this.destroy$)
    ).subscribe((primeComponents: Array<PrimeComponent>) => {
      if (primeComponents) {
        this.primeComponentOptions = this.utilService.sortByName(primeComponents, 'identifier')
          .filter(primeComponent => this.selectedAssetIdentifierList.indexOf(primeComponent.identifier) === -1);
      }
    });
  }

}
