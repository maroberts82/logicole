import {Component, OnDestroy, OnInit} from '@angular/core';
import {PermissionService} from '../../../services/permission.service';
import {HelpCenterService} from '../help-center/help-center.service';
import {HelpToc} from '../models/help-toc.model';
import {flatMap, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {TreeNode} from '@circlon/angular-tree-component';
import {HelpFileType} from '../models/help-file-type.enum';
import {HelpContentType} from '../models/help-content-type.enum';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {HelpAssetFormat} from '../models/help-asset-format.model';
import {AssetManager} from '../models/asset-manager';
import {Release} from '../models/release.model';
import {AssetFormatManager} from '../models/asset-format-manager';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {HelpUtil} from '../models/help-util';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {TreeEvent} from '../models/tree-event.model';
import {HelpLink} from '../models/help-link.model';
import {DisplayMode} from '../models/display-mode.enum';
import {ReleaseMode} from '../models/release-mode.enum';
import {HelpAsset} from '../models/help-asset.model';
import {HelpCenterInitService} from '../help-center/help-center-init.service';

@Component({
  selector: 'lc-toc-editor',
  templateUrl: './toc-editor.component.html'
})
export class TocEditorComponent implements OnInit, OnDestroy {

  public addFormatVerPending: boolean = false;
  public addReleaseVer: Release;
  public releaseList: Release[];
  public tocAssetFormat: HelpAssetFormat;
  public helpToc: HelpToc;
  public currentNode: TreeNode;
  public assetMgrAvail: AssetManager;
  public assetMgrMapped: AssetManager;
  public assetFormatMgrAvail: AssetFormatManager;
  public assetFormatMgrMapped: AssetFormatManager;
  public showHelpLink: HelpLink;

  public canEdit: boolean;
  public saveEnabled: boolean;
  public publishEnabled: boolean;
  public deleteEnabled: boolean;
  public setDefaultEnabled: boolean;
  public linkEnabled: boolean;
  public unlinkEnabled: boolean;
  public viewAvailAssetFormatEnabled: boolean;
  public viewMappedAssetFormatEnabled: boolean;

  public viewRelease: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public helpCenterService: HelpCenterService,
              public helpCenterInitService: HelpCenterInitService,
              public helpBuilderService: HelpBuilderService,
              private assetManagerCacheService: AssetManagerCacheService,
              public notificationService: NotificationService,
              public permissionService: PermissionService) {

    this.helpCenterInitService.notifyReady().pipe(takeUntil(this.destroy$)).subscribe((ready) => {
      if (ready) {
        this.addReleaseVer = new Release({name: '--Select Release--'});
        this.releaseList = [this.addReleaseVer];
        this.releaseList.push.apply(this.releaseList, HelpUtil.releases);

        // Make sure helpCenter service data is in sync with the current user profile.
        // Need this check here because helpCenterService does not detect when a user changes profile.
        this.helpCenterService.checkCurrentUser();
      }
    });

    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe((assetChangeEvent) => {
      this.viewRelease = (this.helpBuilderService.selectedRelease) ? this.helpBuilderService.selectedRelease.name : '';

      this.tocAssetFormat = (assetChangeEvent) ? assetChangeEvent.helpAssetFormat : null;

      if (this.tocAssetFormat) {
        this.helpCenterService.createHelpToc(this.tocAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((helpToc) => {
          this.helpToc = helpToc;
          this.helpCenterService.setHelpToc(this.helpToc);
          this.setButtonStates();
        });
      } else {
        this.helpToc  = null;
        this.helpCenterService.setHelpToc(null);
      }
      this.currentNode = null;
      this.setButtonStates();
    });
  }

  public ngOnInit(): void {
    this.setButtonStates();
  }

  public ngOnDestroy() {
    // Let HelpCenter know it should return to the default TOC
    this.helpCenterService.setHelpToc(null);
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setButtonStates() {
    const unsavedChanges = true;
    this.canEdit = (this.helpToc && this.tocAssetFormat && (this.tocAssetFormat.status === HelpContentStatus.DEVELOPMENT) && this.helpCenterService.canEditContent);
    this.saveEnabled = (this.helpToc && unsavedChanges) ? this.tocAssetFormat && (this.tocAssetFormat.status === HelpContentStatus.DEVELOPMENT) : false;
    this.publishEnabled = this.canPublish();
    this.deleteEnabled = !!(this.tocAssetFormat);
    this.setDefaultEnabled = (this.assetFormatMgrMapped && this.tocAssetFormat && (this.tocAssetFormat.status === HelpContentStatus.DEVELOPMENT));
    this.linkEnabled = (this.assetFormatMgrAvail && this.tocAssetFormat && (this.tocAssetFormat.status === HelpContentStatus.DEVELOPMENT)  &&
                        !!this.currentNode && (this.assetFormatMgrAvail.format !== HelpContentType.PDF));
    this.unlinkEnabled = !!(this.currentNode && this.currentNode.data.assetId);
    this.viewAvailAssetFormatEnabled = true;
    this.viewMappedAssetFormatEnabled = true;
  }

  private canPublish(): boolean {
    return (this.helpToc && this.tocAssetFormat &&
            (this.tocAssetFormat.status === HelpContentStatus.DEVELOPMENT) &&
            this.tocAssetFormat.ticket &&
            (this.tocAssetFormat.ticket.length >= 6));
  }

  public onSelectedNodeChanged(selectedNode: TreeNode) {
    this.currentNode = selectedNode;
    if (selectedNode && selectedNode.data && selectedNode.data.assetId) {
      this.assetManagerCacheService.getHelpLink(selectedNode.data.assetId, selectedNode.data.formatType, HelpUtil.currentRelease, ReleaseMode.DEFAULT, DisplayMode.BEST_DEV_OR_PUB).pipe(takeUntil(this.destroy$)).subscribe((helpLink) => {
        if (helpLink) {
          this.assetMgrMapped = helpLink.assetMgr;
          this.assetFormatMgrMapped = helpLink.assetMgr.getFormatMgrForFormat(helpLink.helpAssetFormat.formatType);
          this.showHelpLink = helpLink;
          this.setButtonStates();
        }
      });

    } else {
      this.setButtonStates();
    }
  }

  public onNodeModified(event: TreeEvent) {
    event.treeModel.update();
    if (event.activateNodeId) {
      const tgtNode = event.treeModel.getNodeById(event.activateNodeId);
      if (tgtNode) {
        tgtNode.setActiveAndVisible();
      }
    }
    this.saveToc();
  }

  public onFieldModified() {
    this.saveToc();
    this.setButtonStates();
  }

  public onSaveClick() {
    this.saveToc();
  }

  public onAddNewAssetClick() {
    this.helpBuilderService.goToAssetEditor(null, null);
  }

  public onPublishClick() {
    this.assetManagerCacheService.publishHelpAssetFormat(this.helpCenterService.tocMgr, this.tocAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((updatedHelpAssetFormat) => {
      // Don't update this.helpAsset so that the instance help by this component is the cached instance.
      this.helpBuilderService.fireAssetChange(this.helpCenterService.tocMgr, null, this.tocAssetFormat, HelpUtil.getRelease(this.tocAssetFormat.release));
      this.setButtonStates();
    });
  }

  public onDeleteClick() {
    this.assetManagerCacheService.deleteHelpAssetFormat(this.helpCenterService.tocMgr, this.tocAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((deletedHelpAssetFormat) => {
      this.helpBuilderService.fireAssetChange(this.helpCenterService.tocMgr, null, this.tocAssetFormat, HelpUtil.getRelease(this.tocAssetFormat.release));
      this.helpToc = null;
      this.helpCenterService.setHelpToc(null);
      this.tocAssetFormat = null;
      this.setButtonStates();
    });
  }

  public onGoToEditAssetClick(mappedItem: boolean) {
    const assetMgr: AssetManager = (mappedItem) ? this.assetMgrMapped : this.assetMgrAvail;
    const helpAssetFormatMgr: AssetFormatManager = (mappedItem) ? this.assetFormatMgrMapped : this.assetFormatMgrAvail;
    this.helpBuilderService.goToAssetEditor(assetMgr, helpAssetFormatMgr.getVersionToEdit());
  }

  public onSetDefaultClicked() {
    if (this.helpToc && this.assetFormatMgrMapped) {
      this.helpToc.dfltAssetId = this.assetFormatMgrMapped.assetId;
      this.helpToc.dfltFormat = this.assetFormatMgrMapped.format;
      this.saveToc();
    }
  }
   public onViewInHelpCenterClick(mappedItem: boolean) {
    let assetMgr: AssetManager;
    let helpAssetFormat: HelpAssetFormat;
    if (!mappedItem && this.assetMgrAvail && this.assetFormatMgrAvail) {
      assetMgr = this.assetMgrAvail;
      helpAssetFormat = this.assetFormatMgrAvail.getVersionToEdit();
    } else if (mappedItem && this.assetMgrMapped && this.assetFormatMgrMapped)  {
      assetMgr = this.assetMgrMapped;
      helpAssetFormat = this.assetFormatMgrMapped.getVersionToEdit();
    }
    if (assetMgr && helpAssetFormat) {
      this.helpCenterService.goToLinkNoHistory(HelpLink.createTargetedHelpLink(assetMgr, helpAssetFormat));
    }
   }

  public onLinkClick() {
    if (this.currentNode && this.currentNode.data && this.assetFormatMgrAvail) {
      this.currentNode.data.assetId = this.assetFormatMgrAvail.assetId;
      this.currentNode.data.formatType = this.assetFormatMgrAvail.format;
      this.currentNode.data.name = this.assetFormatMgrAvail.currentName;
// TODO Need to revisit how org and role Ids are used here.  This may not be appropriate.
      const helpAsset: HelpAsset = this.assetMgrAvail.getHelpAssetInEffect(HelpUtil.currentRelease);
      this.currentNode.data.appliesToOrgIds = helpAsset.appliesToOrgIds;
      this.currentNode.data.appliesToRoleIds = helpAsset.appliesToRoleIds;
      this.showHelpLink = HelpLink.createTargetedHelpLink(this.assetMgrAvail, this.assetFormatMgrAvail.getVersionToEdit());
      this.saveToc();
    } else if (!this.currentNode.data) {
      this.logger.warn('data for current node is null.')
    }
  }

  public onUnlinkClick() {
    if (this.currentNode && this.currentNode.data) {
      this.currentNode.data.assetId = undefined;
      this.currentNode.data.formatType = undefined;
      this.currentNode.data.appliesToOrgIds = [];
      this.currentNode.data.appliesToRoleIds = [];
      this.helpCenterService.goToLinkNoHistory(new HelpLink());
      this.saveToc();
    } else if (!this.currentNode.data) {
      this.logger.warn('data for current node is null.')
    }
  }

  private saveToc() {
    if (this.helpToc) {
      return this.helpCenterService.updateFileContents(this.helpCenterService.tocMgr, this.tocAssetFormat, HelpFileType.JSON, this.helpToc.getJSONStr()).pipe(
        flatMap(() => {
          return this.assetManagerCacheService.saveHelpAssetFormat(this.helpCenterService.tocMgr, this.tocAssetFormat);
        }),
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.logger.debug('TOC file updated');
        this.notificationService.successMsg('TOC file updated');
      });
    }
  }

  public onAddFormatVersionClick() {
    this.addFormatVerPending = true;
  }

  public onAddVersionClick() {
    if (!this.helpCenterService.tocMgr) {
      this.logger.warn('No reference to tocManager when trying to create a new TOC version');
      return;
    }
    this.helpBuilderService.addAssetFormatVersion(this.helpCenterService.tocMgr, HelpContentType.TOC, this.addReleaseVer);
  }

  public onCancelVersionClick() {
    this.addFormatVerPending = false;
  }

  public onListSelectionChanged(assetFormatMgr: AssetFormatManager) {
    this.assetFormatMgrAvail = assetFormatMgr;
// TODO It would be *very* convenient for the formatMgr to have a ref to the assetMgr as a property
    if (assetFormatMgr) {
      this.assetManagerCacheService.getAssetMgrForId(assetFormatMgr.assetId).pipe(takeUntil(this.destroy$)).subscribe((assetMgr) => {
        this.assetMgrAvail = assetMgr;
        this.setButtonStates();
      });
    } else {
      this.assetMgrAvail = null;
    }
    this.setButtonStates();
  }
}
