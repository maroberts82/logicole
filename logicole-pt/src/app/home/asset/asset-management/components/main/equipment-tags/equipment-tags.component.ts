import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {AssetApiService} from '../../../services/asset-api.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {TagRef} from '../../../../../../models/tag-ref.model';
import {AssetSearchResult} from '../../../models/asset-search-result.model';

@Component({
  selector: 'lc-equipment-tags',
  templateUrl: './equipment-tags.component.html',
  styleUrls: []
})
export class EquipmentTagsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCopy: Asset = new Asset();

  public collapsed: boolean = false;
  public loadingTags = true;
  public isTagsEditing: boolean = false;

  public createRpeElement: string = ElementConstants.ASSET_MANAGEMENT_CREATE_RPE;
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  constructor(private assetApiService: AssetApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              public assetService: AssetService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.assetService.loadAssetTags();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelTagsEdit() {
    this.isTagsEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public onEditTags() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isTagsEditing = true;
    this.assetService.editingAnyComponent = true;
  }

  public onSaveTags() {
    this.assetService.saveEquipmentTags(this.assetService.selectedAsset.id, this.assetService.selectedAsset.tagRefList)
      .pipe(takeUntil(this.destroy$)).subscribe((asset) => {
        this.assetService.selectedAsset = asset;
        this.assetService.loadAssetTags();
        this.isTagsEditing = false;
        this.assetService.editingAnyComponent = false;

        const assetSummary: AssetSearchResult = this.assetService.allAssetSearchResults.find(x => x.id === asset.id);

        if (assetSummary) {
          assetSummary.identifier = this.assetService.selectedAsset.identifier;
          assetSummary.assetType = this.assetService.selectedAsset.assetType;
          assetSummary.nomenclatureRef = this.assetService.selectedAsset.nomenclatureRef;
          assetSummary.managedByNodeRef = this.assetService.selectedAsset.managedByNodeRef;
          assetSummary.locationInformation.facilityRef = this.assetService.selectedAsset.locationInformation.facilityRef;
          assetSummary.locationInformation.spaceRef = this.assetService.selectedAsset.locationInformation.spaceRef;
          assetSummary.isActive = this.assetService.selectedAsset.isActive;
        }

        this.notificationService.successMsg('Tag(s) saved.');
      });
  }
}
