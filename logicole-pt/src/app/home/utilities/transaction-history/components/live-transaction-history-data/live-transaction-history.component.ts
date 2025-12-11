import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';

import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {SearchResult} from '../../../../../models/search-result.model';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {BusinessEventHistory} from '../../models/business-event-history.model';
import {TransactionHistoryService} from '../../services/transaction-history.service';
import {AreaConstants} from '../../models/area-constants';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-live-transaction-history',
  templateUrl: './live-transaction-history.component.html'
})
export class LiveTransactionHistoryComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public area: string = '';

  @Output()
  public refreshEmitter = new EventEmitter();

  @ViewChild('transactionHistoryWrapper', {static: false})
  public transactionHistoryWrapper: LcDataWrapperComponent;

  public displayData: BusinessEventHistory[];
  public isLoading: boolean;
  public maxRecordInfoMessage: string = '';
  public transactionHistoryData: Array<BusinessEventHistory> = new Array<BusinessEventHistory>();
  public shown: boolean = false;

  public AreaConstants = AreaConstants;

  public transactionHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'transactionHistoryWrapper',
    title: 'Transaction History',
    showRefresh: true,
    showExport: true,
    exportSettings: {
      fileName: 'transactionHistory'
    },
    dataFields: [
      {name: 'documentId', label: 'Document Number', sortable: true, filterable: true, exportable: true, clickCallback: (data: BusinessEventHistory) => this.onDetailClick(data)},
      {name: 'businessEventType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'eventDate', label: 'Date', dataType: 'dateTime', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'itemEnterpriseProductIdentifier', label: 'Enterprise Product Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'customerItemIdentifier', label: 'Catalog Item Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'isReversal', label: 'Reversal', sortable: true, filterable: true, exportable: true},
      {name: 'userName', label: 'User Name', sortable: true, filterable: true, exportable: true},
      {name: 'managedBy', label: 'Organization Name', sortable: true, filterable: true, exportable: true}
    ],
    paginationSettings: {itemsPerPage: 25}
  };

  constructor(private notificationService: NotificationService,
              private searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              public logger: LoggerService,
              private utilService: UtilService,
              private transactionHistorySelectorService: TransactionHistoryService,
              private transactionHistoryApiService: TransactionHistoryApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public processSearchResponse(response: SearchResult<BusinessEventHistory>): void {
    this.transactionHistoryData = response.results;
    this.populateDataWrapper();
    this.evaluateRecordLimits(response.total, response.limit);
  }

  public populateDataWrapper() {
    if (this.transactionHistoryWrapper) {
      this.transactionHistoryWrapper.populateDataList(this.mapExtraFields(this.transactionHistoryData));
    } else {
      this.logger.info('no populateDataWrapper');
    }
  }

  private mapExtraFields(businessEvent: BusinessEventHistory[]): BusinessEventHistory[] {
    return businessEvent.map(businessEvent => {
      return {
        ...businessEvent,
        itemEnterpriseProductIdentifier: businessEvent?.itemRef?.enterpriseProductIdentifier || '',
        managedBy: businessEvent?.managedByNodeRef?.name || '',
        isReversal: this.transactionHistorySelectorService.getReversalDisplayData(businessEvent?.reversalOfBusinessEventId) || ''
      };
    });
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public onRefreshButtonClicked() {
    this.refreshEmitter.emit();
  }

  private onDetailClick(data: BusinessEventHistory) {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.TRANSACTION_HISTORY_DETAILS, {
      'id': data.id,
      'area': this.area
    });
  }
}
