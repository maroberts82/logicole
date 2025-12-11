import {Component, OnDestroy, ViewChild} from '@angular/core';
import {HelpBuilderService} from './help-builder.service';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpContextMap} from '../models/help-context-map.model';
import {flatMap, takeUntil} from 'rxjs/operators';
import {of, Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {AssetManager} from '../models/asset-manager';
import {HelpLink} from '../models/help-link.model';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {DisplayMode} from '../models/display-mode.enum';
import {ReleaseMode} from '../models/release-mode.enum';
import {HelpUtil} from '../models/help-util';
import {ContextMapComponent} from './context-map/context-map.component';
import {ContextBuilderComponent} from './context-builder/context-builder.component';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';

@Component({
  selector: 'lc-help-builder',
  templateUrl: './help-builder.component.html'
})
export class HelpBuilderComponent implements OnDestroy {

  public selectedMap: HelpContextMap;
  public canPublish: boolean = false;
  public canCreateNew: boolean;
  public canDelete: boolean;
  public canAddContent: boolean;
  public canRemoveContent: boolean;

  public assetMgrAvail: AssetManager;
  public assetMgrMapped: AssetManager;
  public selectedMappedAssetFormat: HelpAssetFormat;
  public isUserReviewOnly: boolean;

  @ViewChild('contextBuilder') public contextBuilderComp: ContextBuilderComponent;
  @ViewChild('contextMapComponent') public contextMapComp: ContextMapComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private assetManagerCacheService: AssetManagerCacheService,
              public helpCenterService: HelpCenterService,
              public helpBuilderService: HelpBuilderService,
              public notificationService: NotificationService) {

    // Make sure helpCenter service data is in sync with the current user profile.
    // Need this check here because helpCenterService does not detect when a user changes profile.
    this.helpCenterService.checkCurrentUser();
    this.isUserReviewOnly = (this.helpCenterService.canReviewContent && !this.helpCenterService.canEditContent);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onContextMapVersionChanged(map: HelpContextMap) {
    this.selectedMap = map;
    this.setButtonStates();
  }

  public onAvailableSelectionChanged(assetMgr: AssetManager) {
    this.assetMgrAvail = assetMgr;
    this.setButtonStates();
  }

  public onMappedSelectionChanged(helpLink: HelpLink) {
    this.selectedMappedAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.assetMgrMapped = (this.selectedMappedAssetFormat) ? this.selectedMap.getAssetManager(this.selectedMappedAssetFormat.assetId) : null;
    this.setButtonStates();
  }

  private setButtonStates() {
    this.canCreateNew = (this.contextBuilderComp.selectedState && !this.contextBuilderComp.devMapVerExists);
    this.canDelete = !!this.selectedMap;

    if (this.selectedMap && this.helpCenterService.canEditContent) {
      this.canAddContent = !!(this.assetMgrAvail && (this.selectedMap.status === HelpContentStatus.DEVELOPMENT));
      this.canRemoveContent = !!(this.assetMgrMapped && (this.selectedMap.status === HelpContentStatus.DEVELOPMENT));
    } else {
      this.canAddContent = false;
      this.canRemoveContent = false;
    }
  }

  //
  // Button actions
  //

  public onCreateNewAssetClick() {
    this.helpBuilderService.goToAssetEditor(null, null);
  }

  public onViewContentClick(mappedItem: boolean) {
    let assetMgr: AssetManager;
    if (mappedItem && this.assetMgrMapped) {
      assetMgr = this.assetMgrMapped;
    } else if (!mappedItem && this.assetMgrAvail) {
      assetMgr = this.assetMgrAvail;
    }

    if (assetMgr && !assetMgr.isForToc()) {
      this.helpCenterService.goToLinkNoHistory(HelpLink.getHelpLink(assetMgr, null, HelpUtil.currentRelease, ReleaseMode.DEFAULT, DisplayMode.BEST_DEV_OR_PUB));
    }
  }

  public onEditAssetClick(mappedItem: boolean) {
    const selectedHelpAsset: AssetManager = (mappedItem) ? this.assetMgrMapped : this.assetMgrAvail;
    if (selectedHelpAsset) {
      // TODO Try to get the HelpAssetFormat to pass as the second parameter
      this.helpBuilderService.goToAssetEditor(selectedHelpAsset, null);
    }
  }

  public onCreateNewMapVersionClick() {
    // Copy old map as a starting point.
    const oldMap = this.selectedMap;
    let newMap = (oldMap) ? this.helpCenterService.createNewMapFromExisting(oldMap) : this.helpCenterService.createNewMap(this.contextBuilderComp.selectedState);
    this.helpCenterService.saveHelpContextMap(newMap).pipe(
      flatMap((data) => {
        newMap = new HelpContextMap(data);
        return this.assetManagerCacheService.getAssetMgrsForIds(newMap.assetIds);
      }),
      takeUntil(this.destroy$)
    ).subscribe((assetMgrs) => {
      newMap.assetMgrs = assetMgrs;
      newMap.configureForEditing();
      this.contextBuilderComp.newMapCreated(newMap);
    });
  }

  public onPublishClick() {
    const prevPubMapVer = this.contextBuilderComp.publishedMap;
    const selectedMapVer = this.selectedMap;

    let newPublishedMap: HelpContextMap;

    if (selectedMapVer) {

      selectedMapVer.status = HelpContentStatus.PUBLISHED;
      this.helpCenterService.saveHelpContextMap(selectedMapVer).pipe(
        flatMap((mapData) => {
          newPublishedMap = new HelpContextMap(mapData);
          this.notificationService.successMsg('Context Map for \'' + newPublishedMap.appliesToState + '\' updated to published.');
          return this.assetManagerCacheService.getAssetMgrsForIds(newPublishedMap.assetIds);
        }),
        flatMap((assetMgrs) => {
          newPublishedMap.assetMgrs = assetMgrs
          if (prevPubMapVer) {
            return this.helpCenterService.deleteHelpContextMap(prevPubMapVer);
          } else {
            return of(null);
          }
        }),
        takeUntil(this.destroy$)
      ).subscribe((deletedMap) => {
        if (deletedMap) {
          this.notificationService.infoMsg('Deleted previously published Context Map.');
        }
        newPublishedMap.configureForEditing();
        this.contextBuilderComp.mapPublished(deletedMap, newPublishedMap);
        this.selectedMap = newPublishedMap;
      });
    }
  }

  public onDeleteMapClick() {
    if (this.selectedMap) {
      this.helpCenterService.deleteHelpContextMap(this.selectedMap).pipe(takeUntil(this.destroy$)).subscribe(() => {
        this.notificationService.successMsg('Context Map for \'' + this.selectedMap.appliesToState + '\' deleted.');
        this.contextBuilderComp.mapDeleted(this.selectedMap);
      });
    }
  }

  public addContentToMap() {
    if (this.selectedMap && this.assetMgrAvail) {
      this.selectedMap.addContent(this.assetMgrAvail);
      // These next tw lines are necessary to make sure we don't get "ExpressionChangedAfterItHasBeenCheckedError"
      this.assetMgrAvail = null;
      this.setButtonStates();
      this.saveMap(this.selectedMap);
    }
  }

  public removeContentFromMap() {
    if (this.selectedMap && this.assetMgrMapped) {
      this.selectedMap.removeContent(this.assetMgrMapped);
      this.assetMgrMapped = null;
      this.setButtonStates();
      this.saveMap(this.selectedMap);
    }
  }

  public onMapDataChange(eventType: number) {
    this.saveMap(this.selectedMap);
  }

  public onCanPublishChange(val: boolean) {
    this.canPublish = val;
  }

  private saveMap(map: HelpContextMap) {
    let updatedMap: HelpContextMap;
    this.helpCenterService.saveHelpContextMap(map).pipe(
      flatMap((data) => {
        updatedMap = new HelpContextMap(data);
        return this.assetManagerCacheService.getAssetMgrsForIds(map.assetIds);
      }),
      takeUntil(this.destroy$)
    ).subscribe((assetMgrs) => {
      updatedMap.assetMgrs = assetMgrs;
      updatedMap.configureForEditing();
      this.selectedMap = updatedMap;
    });
  }

}
