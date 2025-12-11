import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {HelpContextMap} from '../../models/help-context-map.model';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder.service';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetFormatManager} from '../../models/asset-format-manager';

@Component({
  selector: 'lc-asset-format-list',
  templateUrl: './asset-format-list.component.html',
  styleUrls: ['./asset-format-list.component.scss']
})
export class AssetFormatListComponent implements OnInit, OnDestroy {

  @ViewChild('assetFormatListWrapper', {static: true})
  public assetFormatListWrapperComponent: LcDataWrapperComponent;
  public assetFormatListWrapperSettings: LcDataWrapperSettings = {
    id: '',
    title: 'Asset Format List',
    filterSettings: {
      fields: [
        'currentName',
        'assetId',
        'format',
        'firstRel'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'currentName', label: 'Title'},
        {name: 'assetId', label: 'Asset Id'},
        {name: 'format', label: 'Format'},
        {name: 'firstRel', label: 'First Release'}
      ],
      sortDirection: '-',
      defaultSortField: 'currentName'
    },
    exportSettings: {
      columns: [
        {
          header: 'Title',
          fieldName: 'currentName'
        },
        {
          header: 'Asset Id',
          fieldName: 'assetId'
        },
        {
          header: 'Format',
          fieldName: 'format'
        },
        {
          header: 'First Release',
          fieldName: 'firstRel'
        }
      ],
      generateHeaders: true,
      fileName: 'helpCenterAssetFormats',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public assetFormatMgrList: Array<AssetFormatManager>;
  public trackContent: any;
  public selectedAssetFormatMgr: AssetFormatManager;
  private currentMap: HelpContextMap;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public selectionChange: EventEmitter<AssetFormatManager> = new EventEmitter<AssetFormatManager>();

  constructor(private logger: LoggerService,
              private helpCenterService: HelpCenterService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpBuilderService: HelpBuilderService) {

//    this.selectedAssetFormatMgr = this.helpBuilderService.selectedAvailableAssetFormatMgr;

    if (this.helpBuilderService.itemsPerPage) {
      this.assetFormatListWrapperSettings.paginationSettings.itemsPerPage = this.helpBuilderService.itemsPerPage;
    }
  }

  public ngOnInit(): void {
    this.assetManagerCacheService.getAssetFormatManagerList().pipe(takeUntil(this.destroy$)).subscribe((list) => {
      this.assetFormatMgrList = list;
      this.assetFormatListWrapperComponent.populateDataList(this.assetFormatMgrList);
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

// TODO This is called from the template which is not good.  Try to find a way to mark unavailable rows without calling a function.
  public isAvailable(assetFormatMgr: AssetFormatManager): boolean {
    if (assetFormatMgr) {
      return ((this.currentMap) ? !this.currentMap.containsAssetId(assetFormatMgr.assetId) : true);
    }
    return false;
  }

  private selectAssetByAssetId(assetId: string, formatType: string) {
    for (let i = 0; i < this.assetFormatMgrList.length; i++) {
      if ((this.assetFormatMgrList[i].assetId === assetId) && (this.assetFormatMgrList[i].format === formatType)) {
        this.select(this.assetFormatMgrList[i]);
        return;
      }
    }
  }

  public select(assetFormatMgr: AssetFormatManager) {
    const availForSelection = this.isAvailable(assetFormatMgr);
    if (!assetFormatMgr) {
      this.selectedAssetFormatMgr = null;
      this.selectionChange.emit(this.selectedAssetFormatMgr);
    } else if (this.selectedAssetFormatMgr && availForSelection && (assetFormatMgr.assetId === this.selectedAssetFormatMgr.assetId) && (assetFormatMgr.format === this.selectedAssetFormatMgr.format)) {
      // Clicking on the selected content un-selects it.
      this.selectedAssetFormatMgr = null;
      this.selectionChange.emit(this.selectedAssetFormatMgr);
    } else if (availForSelection) {
      this.selectedAssetFormatMgr = assetFormatMgr;
      this.selectionChange.emit(this.selectedAssetFormatMgr);
    }
  }

  public onAssetFormatListDisplayUpdated(data: any) {
    this.assetFormatMgrList = data.length ? data : [];
    this.helpBuilderService.itemsPerPage = this.assetFormatListWrapperSettings.paginationSettings.itemsPerPage;
  }

}
