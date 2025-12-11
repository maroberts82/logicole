import {AfterViewChecked, Component, Input, OnInit, ViewChild} from '@angular/core';
import {HelpAsset} from '../../models/help-asset.model';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {Organization, Role} from '@lc-app-models';
import {HelpCenterService} from '../../help-center/help-center.service';
import {UtilService} from '../../../../services/util.service';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {flatMap, takeUntil} from 'rxjs/operators';
import {of, Subject} from 'rxjs';
import {HelpUtil} from '../../models/help-util';
import {HelpBuilderService} from '../help-builder.service';
import {LcTextInputComponent} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {AssetManager} from '../../models/asset-manager';

@Component({
  selector: 'lc-asset-field-editor',
  templateUrl: './asset-field-editor.component.html'
})
export class AssetFieldEditorComponent implements OnInit, AfterViewChecked {

  public _helpAsset: HelpAsset;
  public newHelpAsset: boolean = true;
  public organizationCollapsed: boolean = true;
  public roleCollapsed: boolean = true;
  public appAreas: Array<string> = [];
  public modifiedDateFormatted: string;
  public viewRelease: string;
  public formatList: string[] = HelpUtil.formatList;

  public unsavedChanges: boolean = false;
  public savedDisabled: boolean = false;
  public canEdit: boolean = true;
  public saveEnabled: boolean = true;
  public publishEnabled: boolean = true;
  public deleteEnabled: boolean = true;

