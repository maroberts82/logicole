import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlssHost} from './models/dmlss-host.model';
import {LoggerService} from '@lc-logger-service';
import {DmlssHostApiService} from './services/dmlss-host-api.service';
import {DmlssHostManagementService} from './services/dmlss-host-management.service';
import {NotificationService} from '@lc-services/*';
import {CommunicationsDmlssApiService} from './services/communications-dmlss-api.service';
import {CommunicationsDmlssHost} from './models/communications-dmlss-host.model';
import {UtilService} from '../../../services/util.service';
import {CommunicationsTransmitApiService} from '../../communications/services/communications-transmit-api.service';

@Component({
  selector: 'dmlss-host',
  templateUrl: './dmlss-host.component.html',
  styles: []
})
export class DmlssHostComponent implements OnInit, AfterContentChecked {

  public readonly CONNECTION_PASS_STRING: string = 'Good';
  public readonly CONNECTION_FAILED_STRING: string = 'Failed (Select row for more details)';

  @ViewChild('dmlssHostWrapper', { static: true })
  private dmlssHostWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'dmlssHostWrapper',
    title: 'DMLSS Hosts',
    titleIcon: 'fas fa-network-wired',
    filterSettings: {
      fields: [
        'dodaac',
        'hostname',
        'ip',
        'sqlConnectionStatus',
        'sqlLastConnectionAttempt',
        'httpConnectionStatus',
        'httpLastConnectionAttempt'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dodaac', label: 'DODAAC'},
        {name: 'hostname', label: 'Hostname'},
        {name: 'ip', label: 'IP'},
        {name: 'sqlConnectionStatus', label: 'MyBatis Connection Status'},
        {name: 'sqlLastConnectionAttempt', label: 'Last MyBatis Connection Attempt'},
        {name: 'httpConnectionStatus', label: 'Http Connection Status'},
        {name: 'httpLastConnectionAttempt', label: 'Last Http Connection Attempt'}
      ],
      sortDirection: '',
      defaultSortField: 'dodaac'
    },
    paginationSettings: {
      itemsPerPage: 100
    },
    showRefresh: true
  };

  public rowData: DmlssHost[] = [];
  public communicationsDmlssHosts: CommunicationsDmlssHost[] = [];
  public newDodaacList: String[] = [];
  public selectedId: string = '';
  public selectedHostname: string = '';
  public selectedIp: string = '';
  public selectedDodaac: string = '';
  public cancelSelected: boolean = false;
  public newSelected: boolean = false;
  public selectedIsFacilitySyncEnabled: boolean = false;
  public selectedIsRPFuncEnabled: boolean = true;

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private dmlssHostApiService: DmlssHostApiService,
              private communicationsDmlssApiService: CommunicationsDmlssApiService,
              private communicationsTransmitApiService: CommunicationsTransmitApiService,
              public dmlssHostManagementService: DmlssHostManagementService) {
  }

  public ngOnInit() {
    this.loadDmlssHosts();
  }

  public ngAfterContentChecked(): void {
    if (this.dmlssHostApiService.refreshDmlssHostsRequired) {
      this.loadDmlssHosts();
      this.dmlssHostApiService.refreshDmlssHostsRequired = false;
    }
  }

  public cancelEdit() {
    this.cancelSelected = true;
    if (this.dmlssHostManagementService.selectedDmlssHost) {
      this.revertEdit();
    }
    this.selectedId = '';
    this.selectedHostname = '';
    this.selectedIp = '';
    this.selectedDodaac = '';
    this.dmlssHostManagementService.selectedDmlssHost = null;
  }

  public cancelNew() {
    this.newSelected = false;
    this.dmlssHostManagementService.selectedDmlssHost = null;
  }

  public deleteDmlssHost(dmlssHost) {
    this.dmlssHostApiService.deleteDmlssHost(dmlssHost.id).subscribe(value => {
        this.notificationService.successMsg('DMLSS Host deleted successfully.');
        this.dmlssHostApiService.refreshDmlssHostsRequired = true;
        this.cancelEdit();
      },
      error => {
        this.logger.error(`Error deleting DMLSS Host:${JSON.stringify(error)}`);
        this.notificationService.errorMsg('Error updating DMLSS Host.');
      });
  }

  public dmlssHostsDataDisplayUpdated(data: any): void {
    this.rowData = data.length ? data : [];
  }

  public goToRowDetails(dmlssHost): void {
    if (this.cancelSelected) {
      this.cancelSelected = false;
    } else if (!this.dmlssHostManagementService.selectedDmlssHost || this.newSelected ||
      this.dmlssHostManagementService.selectedDmlssHost.id !== dmlssHost.id) {
      this.newSelected = false;
      if (this.dmlssHostManagementService.selectedDmlssHost) {
        this.revertEdit();
      }
      this.dmlssHostManagementService.selectedDmlssHost = dmlssHost;
      this.selectedId = dmlssHost.id;
      this.selectedHostname = dmlssHost.hostname;
      this.selectedIp = dmlssHost.ip;
      this.selectedIsFacilitySyncEnabled = dmlssHost.isFacilitySyncEnabled;
      this.selectedIsRPFuncEnabled = dmlssHost.isRPFuncEnabled;
      this.selectedDodaac = dmlssHost.dodaac;
    }
  }

  public loadDmlssHosts(): void {
    this.communicationsDmlssApiService.getCommunicationsDmlssHostList().subscribe(communicationsDmlssHosts => {
      this.communicationsDmlssHosts = communicationsDmlssHosts;
      this.dmlssHostApiService.getAllDmlssHosts().subscribe(dmlssHosts => {
        this.rowData = [];
        for (const dmlssHost of dmlssHosts) {
          const commDmlssHost: CommunicationsDmlssHost = this.communicationsDmlssHosts.find(host => host.dmlssHostRef.dodaac === dmlssHost.dodaac);
          this.getSqlConnectionStatus(dmlssHost, commDmlssHost);
          this.getHttpConnectionStatus(dmlssHost, commDmlssHost);
          this.rowData.push(dmlssHost);
        }
        this.dmlssHostWrapperComponent.populateDataList(this.rowData);
        this.cancelEdit();
      });
    });
    this.dmlssHostApiService.getOrgLabelsNotInDmlssHost().subscribe(dodaacList => {
      this.newDodaacList = dodaacList;
    });
  }

  private getSqlConnectionStatus(dmlssHost: DmlssHost, commDmlssHost: CommunicationsDmlssHost) {
    if (!this.utilService.isNullOrEmpty(commDmlssHost)) {
      if (!this.utilService.isNullOrUndefined(commDmlssHost.lastSqlConnectionAttempt)) {
        dmlssHost.sqlLastConnectionAttempt = commDmlssHost.lastSqlConnectionAttempt;

        if (this.utilService.isNullOrEmpty(commDmlssHost.lastSuccessfulSqlConnection) && this.utilService.isNullOrEmpty(commDmlssHost.lastSqlConnectionFailure)) {
          dmlssHost.sqlConnectionStatus = '';
          dmlssHost.sqlErrorMessage = '';
        } else if (this.utilService.isNullOrEmpty(commDmlssHost.lastSuccessfulSqlConnection)) {
          dmlssHost.sqlConnectionStatus = this.CONNECTION_FAILED_STRING;
          dmlssHost.sqlErrorMessage = commDmlssHost.lastSqlFailureErrorMessage;
        } else if (this.utilService.isNullOrEmpty(commDmlssHost.lastSqlConnectionFailure)) {
          dmlssHost.sqlConnectionStatus = this.CONNECTION_PASS_STRING;
          dmlssHost.sqlErrorMessage = this.CONNECTION_PASS_STRING;
        } else {
          const lastSuccessfulConnection = new Date(commDmlssHost.lastSuccessfulSqlConnection.toString());
          const lastConnectionFailure = new Date(commDmlssHost.lastSqlConnectionFailure.toString());
          if (lastConnectionFailure.getTime() > lastSuccessfulConnection.getTime()) {
            dmlssHost.sqlConnectionStatus = this.CONNECTION_FAILED_STRING;
            dmlssHost.sqlErrorMessage = commDmlssHost.lastSqlFailureErrorMessage;
          } else {
            dmlssHost.sqlConnectionStatus = this.CONNECTION_PASS_STRING;
            dmlssHost.sqlErrorMessage = this.CONNECTION_PASS_STRING;
          }
        }
      }
    }
  }

  private getHttpConnectionStatus(dmlssHost: DmlssHost, commDmlssHost: CommunicationsDmlssHost) {
    if (!this.utilService.isNullOrEmpty(commDmlssHost)) {
      if (!this.utilService.isNullOrUndefined(commDmlssHost.lastHttpConnectionAttempt)) {
        dmlssHost.httpLastConnectionAttempt = commDmlssHost.lastHttpConnectionAttempt;

        if (this.utilService.isNullOrEmpty(commDmlssHost.lastSuccessfulHttpConnection) && this.utilService.isNullOrEmpty(commDmlssHost.lastHttpConnectionFailure)) {
          dmlssHost.httpConnectionStatus = '';
          dmlssHost.httpErrorMessage = '';
        } else if (this.utilService.isNullOrEmpty(commDmlssHost.lastSuccessfulHttpConnection)) {
          dmlssHost.httpConnectionStatus = this.CONNECTION_FAILED_STRING;
          dmlssHost.httpErrorMessage = commDmlssHost.lastHttpFailureErrorMessage;
        } else if (this.utilService.isNullOrEmpty(commDmlssHost.lastHttpConnectionFailure)) {
          dmlssHost.httpConnectionStatus = this.CONNECTION_PASS_STRING;
          dmlssHost.httpErrorMessage = this.CONNECTION_PASS_STRING;
        } else {
          const lastSuccessfulConnection = new Date(commDmlssHost.lastSuccessfulHttpConnection.toString());
          const lastConnectionFailure = new Date(commDmlssHost.lastHttpConnectionFailure.toString());
          if (lastConnectionFailure.getTime() > lastSuccessfulConnection.getTime()) {
            dmlssHost.httpConnectionStatus = this.CONNECTION_FAILED_STRING;
            dmlssHost.httpErrorMessage = commDmlssHost.lastHttpFailureErrorMessage;
          } else {
            dmlssHost.httpConnectionStatus = this.CONNECTION_PASS_STRING;
            dmlssHost.httpErrorMessage = this.CONNECTION_PASS_STRING;
          }
        }
      }
    }
  }

  public newDmlssHost() {
    if (this.dmlssHostManagementService.selectedDmlssHost) {
      this.revertEdit();
    }
    this.dmlssHostManagementService.selectedDmlssHost = new DmlssHost();
    this.selectedId = '';
    this.selectedHostname = '';
    this.selectedIp = '';
    this.selectedDodaac = '';
    this.newSelected = true;
  }

  private revertEdit() {
    this.dmlssHostManagementService.selectedDmlssHost.dodaac = this.selectedDodaac;
    this.dmlssHostManagementService.selectedDmlssHost.hostname = this.selectedHostname;
    this.dmlssHostManagementService.selectedDmlssHost.ip = this.selectedIp;
    this.dmlssHostManagementService.selectedDmlssHost.isFacilitySyncEnabled = this.selectedIsFacilitySyncEnabled;
    this.dmlssHostManagementService.selectedDmlssHost.isRPFuncEnabled = this.selectedIsRPFuncEnabled;
  }

  public saveDmlssHost(dmlssHost) {
    this.dmlssHostApiService.saveDmlssHost(dmlssHost).subscribe(value => {
        this.notificationService.successMsg('DMLSS Host updated successfully.');
        this.dmlssHostApiService.refreshDmlssHostsRequired = true;
        this.dmlssHostManagementService.selectedDmlssHost = null;
        this.selectedId = '';
        this.selectedHostname = '';
        this.selectedIp = '';
        this.newSelected = false;
      },
      error => {
        this.logger.error(`Error updating DMLSS Host:${JSON.stringify(error)}`);
      });
  }

  public trackDmlssHosts(index: number, dmlssHost: DmlssHost) {
    return dmlssHost.id;
  }

  public checkAllMyBatisDmlssConnectivity(): void {
    this.communicationsDmlssApiService.checkAllDmlssConnectivity().subscribe(response => {
      this.notificationService.successMsg(response.notes + '. Request Id: ' + response.stagingRequestId);
    });
  }

  public disableTestButton(dmlssHost: DmlssHost): boolean {
    let disable: boolean = false;

    if (this.utilService.isNullOrEmpty(dmlssHost.ip)
      || this.utilService.isNullOrEmpty(dmlssHost.hostname)
      || this.utilService.isNullOrEmpty(dmlssHost.dodaac)) {
      disable = true;
    }

    return disable;
  }

  public checkMyBatisConnectivity(dmlssHost: DmlssHost) {
    this.communicationsDmlssApiService.checkDmlssConnectivity([dmlssHost.dodaac]).subscribe(response => {
      this.notificationService.successMsg(response.notes + '. Request Id: ' + response.stagingRequestId);
    });
  }

  public checkHttpConnectivity(dmlssHost: DmlssHost) {
    this.communicationsTransmitApiService.getDmlssAuthTokenIgnoreCache(dmlssHost.dodaac).subscribe(authToken => {
      if (authToken) {
        this.notificationService.successMsg('Http test for ' + dmlssHost.dodaac + ' was successful');
        this.loadDmlssHosts();
      }
    }, () => {
      this.loadDmlssHosts();
    });
  }

  public isSuccess(status: string): string {
    if (this.utilService.isNullOrEmpty(status)) {
      return '';
    } else if (status === 'Good') {
      return 'fa-check text-success';
    } else {
      return 'fa-times text-danger';
    }
  }
}
