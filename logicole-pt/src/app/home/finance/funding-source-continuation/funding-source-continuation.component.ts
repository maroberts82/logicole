import {Component, OnInit, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {Observable} from 'rxjs';
import {concatMap, finalize, take, takeUntil, tap} from 'rxjs/operators';
import {FinanceBase} from '../common/finance.base';

@Component({
  selector: 'lc-funding-source-continuation',
  templateUrl: './funding-source-continuation.component.html'
})
export class FundingSourceContinuationComponent extends FinanceBase implements OnInit {
  public fundingSourceContinuationChanged: boolean = false;
  public isDataComplete: boolean = false;
  public isEndDateSelected: boolean = false;
  public todayDate: Date = new Date();
  public minDate: Date = new Date();
  public PAGE_SIZE: number = 20;
  public fundingSourceContPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public loadingFundingSourceContinuation: Boolean = false;
  public loadingFundingSourceContinuationList: Boolean = false;
  public priorFundingSourceContinuation: FundingSourceContinuation;
  public fundingSourceContinuationType: string = 'CONTINUING_RESOLUTION';
  public fundingSourceContinuations: FundingSourceContinuation[] = [];

  @ViewChild('fundingSourceContWrapper')
  public fundingSourceContWrapperComponent: LcDataWrapperComponent;
  public fundingSourceContWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingSourceContWrapper',
    title: 'Continuing Resolution History',
    dataFields: [
      {name: 'authorizationId', label: 'Authorization Id', sortable: false, filterable: false, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'endDate', label: 'End Date', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Created Date', sortable: true, filterable: true, exportable: true},
      {name: 'createdBy', label: 'Created By', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      fields: ['authorizationId', 'status', 'endDate', 'createdDate', 'createdBy']
    },
    sortSettings: {
      sortFields: [
        {name: 'authorizationId', label: 'Authorization Id'},
        {name: 'status', label: 'Status'},
        {name: 'endDate', label: 'End Date'},
        {name: 'createdDate', label: 'Created Date'},
        {name: 'createdBy', label: 'Created By'}
      ],
      sortDirection: '-',
      defaultSortField: 'endDate'
    },
    exportSettings: {
      columns: [
        {fieldName: 'authorizationId', header: 'Authorization Id'},
        {fieldName: 'status', header: 'Status'},
        {fieldName: 'endDate', header: 'End Date'},
        {fieldName: 'createdDate', header: 'Created Date'},
        {fieldName: 'createdBy', header: 'Created By'}
      ],
      generateHeaders: true,
      fileName: 'FundingSourceContinuationHistory',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: this.PAGE_SIZE
    },
    showRefresh: true,
    showExport: true,
    showButtonGroup: false,
    showSelectInput: false,
    isInnerObject: false
  };

  constructor(public logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public ngOnInit() {
    this.checkForFundingSourceContinuation()
      .subscribe(_ => {
        if (this.isFundingSourceContinuation) {
          this.isEndDateSelected = true;
          this.minDate = this.fundingSourceContinuation.endDate;
        } else {
          if (this.fundingSourceContinuation) {
            this.fundingSourceContinuationChanged = true;
          }
        }
      });

    this.refreshFundingSourceContinuationData().subscribe();
  }

  public refreshFundingSourceContinuationData(): Observable<FundingSourceContinuation[]> {
    return this.getFundingSourceContinuations()
      .pipe(
        tap(fundingSourceContinuations => {
          if (this.fundingSourceContWrapperComponent) {
            this.populateDataList(fundingSourceContinuations);
          }
        }),
        take(1)
      );
  }

  private populateDataList(fundingSourceContinuations: FundingSourceContinuation[]) {
    this.fundingSourceContinuations = fundingSourceContinuations;
    this.fundingSourceContWrapperComponent.populateDataList(fundingSourceContinuations);
  }

  public onRefreshFundingSourceContinuationData() {
    this.refreshFundingSourceContinuationData().subscribe();
  }

  public onAddFundingSourceContinuation() {
    this.addFundingSourceContinuation();
  }

  public addFundingSourceContinuation(): void {
    this.logger.debug(`addFundingSourceContinuation`);
    if (!this.isFundingSourceContinuation) {
      this.fundingSourceContinuation = new FundingSourceContinuation({endDate: new Date()} as FundingSourceContinuation);
      this.financeAdminService.setFundingSourceContinuation(this.fundingSourceContinuation);
    }
  }

  public onExtendFundingSourceContinuation() {
    this.refreshFundingSourceContinuationData()
      .subscribe(_ => {
        this.isDataComplete = false;
        this.fundingSourceContinuationChanged = true;
        this.isEndDateSelected = false;
        this.priorFundingSourceContinuation = this.fundingSourceContinuation;
        this.fundingSourceContinuation = null;
        this.isFundingSourceContinuation = false;
        this.financeAdminService.setFundingSourceContinuation(null);
        this.financeAdminService.setIsFundingSourceContinuation(false);
      })
  }

  public onEndDateChange(value: Date): void {
    if (value) {
      if (this.fundingSourceContinuation.endDate) {
        if (value > this.fundingSourceContinuation.endDate) {
          this.fundingSourceContinuation.endDate = value;
          this.isEndDateSelected = true;
          this.dataChanged();
        }
      } else {
        this.isEndDateSelected = true;
        this.dataChanged();
      }
    }
  }

  public dataChanged() {
    if (this.fundingSourceContinuation.authorizationId && this.isEndDateSelected) {
      this.isDataComplete = true;
    } else {
      this.isDataComplete = false;
    }
    this.fundingSourceContinuationChanged = true;
  }

  public onFundingSourceContDataDisplayUpdated(data: any): void {
    this.fundingSourceContinuations = data.length ? data : [];
  }

  public onSaveFundingSourceContinuation() {
    this.saveFundingSourceContinuation()
      .subscribe(fundingSourceContinuations => {
        this.populateDataList(fundingSourceContinuations);
        this.fundingSourceContinuationChanged = false;
        this.notificationService.successMsg('Continuing Resolution Saved');
      });
  }

  public saveFundingSourceContinuation(): Observable<FundingSourceContinuation[]> {
    this.logger.debug(`saveFundingSourceContinuation`);
    let fundingSourceContinuationCRUD$: Observable<FundingSourceContinuation> = null;

    if (this.fundingSourceContinuation.id !== null) {
      fundingSourceContinuationCRUD$ = this.financeAdminApiService.updateFundingSourceContinuation(this.fundingSourceContinuation);
    } else {
      if (this.priorFundingSourceContinuation) {
        fundingSourceContinuationCRUD$ = this.financeAdminApiService.extendFundingSourceContinuation(this.fundingSourceContinuationType,
          this.priorFundingSourceContinuation.id, this.fundingSourceContinuation)
          .pipe(
            tap(_ => this.priorFundingSourceContinuation = null)
          )
      } else {
        fundingSourceContinuationCRUD$ = this.financeAdminApiService.createFundingSourceContinuation(this.fundingSourceContinuationType,
          this.fundingSourceContinuation)
      }
    }

    return fundingSourceContinuationCRUD$
      .pipe(
        tap(fundingSourceContinuation => {
          this.fundingSourceContinuation = new FundingSourceContinuation(fundingSourceContinuation);
          if (this.fundingSourceContinuation.endDate) {
            this.fundingSourceContinuation.endDate.setHours(23, 59, 59, 999);
            this.minDate = this.fundingSourceContinuation.endDate;
          }
          this.financeAdminService.setFundingSourceContinuation(this.fundingSourceContinuation);
          this.financeAdminService.setIsFundingSourceContinuation(true);
        }),
        concatMap(fundingSourceContinuation => this.getFundingSourceContinuations()),
        take(1)
      )
  }

  public getFundingSourceContinuations(): Observable<FundingSourceContinuation[]> {
    this.loadingFundingSourceContinuationList = true;
    return this.financeAdminApiService.getFundingSourceContinuations()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingFundingSourceContinuationList = false)
      );
  }

  public onClearFundingSourceContinuation() {
    this.financeAdminApiService.clearFundingSourceContinuation(this.fundingSourceContinuation)
      .pipe(
        concatMap(_ => this.refreshFundingSourceContinuationData()),
        take(1)
      )
      .subscribe(fundingSourceContinuations => {
        this.isDataComplete = false;
        this.fundingSourceContinuationChanged = false;
        this.isEndDateSelected = false;
        this.fundingSourceContinuation = null;
        this.isFundingSourceContinuation = false;
        this.financeAdminService.setFundingSourceContinuation(null);
        this.financeAdminService.setIsFundingSourceContinuation(false);
        this.notificationService.successMsg('Continuing Resolution set as Inactive');
      })
  }

  public goBack(): void {
    this.navigationService.back();
  }
}
