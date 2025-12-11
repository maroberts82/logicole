import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {DmlssApiService} from '../../abi-search/services/dmlss-api.service';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {DmlssFunction} from './models/dmlss-function.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemApiService} from '../../../services/system-api.service';
import {SystemRecurringFunctionApiService} from '../../../services/system-recurring-function-api.service';
import {RecurringFunction} from './models/recurring-function.model';
import {RecurringFunctionConfiguration} from './models/recurring-function-configuration.model';

@Component({
  selector: 'lc-dmlss-live-data-management',
  templateUrl: './dmlss-live-data-management.component.html',
  styles: [
    `
          .ldmWrapper {
              display: grid;
              grid-template-columns: 2fr 2fr 2fr 1fr;
              padding-left: 20px;
              padding-right: 20px;
              gap: 10px;

          }

          .ldmStatusColumn{
              display: grid;
              grid-template-columns: repeat(2, 1fr);
              background-color: ivory;
              padding: 10px;
          }

          .ldmConfigurationColumn{
              display: grid;
              grid-template-columns: repeat(3, 1fr);
              background-color: ivory;
              padding: 10px;
          }

          .ldmActionColumn {
              display: grid;
              grid-template-columns: 1fr;
              justify-items: center;
              background-color: ivory;
              padding: 10px;
          }

          .ldmConfigIsEnabled{
              grid-column-start: 1;
              grid-column-end: 4;
          }
          
          .ldmInput{
              grid-column-start: 1;
              grid-column-end: 4;
              display: grid;
              grid-template-columns: repeat(2, 1fr);
          }
          
          .ldmInputLabel{
              grid-column-start: 1;
              grid-column-end: 2;
          }

          .ldmInputEntry{
              grid-column-start: 2;
              grid-column-end: 3;
          }
      
      .ldmInputEntry input{
          width: 75px;
      }

    `
  ]
})
export class DmlssLiveDataManagementComponent implements OnInit, OnDestroy {
  @ViewChild('dmlssFunctionWrapper', {static: true})

  private dmlssFunctionWrapperComponent: LcDataWrapperComponent;
  public recurringFunctions: Array<RecurringFunction> = [];

  public loadingRecurringFunctions: boolean = false;

  public hasRecurringFunctionEditPermission: boolean = false;

  public dmlssFunctionWrapperSettings: LcDataWrapperSettings = {
    id: 'dmlssFunctionWrapper',
    title: 'Recurring Functions',
    titleIcon: 'fas fa-network-wired',
    filterSettings: {
      fields: [
        'name',
        'configuration.recurrenceStatus'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'configuration.isEnabled', label: 'Is Enabled'},
        {name: 'status.state', label: 'State'},
        {name: 'status.lastStartTime', label: 'Last Run'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private dmlssApiService: DmlssApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private systemRecurringFunctionApiService: SystemRecurringFunctionApiService) {
  }

  public ngOnInit() {
    this.getAllRecurringFunctions();
    this.hasRecurringFunctionEditPermission = this.permissionService.checkElements(ElementConstants.DMLSS_LIVE_DATA_MANAGEMENT_EDIT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllRecurringFunctions(): void {
    this.loadingRecurringFunctions = true;
    this.systemRecurringFunctionApiService.getAllRecurringFunctions()
      .pipe(takeUntil(this.destroy$))
      .subscribe(functions => {
        this.recurringFunctions = functions;
        this.dmlssFunctionWrapperComponent.populateDataList(this.recurringFunctions);
        this.loadingRecurringFunctions = false;
      });
  }

  public trackRecurringFunction(index: number, recurringFunction: RecurringFunction) {
    return recurringFunction.id;
  }

  public recurringFunctionDataDisplayUpdated(data: Array<RecurringFunction>): void {
    this.recurringFunctions = data.length ? data : [];
  }

  public initiateRecurringFunction(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.executeRecurringFunction(recurringFunction.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(status => {
        this.notificationService.successMsg(recurringFunction.name + ' Initiated');
      });
  }

  // ****************************************************** //
  // Configuration Settings
  // ****************************************************** //

  public setIsEnabled(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.setIsEnabled(recurringFunction.id, recurringFunction.configuration.isEnabled)
      .pipe(takeUntil(this.destroy$))
      .subscribe(configuration => {
        recurringFunction.configuration = configuration;
        this.notificationService.successMsg(recurringFunction.name + ' configuration updated');
      });
  }

  public setUseMock(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.setUseMock(recurringFunction.id, recurringFunction.configuration.useMock)
      .pipe(takeUntil(this.destroy$))
      .subscribe(configuration => {
        recurringFunction.configuration = configuration;
        this.notificationService.successMsg(recurringFunction.name + ' configuration updated');
      });
  }

  public setFrequency(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.setFrequency(recurringFunction.id, recurringFunction.configuration.frequency)
      .pipe(takeUntil(this.destroy$))
      .subscribe(configuration => {
        this.notificationService.successMsg('Recurring Frequency Set for ' + recurringFunction.name);
        recurringFunction.configuration = configuration;
      });
  }

  public setTimeout(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.setTimeout(recurringFunction.id, recurringFunction.configuration.timeout)
      .pipe(takeUntil(this.destroy$))
      .subscribe(configuration => {
        this.notificationService.successMsg('Timeout Set for ' + recurringFunction.name);
        recurringFunction.configuration = configuration;
      });
  }

  public setMockDuration(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.setMockDuration(recurringFunction.id, recurringFunction.configuration.mockDuration)
      .pipe(takeUntil(this.destroy$))
      .subscribe(configuration => {
        this.notificationService.successMsg('Timeout Set for ' + recurringFunction.name);
        recurringFunction.configuration = configuration;
      });
  }




  public startRecurrence(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.startRecurrence(recurringFunction.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(status => {
        this.notificationService.successMsg(recurringFunction.name + ' recurrence started');
        recurringFunction.status = status;
      });
  }

  public stopRecurrence(recurringFunction: RecurringFunction): void {
    this.systemRecurringFunctionApiService.stopRecurrence(recurringFunction.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(status => {
        this.notificationService.successMsg(recurringFunction.name + ' recurrence stopped');
        recurringFunction.status = status;
      });
  }

  public ensureRecurrenceHealth(): void {
    this.systemRecurringFunctionApiService.ensureRecurrenceHealth()
      .pipe(takeUntil(this.destroy$))
      .subscribe(recurrenceStatus => {
        this.notificationService.successMsg('Checking health now...');
      });
  }

}
