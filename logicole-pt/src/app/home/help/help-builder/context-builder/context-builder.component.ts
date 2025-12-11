import {Component, EventEmitter, OnDestroy, OnInit, Output} from '@angular/core';
import {HelpContextMap} from '../../models/help-context-map.model';
import {HelpBuilderService} from '../help-builder.service';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {HelpContextMapOption} from '../../models/help-context-map-option.model';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {Constants} from '../../models/constants.model';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../../help-center/help-center.service';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionApiService} from '../../../access/permission-management/services/permission-api.service';

@Component({
  selector: 'lc-context-builder',
  templateUrl: './context-builder.component.html',
  styleUrls: ['./context-builder.component.scss']
})
export class ContextBuilderComponent implements OnInit, OnDestroy {

  public selectedState: string;
  public selectedMap: HelpContextMap;
  public publishedMap: HelpContextMap;
  public selectedMapVerId: string = '';
  public stateKeys: Array<string> = [];
  public options: Array<HelpContextMapOption> = [];
  public devMapVerExists: boolean;

  private contextMapList: HelpContextMap[] = [];
  private versionHash: { [key: string]: HelpContextMap } = {};


  @Output() public contextMapVerChange: EventEmitter<HelpContextMap> = new EventEmitter<HelpContextMap>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private permissionService: PermissionApiService,
              private utilService: UtilService,
              public helpBuilderService: HelpBuilderService,
              private helpCenterService: HelpCenterService) {

    this.stateKeys = this.helpBuilderService.allStateKeys;
  }

  public ngOnInit() {
    this.selectedMap = this.helpBuilderService.selectedContextMap;
    this.selectedMapVerId = (this.selectedMap) ? this.selectedMap.id : null;
    const state = (this.selectedMap) ? this.selectedMap.appliesToState : null;
    this.onStateInputChanged(state);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onStateInputChanged(val: string) {
    let matched = false;
    for (let i: number = 0; i < this.stateKeys.length; i++) {
      if (this.stateKeys[i] === val) {
        matched = true;
        break;
      }
    }

    if (matched || (val === '')) {
      this.selectedState = val;
      this.refreshMapList();
    }
  }

  public onSelectedVersionChanged(val: string) {
    this.setMapVer(this.versionHash[val]);
  }

  public newMapCreated(newMap: HelpContextMap) {
    this.contextMapList.push(newMap);
    this.selectedMap = newMap;
    this.createMapVerOptions();
  }

  public mapPublished(deletedDevVer: HelpContextMap, publishedMap: HelpContextMap) {
    for (let i = 0; i < this.contextMapList.length; i++) {
      if (this.contextMapList[i].id === publishedMap.id) {
        this.contextMapList[i] = publishedMap;
        break;
      }
    }
    if (deletedDevVer) {
      for (let i = 0; i < this.contextMapList.length; i++) {
        if (this.contextMapList[i].id === deletedDevVer.id) {
          this.contextMapList.splice(i, 1);
          break;
        }
      }
    }
    this.createMapVerOptions();
  }

  public mapDeleted(deletedMap: HelpContextMap) {
    for (let i = 0; i < this.contextMapList.length; i++) {
      if (this.contextMapList[i].id === deletedMap.id) {
        this.contextMapList.splice(i, 1);
        break;
      }
    }
    this.createMapVerOptions();
  }

  private refreshMapList() {
    this.helpCenterService.getContextMapList(this.selectedState, true, Constants.ANY_STATUS).pipe(takeUntil(this.destroy$)).subscribe((mapArr) => {
      this.contextMapList = [];
      for (const map of mapArr) {
        if (map) {
          map.configureForEditing();
          this.contextMapList.push(map);
        }
      }
      this.createMapVerOptions();
    });
  }

  private createMapVerOptions() {
    this.options = [];
    this.versionHash = {};

    let pubVerCount = 0;
    let devVerCount = 0;
    let defaultVerId = null;

    for (let i = 0; i < this.contextMapList.length; i++) {
      const map = this.contextMapList[i];
      if (!this.versionHash[map.id]) {
        this.versionHash[map.id] = map;

        const dt = new Date(map._metadata.modifiedDate);
        const modifiedDateTime = this.utilService.formatDate(dt) + ' ' + this.utilService.getTime(new Date(dt));
        const opt: HelpContextMapOption = new HelpContextMapOption(map, modifiedDateTime);

        this.options.push(opt);

        if (opt.status === HelpContentStatus.PUBLISHED) {
          this.publishedMap = map;
          pubVerCount++;
          if (!defaultVerId) {
            defaultVerId = opt.id;
          }
        } else if (opt.status === HelpContentStatus.DEVELOPMENT) {
          defaultVerId = opt.id;
          devVerCount++;
        }
      } else {
        this.logger.warn('Context-builder attempting to add a map version that already exists.');
      }
    }

    this.devMapVerExists = (devVerCount > 0);

    if (devVerCount > 1) {
      this.logger.warn('Multiple dev versions exist for map: ' + this.selectedState);
    }
    if (pubVerCount > 1) {
      this.logger.warn('Multiple pub versions exist for map:' + this.selectedState);
    }

    this.options.sort((a: HelpContextMapOption, b: HelpContextMapOption) => {
      return (b.sortBy - a.sortBy);
    });

    // Select the default map version.
    const currentVerId = (this.selectedMap) ? this.selectedMap.id : '';
    if (this.versionHash[currentVerId]) {
      // The currently selected map is still valid. Use it.
      this.setMapVer(this.versionHash[currentVerId]);
    } else if (defaultVerId && this.versionHash[defaultVerId]) {
      // Use the default map version.
      this.setMapVer(this.versionHash[defaultVerId]);
    } else {
      // Setting helpContextMap to null.
      this.setMapVer(null);
    }
  }

  private setMapVer(helpContextMap: HelpContextMap) {
    this.selectedMap = helpContextMap;
    this.selectedMapVerId = (this.selectedMap) ? this.selectedMap.id : null;
    this.contextMapVerChange.emit(this.selectedMap);
  }
}
