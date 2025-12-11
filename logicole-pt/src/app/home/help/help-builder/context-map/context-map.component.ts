import {AfterViewChecked, Component, EventEmitter, Input, OnDestroy, Output, ViewChild} from '@angular/core';
import {HelpContextMap} from '../../models/help-context-map.model';
import {HelpBuilderService} from '../help-builder.service';
import {LoggerService} from '@lc-logger-service';
import {LcTextInputComponent} from '@lc-common-components';
import {Constants} from '../../models/constants.model';
import {Subject} from 'rxjs';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {HelpLink} from '../../models/help-link.model';
import {HelpContextNavComponent} from '../../help-center/help-context-nav/help-context-nav.component';

@Component({
  selector: 'lc-context-map',
  templateUrl: './context-map.component.html'
})
export class ContextMapComponent implements AfterViewChecked, OnDestroy {

  public _helpContextMap: HelpContextMap;
  public helpContentStatus = HelpContentStatus;
  public selectedAssetFormat: HelpAssetFormat;

  public tabNamedChanged: boolean;
  public ticketValChanged: boolean;
  public descrChanged: boolean;
  public readOnly: boolean;
  public canPublish: boolean;
  public focusListenersSet: boolean;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('helpContextMapComp') public helpContextMapComp: HelpContextNavComponent;
  @ViewChild('tabNameInputComponent') public tabNameInput: LcTextInputComponent;
  @ViewChild('ticketInputComponent') public ticketInput: LcTextInputComponent;
  @ViewChild('descrInputComponent') public descrInput: LcTextInputComponent;

  @Output() public selectionChange: EventEmitter<HelpLink> = new EventEmitter<HelpLink>();
  @Output() public mapDataChange: EventEmitter<number> = new EventEmitter<number>();
  @Output() public canPublishChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  constructor(private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpCenterService: HelpCenterService,
              private helpBuilderService: HelpBuilderService) {
  }

  public ngAfterViewChecked() {
    if (!this.focusListenersSet) {
      if (this.tabNameInput) {
        this.tabNameInput.registerOnTouched(() => {
          this.onTabNameLostFocus();
        });
      }
      if (this.ticketInput) {
        this.ticketInput.registerOnTouched(() => {
          this.onTicketLostFocus();
        });
      }
      if (this.descrInput) {
        this.descrInput.registerOnTouched(() => {
          this.onDescriptionLostFocus();
        });
      }
      this.focusListenersSet = true
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpContextMap(map: HelpContextMap) {
    this.focusListenersSet = false;
    this.readOnly = (!map || (map.status !== this.helpContentStatus.DEVELOPMENT));
    this._helpContextMap = map;
    this.tabNamedChanged = false;
    this.ticketValChanged = false;
    this.descrChanged = false;
    this.checkCanPublish();
  }

  public onLinkSelected(helpLink: HelpLink) {
    if (this.selectedAssetFormat && helpLink && helpLink.helpAssetFormat && (helpLink.helpAssetFormat.id === this.selectedAssetFormat.id)) {
      // Clicking on the selected content un-selects it.
      this.selectedAssetFormat = null;
      this.selectionChange.emit(helpLink);
    } else {
      this.selectedAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
      this.selectionChange.emit(helpLink);
    }
  }

  public onTabNameChanged() {
    this.tabNamedChanged = true;
    this.checkCanPublish();
  }

  public onDescriptionChanged() {
    this.descrChanged = true;
  }

  public onTicketChanged() {
    this.ticketValChanged = true;
    this.checkCanPublish();
  }

  public onTabNameLostFocus() {
    if (this.tabNamedChanged) {
      this.mapDataChange.emit(Constants.MAP_EVENT_MAP_UPDATED);
    }
  }

  public onTicketLostFocus() {
    if (this.ticketValChanged) {
      this.mapDataChange.emit(Constants.MAP_EVENT_MAP_UPDATED);
    }
  }

  public onDescriptionLostFocus() {
    if (this.descrChanged) {
      this.mapDataChange.emit(Constants.MAP_EVENT_MAP_UPDATED);
    }
  }

  private checkCanPublish() {
    const newVal = (this._helpContextMap) ? this._helpContextMap.canBePublished() : false;
    if ((this.canPublish === undefined) || (this.canPublish !== newVal)) {
      this.canPublish = newVal;
      this.canPublishChange.emit(this.canPublish);
    }
  }

}
