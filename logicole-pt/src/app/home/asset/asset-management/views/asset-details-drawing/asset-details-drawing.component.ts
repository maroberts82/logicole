import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../services/asset.service';
import {AssetApiService} from '../../services/asset-api.service';
import {Floor} from '../../../../real-property/space/models/floor.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SpaceRef} from '../../../../real-property/space/models/space-ref.model';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-asset-details-drawing',
  templateUrl: './asset-details-drawing.component.html'
})

export class AssetDetailsDrawingComponent implements OnInit, OnDestroy {

  public floor: Floor;
  public spaceRef: SpaceRef;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private assetApiService: AssetApiService,
              public assetService: AssetService,
              private stateNavigationService: StateNavigationService) {

  }

  public ngOnInit() {
    if (this.assetService.selectedAsset && this.assetService.selectedAsset.locationInformation) {
      this.spaceRef = this.assetService.selectedAsset.locationInformation.spaceRef;
    }

    if (this.spaceRef) {
      this.assetApiService.getFloorBySpaceId(this.spaceRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((floor) => {
          this.floor = floor;
        });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }
}
