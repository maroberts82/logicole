import {Component, OnDestroy, OnInit, QueryList, ViewChildren} from '@angular/core';
import {AssetService} from '../../../services/asset.service';
import {LcDualListboxComponent} from '@lc-common-components';
import {LoggerService, NotificationService} from '../../../../../../services/core';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../models/asset.model';
import {Features} from '../../../models/features.model';
import {Observable, Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {AssetApiService} from '../../../services/asset-api.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-hazards',
  templateUrl: './hazards.component.html',
  styleUrls: []
})
export class HazardsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isHazardsEditing: boolean = false;
  public assetCopy: Asset = new Asset();
  public hazardsList: Array<string> = [];
  public loadingHazards = true;
  public hazards: Array<string> = [];

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChildren('hazardsListDualSelect')
  public hazardsListDualSelect: QueryList<LcDualListboxComponent>;

  constructor(private assetRecordApiService: AssetApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              public assetService: AssetService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (!this.assetService.selectedAsset.features) {
      this.assetService.selectedAsset.features = new Features();
    }

    if (!this.assetService.selectedAsset.features.hazards) {
      this.assetService.selectedAsset.features.hazards = [];
    }

    this.loadHazards();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editHazardsInformation() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isHazardsEditing = true;
    this.assetService.editingAnyComponent = true;
  }

  public cancelHazardsEdit() {
    this.isHazardsEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public loadHazards(): void {
    this.loadingHazards = true;

    this.getHazards().pipe(
      tap(_ => this.loadingHazards = true),
      takeUntil(this.destroy$)
    )
      .subscribe((hazards) => {
        if (hazards) {
          this.hazardsList = hazards.sort();
          this.loadingHazards = false;
        }
      });
  }

  public saveHazardsInformation(): void {
    const hazards: string[] = this.assetService.selectedAsset.features.hazards;
    this.assetService.saveHazardsInformation(this.assetService.selectedAsset.id, hazards)
      .pipe(
        takeUntil(this.destroy$),
        tap(_ => {
          this.isHazardsEditing = false;
          this.assetService.editingAnyComponent = false;
        })
      ).subscribe((asset) => {
      this.assetService.selectedAsset = asset;
      this.loadHazards();
      this.notificationService.successMsg('Hazards saved');
      this.assetService.refreshAssetList$.next(true);
    });
  }

  private getHazards(): Observable<Array<string>> {
    return this.assetRecordApiService.getHazards();
  }
}
