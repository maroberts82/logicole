import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {HelpContextMap} from '../../models/help-context-map.model';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder.service';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManager} from '../../models/asset-manager';

@Component({
  selector: 'lc-asset-list',
  templateUrl: './asset-list.component.html',
  styleUrls: ['./asset-list.component.scss']
})
export class AssetListComponent implements OnInit, OnDestroy {
  @ViewChild('assetListWrapper', {static: true})
  public assetListWrapperComponent: LcDataWrapperComponent;
  public assetListWrapperSettings: LcDataWrapperSettings = {
    id: '',
    title: 'Asset List',
    filterSettings: {
      fields: [
        'name',
        'assetId',
        'firstRel'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Title'},
        {name: 'assetId', label: 'Asset Id'},
        {name: 'firstRel', label: 'First Release'}
      ],
      sortDirection: '-',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {
          header: 'Title',
          fieldName: 'name'
        },
        {
          header: 'Asset Id',
          fieldName: 'assetId'
        },
        {
          header: 'First Release',
          fieldName: 'firstRel'
        }
      ],
      generateHeaders: true,
      fileName: 'helpCenterAssets',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };


  public assetMgrList: Array<AssetManager>;
  public trackContent: any;
  public selectedAsset: AssetManager;
  private currentMap: HelpContextMap;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public selectionChange: EventEmitter<AssetManager> = new EventEmitter<AssetManager>();

  constructor(private logger: LoggerService,
              private helpCenterService: HelpCenterService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpBuilderService: HelpBuilderService) {

//    this.selectedAsset = this.helpBuilderService.selectedAvailableAsset;

    if (this.helpBuilderService.itemsPerPage) {
      this.assetListWrapperSettings.paginationSettings.itemsPerPage = this.helpBuilderService.itemsPerPage;
    }
  }

  public ngOnInit(): void {
    this.assetManagerCacheService.getAssetMgrList().pipe(takeUntil(this.destroy$)).subscribe((list) => {
      this.assetMgrList = list;
      this.assetListWrapperComponent.populateDataList(this.assetMgrList);
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  public set contextMap(helpContextMap: HelpContextMap) {
    this.currentMap = helpContextMap;
    if (this.selectedAsset && !this.isAvailable(this.selectedAsset)) {
      this.select(null);
    }
  }

// TODO This is called from the template which is NOT good.  Try to find a way to mark unavailable rows without calling a function.
  public isAvailable(assetMgr: AssetManager): boolean {
    if (assetMgr) {
      return ((this.currentMap) ? !this.currentMap.containsAssetId(assetMgr.assetId) : true);
    }
    return false;
  }

  public select(assetMgr: AssetManager) {
    const availForSelection = this.isAvailable(assetMgr);

    if (!assetMgr) {
      this.selectedAsset = null;
      this.selectionChange.emit(this.selectedAsset);
    } else if (this.selectedAsset && availForSelection && (assetMgr.assetId === this.selectedAsset.assetId)) {
      // Clicking on the selected content un-selects it.
      this.selectedAsset = null;
      this.selectionChange.emit(this.selectedAsset);
    } else if (availForSelection) {
      this.selectedAsset = assetMgr;
      this.selectionChange.emit(this.selectedAsset);
    }
  }

  public onAssetListDisplayUpdated(data: any) {
    this.assetMgrList = data.length ? data : [];
    this.helpBuilderService.itemsPerPage = this.assetListWrapperSettings.paginationSettings.itemsPerPage;
  }

}
