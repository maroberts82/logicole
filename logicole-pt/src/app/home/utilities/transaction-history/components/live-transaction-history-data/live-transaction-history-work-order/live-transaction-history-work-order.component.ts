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
import {DataField, LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../../services/util.service';
import {RouteUtilitiesConstants} from '../../../../constants/route-utilities.constants.ts';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {AreaConstants} from '../../../models/area-constants';
import {FacilityRef} from '../../../../../real-property/models/facility-ref.model';

type WorkOrderBusinessEventHistory = BusinessEventHistory & {
  facility: string;
};

@Component({
  selector: 'lc-live-transaction-history-work-order',
  templateUrl: './live-transaction-history-work-order.component.html'
})

export class LiveTransactionHistoryWorkOrderComponent  implements OnInit, OnChanges, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public baseDataFields: DataField[] = [];

  @Input()
  public transactionHistoryData: BusinessEventHistory[] = [];

  @Output()
  public refreshEmitter = new EventEmitter();

  @ViewChild('transactionHistoryWrapper', {static: false})
  public transactionHistoryWrapper: LcDataWrapperComponent;

  public displayData: WorkOrderBusinessEventHistory[];
  public workOrderTransactionHistoryData: WorkOrderBusinessEventHistory[];
  public isLoading: boolean;

  public transactionHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrderTransactionHistoryWrapper',
    title: 'Work Order Transaction History',
    showRefresh: true,
    showExport: true,
    exportSettings: {
      fileName: 'workOrderTransactionHistory'
    },
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'workOrderBusinessEvent.workOrderRef.workOrderNumber', label: 'Document Number', sortable: true, filterable: true, exportable: true},
      {name: 'eventDate', label: 'Date', sortable: true, filterable: true, exportable: true},
      {name: 'businessEventType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.woSubject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'facility', label: 'Facility Number & Name', sortable: false, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.projectFundingNodeRef.name', label: 'Project Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.projectFundingNodeRef.description', label: 'Project Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.expenseFundingNodeRef.name', label: 'Expense Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.expenseFundingNodeRef.description', label: 'Expense Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.commodityCodeRef.code', label: 'Commodity Class Code', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.realPropertyProjectFund.commodityCodeRef.name', label: 'Commodity Class Name', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderBusinessEvent.transactionalAmount', label: 'Amount', sortable: true, filterable: false, exportable: true}
    ]
  };

  constructor(private utilService: UtilService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.hasOwnProperty('transactionHistoryData')) {

      this.workOrderTransactionHistoryData = this.transactionHistoryData.map(transaction => ({
        ...transaction,
        facility: this.getFacilityString(transaction.workOrderBusinessEvent?.woFacilityRef)
      }))


      if (!this.utilService.isNullOrEmpty(this.transactionHistoryWrapper)) {
        this.transactionHistoryWrapper.populateDataList(this.workOrderTransactionHistoryData);
      }
    }
  }

  private getFacilityString(facilityRef: FacilityRef): string {
    let facilityString: string = '';
    if (facilityRef) {
      facilityString = facilityRef.facilityNumber + ' - ' + facilityRef.name;
    }

    return facilityString;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshButtonClicked() {
    this.refreshEmitter.emit();
  }

  public onDetailClick(data: WorkOrderBusinessEventHistory): boolean {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.TRANSACTION_HISTORY_DETAILS, {
      'id': data.id,
      'area': AreaConstants.WORKORDER
    });
    return false;
  }
}
