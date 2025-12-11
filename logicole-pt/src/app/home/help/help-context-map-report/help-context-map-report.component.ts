import {Component, ViewChild, OnDestroy, OnInit, AfterViewInit, ElementRef} from '@angular/core';
import {LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {LcDataWrapperComponent} from '@lc-common-components';
import {HelpCenterService} from '../help-center/help-center.service';
import {LoggerService} from '@lc-logger-service';
import {fromEvent, merge, Subject} from 'rxjs';
import {debounceTime, takeUntil} from 'rxjs/operators';
import {HelpContextMap} from '../models/help-context-map.model';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {DomSanitizer, SafeUrl} from '@angular/platform-browser';
import {HelpUtil} from '../models/help-util';
import {HelpFileType} from '../models/help-file-type.enum';
import {saveAs} from 'file-saver';

@Component({
  selector: 'lc-help-context-map-report',
  templateUrl: './help-context-map-report.component.html',
  styleUrls: ['./help-context-map-report.component.scss']
})
export class HelpContextMapReportComponent implements OnInit, OnDestroy, AfterViewInit {

  public static EDIT_CONTEXT_MAP = 'EDIT_CONTEXT_MAP';

  @ViewChild('contextMapListWrapper', {static: true})
  public contextMapListWrapperComponent: LcDataWrapperComponent;
  public contextMapListWrapperSettings: LcDataWrapperSettings = {
    id: 'context-map-table',
    title: 'Help Context Maps',
    headerButtons: [],
    filterSettings: {
      fields: [
        'name',
        'appliesToState',
        'description',
        'status',
        'ticket'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'appliesToState', label: 'Applies To State'},
        {name: 'description', label: 'Description'},
        {name: 'status', label: 'Status'},
        {name: 'ticket', label: 'Ticket'},
        {name: 'assetIds.length', label: 'Content Count'}
      ],
      sortDirection: '-',
      defaultSortField: 'type'
    },
    exportSettings: {
      columns: [
        {
          header: 'Name',
          fieldName: 'name'
        },
        {
          header: 'Applies To State',
          fieldName: 'appliesToState'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Status',
          fieldName: 'status'
        },
        {
          header: 'Ticket',
          fieldName: 'ticket'
        },
        {
          header: 'Content Count',
          fieldName: 'assetIds.length'
        }
      ],
      generateHeaders: true,
      fileName: 'helpContextMaps',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  private fullList: Array<HelpContextMap>;
  public contextMapList: Array<HelpContextMap>;
  public trackContent: any;
  public selectedContextMap: HelpContextMap;
  public jsonDownloadURI: SafeUrl;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('contextMapTable') el: ElementRef;

  private goToContextMapEditorButton: LcHeaderButton = {
    text: 'Edit Map',
    actionId: HelpContextMapReportComponent.EDIT_CONTEXT_MAP,
    icon: '',
    tooltipSettings: {
      text: 'Edit Map',
      placement: 'right',
      ariaLabel: 'Edit Map'
    }
  };

  private downloadJSONButton: LcHeaderButton = {
    text: 'Download JSON',
    actionId: 'Download JSON',
    icon: '',
    tooltipSettings: {
      text: 'Download JSON',
      placement: 'right',
      ariaLabel: 'Download JSON'
    }
  };

  constructor(private logger: LoggerService,
              private domSanitizer: DomSanitizer,
              private helpBuilderService: HelpBuilderService,
              private helpCenterService: HelpCenterService) {
  }

  public ngOnInit() {
    this.helpCenterService.getAllHelpContextMaps().pipe(takeUntil(this.destroy$)).subscribe(data => {
      this.fullList = data;
      this.contextMapListWrapperComponent.populateDataList(this.fullList);
      this.contextMapListWrapperSettings.headerButtons = (this.fullList.length > 0) ? [this.downloadJSONButton] : [];
    });
  }

  public ngAfterViewInit(): void {
    this.handleClickAndDoubleClick();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onContextMapListDisplayUpdated(data: any) {
    this.contextMapList = data.length ? data : [];
  }

  public onContextMapClicked(contextMap: HelpContextMap) {
    this.selectedContextMap = contextMap;
    if (this.fullList.length > 0) {
      this.contextMapListWrapperSettings.headerButtons = (this.selectedContextMap) ? [this.downloadJSONButton, this.goToContextMapEditorButton] : [this.downloadJSONButton];
    } else {
      this.contextMapListWrapperSettings.headerButtons = (this.selectedContextMap) ? [this.downloadJSONButton] : [];
    }
  }

  public onHeaderButtonClicked(btnId) {
    if (btnId === HelpContextMapReportComponent.EDIT_CONTEXT_MAP) {
      this.goToMapEditor();
    } else if (btnId === 'Download JSON') {
      var jsonStr = JSON.stringify(this.fullList, null, 4);
      const data = new Blob([jsonStr], {type: 'text/plain;charset=utf-8'});
      saveAs(data, 'contextMaps.json');
    }
  }

  private goToMapEditor() {
    this.helpBuilderService.goToContextMapEditor(this.selectedContextMap);
  }

  private handleClickAndDoubleClick() {
    const el = this.el.nativeElement;
    const clickEvent = fromEvent<MouseEvent>(el, 'click');
    const dblClickEvent = fromEvent<MouseEvent>(el, 'dblclick');
    const eventsMerged = merge(clickEvent, dblClickEvent).pipe(debounceTime(300));
    eventsMerged.subscribe(
      (event) => {
        if (event.type === 'dblclick') {
          this.goToMapEditor();
        }
      }
    );
  }

// Alternate technique.  Works with:
// <a class="btn" title="Download JSON" [href]="jsonDownloadURI" download="download.json">Download JSON</a>
//  private formatDownloadLink() {
//
//    var theJSON = JSON.stringify(this.fullList, null, 4);
//    var uri = this.domSanitizer.bypassSecurityTrustUrl("data:text/json;charset=UTF-8," + encodeURIComponent(theJSON));
//    this.jsonDownloadURI = uri;
//  }

}
