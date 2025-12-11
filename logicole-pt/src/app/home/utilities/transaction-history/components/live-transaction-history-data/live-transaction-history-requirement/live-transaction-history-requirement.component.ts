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

type RequirementBusinessEventHistory = BusinessEventHistory & {
  facility: string;
};

@Component({
  selector: 'lc-live-transaction-history-requirement',
  templateUrl: './live-transaction-history-requirement.component.html'
})
export class LiveTransactionHistoryRequirementComponent implements OnInit, OnChanges, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public transactionHistoryData: BusinessEventHistory[] = [];

  @Output()
  public refreshEmitter = new EventEmitter();

  @ViewChild('transactionHistoryWrapper', {static: false})
  public transactionHistoryWrapper: LcDataWrapperComponent;

  public displayData: RequirementBusinessEventHistory[];
  public requirementTransactionHistoryData: RequirementBusinessEventHistory[];
  public isLoading: boolean;

  public transactionHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'requirementTransactionHistoryWrapper',
    title: 'Requirement Transaction History',
    showRefresh: true,
    showExport: true,
    exportSettings: {
      fileName: 'requirementTransactionHistory'
    },
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'rpRequirementBusinessEvent.requirementRef.requirementNumber', label: 'Document Number', sortable: true, filterable: true, exportable: true},
      {name: 'eventDate', label: 'Date', sortable: true, filterable: true, exportable: true},
      {name: 'businessEventType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.requirementRef.title', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'facility', label: 'Facility Number & Name', sortable: false, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.name', label: 'Project Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.description', label: 'Project Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.name', label: 'Expense Center Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.description', label: 'Expense Center Description', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.commodityCodeRef.code', label: 'Commodity Class Code', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.realPropertyProjectFund.funding.commodityCodeRef.name', label: 'Commodity Class Name', sortable: true, filterable: true, exportable: true},
      {name: 'rpRequirementBusinessEvent.transactionalAmount', label: 'Amount', sortable: true, filterable: false, exportable: true}
    ]
  };

  constructor(private utilService: UtilService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.hasOwnProperty('transactionHistoryData')) {

      this.requirementTransactionHistoryData = this.transactionHistoryData.map(transaction => ({
        ...transaction,
        facility: this.getFacilityString(transaction.rpRequirementBusinessEvent?.rqFacilityRef)

      }))


      if (!this.utilService.isNullOrEmpty(this.transactionHistoryWrapper)) {
        this.transactionHistoryWrapper.populateDataList(this.requirementTransactionHistoryData);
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

  public onDetailClick(data: RequirementBusinessEventHistory): boolean {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.TRANSACTION_HISTORY_DETAILS, {
      'id': data.id,
      'area': AreaConstants.REAL_PROPERTY_REQUIREMENT
    });
    return false;
  }
}

