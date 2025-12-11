import {Component, ViewChild, OnDestroy, OnInit, ElementRef, AfterViewInit} from '@angular/core';
import {LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {LcDataWrapperComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {fromEvent, merge, Subject} from 'rxjs';
import {debounceTime, takeUntil} from 'rxjs/operators';
import {AssetFormatManager} from '../models/asset-format-manager';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {HelpBuilderService} from '../help-builder/help-builder.service';

@Component({
  selector: 'lc-help-content-report',
  templateUrl: './help-content-report.component.html',
  styleUrls: ['./help-content-report.component.scss']
})
export class HelpContentReportComponent implements OnInit, OnDestroy, AfterViewInit {
  public static VIEW_ASSET_FORMAT: string = 'VIEW_ASSET_FORMAT';

  @ViewChild('contentListWrapper', {static: true})
  public contentListWrapperComponent: LcDataWrapperComponent;
  public contentListWrapperSettings: LcDataWrapperSettings = {
    id: 'content-usage-summary-table',
    title: 'Help Content Report',
    headerButtons: [],
    filterSettings: {
      fields: [
        'currentName',
        'assetId',
        'format',
        'sampleAssetFormat.ticket',
        'sampleAssetFormat.lastModifiedBy'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'currentName', label: 'Title'},
        {name: 'assetId', label: 'Asset Id'},
        {name: 'format', label: 'Format'},
        {name: 'sampleAssetFormat.ticket', label: 'Ticket'},
        {name: 'pubVerCount', label: 'Published Versions'},
        {name: 'reviewCount', label: 'In Development Versions'},
        {name: 'sampleAssetFormat.lastModifiedBy', label: 'Last Modified By'}
      ],
      sortDirection: '-',
      defaultSortField: 'type'
    },
    exportSettings: {
      columns: [
        {header: 'Title', fieldName: 'name'},
        {header: 'Asset Id', fieldName: 'assetId'},
        {header: 'Format', fieldName: 'format'},
        {header: 'Ticket', fieldName: 'sampleAssetFormat.ticket'},
        {header: 'Published Versions', fieldName: 'pubVerCount'},
        {header: 'In Development Versions', fieldName: 'reviewVerCount'},
        {header: 'Last Modified By', fieldName: 'sampleAssetFormat.lastModifiedBy'}
      ],
      generateHeaders: true,
      fileName: 'helpAssetFormats',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  public fullList: Array<AssetFormatManager> = [];
  public trackContent: any;
  public selectedFormatMgr: AssetFormatManager;

  @ViewChild('contentTable') el: ElementRef;

  private goToAssetEditorButton: LcHeaderButton = {
    text: 'Edit Selection',
    actionId: HelpContentReportComponent.VIEW_ASSET_FORMAT,
    icon: '',
    tooltipSettings: {
      text: 'Edit Selection',
      placement: 'right',
      ariaLabel: 'Edit Selection'
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpBuilderService: HelpBuilderService) {

    this.assetManagerCacheService.recacheComplete$.pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.getAssetFormatMgrList();
    });
  }

  public ngOnInit() {
    this.getAssetFormatMgrList();
  }

  private getAssetFormatMgrList() {
    this.assetManagerCacheService.getAssetFormatManagerList().pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.fullList = data;
      this.contentListWrapperComponent.populateDataList(this.fullList);
    });
  }

  public ngAfterViewInit(): void {
    this.handleClickAndDoubleClick();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onHeaderButtonClicked(btnId) {
    if (btnId === HelpContentReportComponent.VIEW_ASSET_FORMAT) {
      this.goToAssetEditor();
    }
  }

  public onSelect(assetFormatMgr: AssetFormatManager) {
    this.selectedFormatMgr = assetFormatMgr;
    this.contentListWrapperSettings.headerButtons = (this.selectedFormatMgr) ? [this.goToAssetEditorButton] : [];
  }

  private goToAssetEditor() {
    this.assetManagerCacheService.getAssetMgrForId(this.selectedFormatMgr.assetId).pipe(takeUntil(this.destroy$)).subscribe((assetMgr) => {
      if (assetMgr) {
        this.helpBuilderService.goToAssetEditor(assetMgr, this.selectedFormatMgr.getVersionToEdit());
      }
    });
  }

  public onContentListDisplayUpdated(data: any) {
    this.fullList = data.length ? data : [];
  }

  private handleClickAndDoubleClick() {
    const el = this.el.nativeElement;
    const clickEvent = fromEvent<MouseEvent>(el, 'click');
    const dblClickEvent = fromEvent<MouseEvent>(el, 'dblclick');
    const eventsMerged = merge(clickEvent, dblClickEvent).pipe(debounceTime(300));
    eventsMerged.subscribe(
      (event) => {
        if (event.type === 'dblclick') {
          this.goToAssetEditor();
        }
      }
    );
  }


}