  @ViewChild('nameInputComponent') public nameInput: LcTextInputComponent;
  @ViewChild('descrInputComponent') public descrInput: LcTextInputComponent;
  @ViewChild('ticketInputComponent') public ticketInput: LcTextInputComponent;
  @ViewChild('appAreaInputComponent') public appAreaInput: LcTextInputComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private mainNavService: MainNavService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpBuilderService: HelpBuilderService,
              public helpCenterService: HelpCenterService) {

    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe((assetChangeEvent) => {
      this.viewRelease = (this.helpBuilderService.selectedRelease) ? this.helpBuilderService.selectedRelease.name : '';
    });

  }

  public ngOnInit(): void {
    this.appAreas = this.helpBuilderService.getAppAreas();
    this.setButtonStates();
  }

  public ngAfterViewChecked() {
    if (this.nameInput) {
      this.nameInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
    if (this.descrInput) {
      this.descrInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
    if (this.ticketInput) {
      this.ticketInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
    if (this.appAreaInput) {
      this.appAreaInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
  }

  private setButtonStates() {
    this.canEdit = (this._helpAsset && (this._helpAsset.status === HelpContentStatus.DEVELOPMENT));
    this.saveEnabled = this.newHelpAsset;
    this.publishEnabled = this.canPublish();
    this.deleteEnabled = true;
  }

  private canPublish(): boolean {
    return (this._helpAsset &&
      (this._helpAsset.status === HelpContentStatus.DEVELOPMENT) &&
      this._helpAsset.ticket &&
      (this._helpAsset.ticket.length >= 6));
  }

  @Input()
  public set helpAsset(helpAsset: HelpAsset) {
    this._helpAsset = (helpAsset) ? helpAsset : new HelpAsset();
    this.newHelpAsset = !helpAsset;
    this.viewRelease = (this.helpBuilderService.selectedRelease) ? this.helpBuilderService.selectedRelease.name : '';
    const dt = (this._helpAsset) ? new Date(this._helpAsset._metadata.modifiedDate) : new Date();
    this.modifiedDateFormatted = this.utilService.formatDate(dt) + ' ' + this.utilService.getTime(new Date(dt));
    this.setButtonStates();
  }

  public onLostFocus() {
    if (this.unsavedChanges) {
      this.save();
    }
  }

  public onTextInputChanged($event) {
    this.unsavedChanges = true;
    this.setButtonStates();
  }
  // TODO Don't need both onKeyUp() and onTextInputChanged()
  public onKeyUp() {
    this.unsavedChanges = true;
    this.setButtonStates();
  }
  public onDropdownValueChange() {
    this.unsavedChanges = true;
    this.setButtonStates();
  }

  public onSaveClick() {
    if (this.newHelpAsset) {
      this.saveNew();
    } else {
      this.save();
    }
  }

  private saveNew() {
    if (!this._helpAsset.assetId.match(/^\d{4}$/)) {
      this.notificationService.warningMsg('Asset ID must be a 4 digit number.');
    } else {
      this._helpAsset.release = HelpUtil.currentRelease.name;
      this._helpAsset.name = 'TBD';
      this.savedDisabled = false;
      this.setButtonStates();

      let existingAssetMgr: AssetManager;

      this.assetManagerCacheService.getAssetMgrForId(this._helpAsset.assetId).pipe(
        flatMap((assetMgr) => {
          if (assetMgr) {
            existingAssetMgr = assetMgr;
            return of(null);
          } else {
            return this.assetManagerCacheService.saveHelpAsset(this._helpAsset);
          }
        }),
        flatMap((updatedHelpAsset) => {
          if (updatedHelpAsset) {
            this.helpAsset = updatedHelpAsset;
            return this.assetManagerCacheService.getAssetMgrForId(updatedHelpAsset.assetId);
          } else {
            return of(existingAssetMgr);
          }
        }),
        takeUntil(this.destroy$)
      ).subscribe((newAssetMgr) => {
        if (existingAssetMgr) {
          this.notificationService.warningMsg('Asset Id ' + this._helpAsset.assetId + ' already exists.');
        }
        this.helpBuilderService.fireAssetChange(newAssetMgr, this._helpAsset, null, HelpUtil.currentRelease);
        this.unsavedChanges = false;
        this.setButtonStates();
// TODO Cleanup revealed redundant calls -> test
//        this.helpBuilderService.fireAssetChange(this.helpBuilderService.editingAssetMgr, this._helpAsset, null, HelpUtil.getRelease(this._helpAsset.release));
      });
    }
  }

  private save() {
    this.savedDisabled = false;
    this.setButtonStates();
    this.assetManagerCacheService.saveHelpAsset(this._helpAsset).pipe(takeUntil(this.destroy$)).subscribe((updatedHelpAsset) => {
      // TODO Revisit.  Verify this.helAsset is updated without replacing with the updated version.
      // Don't update this.helpAsset so that the instance help by this component is the cached instance.
      // this.helpAsset = updatedHelpAsset;
      this.unsavedChanges = false;
      this.setButtonStates();
      this.helpBuilderService.fireAssetChange(this.helpBuilderService.editingAssetMgr, this._helpAsset, null, HelpUtil.getRelease(this._helpAsset.release));
    });
  }

  public onPublishClick() {
    this.assetManagerCacheService.publishHelpAsset(this._helpAsset).pipe(takeUntil(this.destroy$)).subscribe((updatedHelpAsset) => {
      // Don't update this.helpAsset so that the instance held by this component is the cached instance.
      this.helpBuilderService.fireAssetChange(this.helpBuilderService.editingAssetMgr, this._helpAsset, null, HelpUtil.getRelease(this._helpAsset.release));
    });
  }

  public onDeleteClick() {
    this.assetManagerCacheService.deleteHelpAsset(this._helpAsset).pipe(takeUntil(this.destroy$)).subscribe((deletedHelpAsset) => {
      this.helpBuilderService.fireAssetChange(this.helpBuilderService.editingAssetMgr, this._helpAsset, null, HelpUtil.getRelease(this._helpAsset.release));
      this._helpAsset = null;
    });
  }

//  private fireAssetModified() {
//    this.helpBuilderService.fireAssetChange(this.helpBuilderService.editingAssetMgr, this._helpAsset, null, HelpUtil.getRelease(this._helpAsset.release));
//  }

  public onOrgSelectionChanged(orgs: Array<Organization>) {
    if (this._helpAsset && orgs) {
      this._helpAsset.appliesToOrgIds = [];
      for (let i = 0; i < orgs.length; i++) {
        this._helpAsset.appliesToOrgIds.push(orgs[i].id);
      }
      this.save();
    }
  }

  public onRoleSelectionChanged(roles: Array<Role>) {
    if (this._helpAsset && roles) {
      this._helpAsset.appliesToRoleIds = [];
      for (let i = 0; i < roles.length; i++) {
        this._helpAsset.appliesToRoleIds.push(roles[i].id);
      }
      this.save();
    }
  }
}
