import {Component, OnInit, OnDestroy, Input, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {flatMap, takeUntil} from 'rxjs/operators';
import {HelpUtil} from '../../models/help-util';
import {HelpCenterService} from '../help-center.service';
import {LoggerService} from '@lc-logger-service';
import {HelpFileType} from '../../models/help-file-type.enum';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {HelpTable} from './help-table.model';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManager} from '../../models/asset-manager';
import {HelpContentType} from '../../models/help-content-type.enum';
import {AssetManagerCacheService} from '../asset-manager-cache.service';
import {DisplayMode} from '../../models/display-mode.enum';
import {ReleaseMode} from '../../models/release-mode.enum';
import {Release} from '../../models/release.model';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-help-table',
  templateUrl: './help-table.component.html'
})
export class HelpTableComponent implements OnInit, OnDestroy {

  @ViewChild('contentListWrapper', {static: true})
  public contentListWrapperComponent: LcDataWrapperComponent;
  public contentListWrapperSettings: LcDataWrapperSettings = {
    id: 'help-content-table',
    title: '',
    headerButtons: [],
    filterSettings: {
      fields: [
        'name',
        'description',
        'appArea',
        'assetId'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Title'},
        {name: 'description', label: 'Description'},
        {name: 'appArea', label: 'Application Area'},
        {name: 'assetId', label: 'Asset Id'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {header: 'Title', fieldName: 'name'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Application Area', fieldName: 'appArea'},
        {header: 'Asset Id', fieldName: 'assetId'},
        {header: 'Release', fieldName: 'release'},
      ],
      generateHeaders: true,
      fileName: 'helpCenterContent',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  public tableTitle: string = 'No title';
  public helpTable: HelpTable;
  public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public helpContentType = HelpContentType;
  public fullList: Array<AssetManager> = [];
  public filteredList: Array<AssetManager> = [];
  public _displayMode: DisplayMode;
  public releaseMode: ReleaseMode;
  public releaseList: Release[];
  public trackContent: any;
  public ht: number;
  public selectedAssetMgr: AssetManager;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpCenterService: HelpCenterService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this._helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.getJSONFile();
  }

  private getJSONFile() {
    if (this.assetMgr && this._helpAssetFormat) {
      this.helpCenterService.getFileContents(this.assetMgr, this._helpAssetFormat, HelpFileType.JSON)
        .pipe(
          flatMap((data) => {
            if (data && (data.length === 0)) {
              this.logger.warn('Content JSON file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
              this.helpTable = new HelpTable();
            } else {
              this.helpTable = new HelpTable(JSON.parse(HelpUtil.bin2String(data)));
            }
            this.setTitle();
            this.releaseList = HelpUtil.getReleaseListForSearchCriteria(this.helpTable.criteria);
            this.releaseMode = HelpUtil.getReleaseMode(this.helpTable.criteria.releaseMode);
            return this.assetManagerCacheService.getAssetMgrListForCriteria(this.helpTable.criteria);
          }),
          takeUntil(this.destroy$)
        )
        .subscribe((assetMgrList) => {
          this.fullList = [];
          for (let i = 0; i < assetMgrList.length; i++) {
            if (!assetMgrList[i].isTableOrTOCFormatOnly()) {
              this.fullList.push(assetMgrList[i]);
            }
          }
          this.contentListWrapperComponent.populateDataList(this.fullList);
        });
    } else {
      this.setTitle();
    }
  }

  @Input()
  set totalHt(ht: number) {
    this.ht = ht;
  }

  @Input()
  set displayMode(displayMode: DisplayMode) {
    this._displayMode = displayMode;
    this.setTitle();
  }

  private setTitle() {
    if (this._helpAssetFormat) {
      this.tableTitle = (this.helpTable && this.helpTable.title) ? this.helpTable.title : ((this.assetMgr) ? this.assetMgr.name : 'Training Asset ' + this._helpAssetFormat.assetId);
      if ((this._displayMode === DisplayMode.BEST_DEV_OR_PUB) && (this._helpAssetFormat.status !== HelpContentStatus.DEVELOPMENT)) {
        this.tableTitle += ' (Not Dev Version)';
      }
      if ((this._displayMode === DisplayMode.BEST_PUB) && (this._helpAssetFormat.status !== HelpContentStatus.PUBLISHED)) {
        this.tableTitle += ' (Not Pub Version)';
      }
    } else {
      this.tableTitle = 'No Help Content identified';
    }
  }

  public onSelect(assetMgr: AssetManager) {
    this.selectedAssetMgr = assetMgr;
  }

  public onContentListDisplayUpdated(data: any) {
    this.filteredList = data.length ? data : [];
  }
}
