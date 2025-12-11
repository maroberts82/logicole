import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {BusinessEventHistory} from '../../../models/business-event-history.model';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../../services/util.service';
import {RouteUtilitiesConstants} from '../../../../constants/route-utilities.constants.ts';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {AreaConstants} from '../../../models/area-constants';
import {FacilityRef} from '../../../../../real-property/models/facility-ref.model';

type ProjectBusinessEventHistory = BusinessEventHistory & {
  facilities: string;
};

@Component({
  selector: 'lc-live-transaction-history-project',
  templateUrl: './live-transaction-history-project.component.html'
})
export class LiveTransactionHistoryProjectComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public transactionHistoryData: BusinessEventHistory[] = [];

  @Output()
  public refreshEmitter = new EventEmitter();

  @ViewChild('transactionHistoryWrapper', {static: false})
  public transactionHistoryWrapper: LcDataWrapperComponent;

  public displayData: ProjectBusinessEventHistory[];
  public projectTransactionHistoryData: ProjectBusinessEventHistory[];
  public isLoading: boolean;

  public transactionHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'projectTransactionHistoryWrapper',
    title: 'Project Transaction History',
    showRefresh: true,
    showExport: true,
    exportSettings: {
      fileName: 'projectTransactionHistory'
    },
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'rpProjectBusinessEvent.realPropertyProjectRef.projectNumber', label: 'Document Number', sortable: true, filterable: true, exportable: true},
      {name: 'eventDate', label: 'Date', sortable: true, filterable: true, exportable: true},
      {name: 'businessEventType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectRef.title', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'facilities', label: 'Facility Number & Name', sortable: false, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.name', label: 'Project Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.description', label: 'Project Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.name', label: 'Expense Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.description', label: 'Expense Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.commodityCodeRef.code', label: 'Commodity Class Code', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.realPropertyProjectFund.funding.commodityCodeRef.name', label: 'Commodity Class Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpProjectBusinessEvent.transactionalAmount', label: 'Amount', sortable: true, filterable: false, exportable: true}
    ]
  };

  constructor(private utilService: UtilService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.hasOwnProperty('transactionHistoryData')) {

      this.projectTransactionHistoryData = this.transactionHistoryData.map(transaction => ({
        ...transaction,
        facilities: this.getFacilityString(transaction.rpProjectBusinessEvent?.projectFacilityRefList)
      }))

      if (!this.utilService.isNullOrEmpty(this.transactionHistoryWrapper)) {
        this.transactionHistoryWrapper.populateDataList(this.projectTransactionHistoryData);
      }
    }
  }

  private getFacilityString(facilityRefs: FacilityRef[]): string {
    let facilityString: string = '';
    (facilityRefs || []).forEach(ref => {
      facilityString += (facilityString !== '' ? '; ' : '') + ref.facilityNumber + ' - ' + ref.name;
    })
    return facilityString;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshButtonClicked() {
    this.refreshEmitter.emit();
  }

  public onDetailClick(data: ProjectBusinessEventHistory): boolean {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.TRANSACTION_HISTORY_DETAILS, {
      'id': data.id,
      'area': AreaConstants.REAL_PROPERTY_PROJECT
    });
    return false;
  }
}
