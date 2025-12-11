import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {DmlssServer} from '../../models/dmlss-server.model';
import {DmlssApiService} from '../../../../abi-search/services/dmlss-api.service';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LoggerService, NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DmlssFunctionDefinition} from '../../models/dmlss-function-definition.model';
import {DmlssServerFunction} from '../../models/dmlss-server-function.model';
import {DmlssServerFunctionConfiguration} from '../../../../abi-search/models/dmlss-server-function-configuration.model';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-dmlss-server-management',
  templateUrl: './dmlss-server-management.component.html'
})
export class DmlssServerManagementComponent implements OnInit, OnDestroy {

  @ViewChild('dmlssServerWrapper', {static: true})

  private dmlssServerWrapperComponent: LcDataWrapperComponent;
  public dmlssServerWrapperSettings: LcDataWrapperSettings = {
    id: 'dmlssServerWrapper',
    title: 'DMLSS Servers',
    titleIcon: 'fas fa-network-wired',
    filterSettings: {
      fields: [
        'dodaac',
        'hostname',
        'ip',
        'criticalItemInventoryPullConfiguration.isAllowed',
        'lastConnectivityResult.connectivityDate',
        'lastConnectivityResult.status',
        'lastConnectivityResult.errorMessage'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dodaac', label: 'DODAAC'},
        {name: 'hostname', label: 'Hostname'},
        {name: 'ip', label: 'IP'},
        {name: 'lastConnectivityResult.connectivityDate', label: 'Last Connection Attempt'},
        {name: 'lastConnectivityResult.status', label: 'Last Connection Attempt Status'},
        {name: 'lastConnectivityResult.errorMessage', label: 'Error Message'}
      ],
      sortDirection: '',
      defaultSortField: 'dodaac'
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public dmlssServers: Array<DmlssServer> = [];
  private dmlssServerCopy: DmlssServer;

  public editableDmlssServerFunction: DmlssServerFunction;
  public editableDmlssServerFunctionCopy: DmlssServerFunction;
  public editableDmlssServerFunctionId: string = '';
  public editableDmlssServerFunctionDmlssServerId: string = '';

  public selectedDmlssServer: string = '';

  public newSelected: boolean = false;
  public newDmlssServer: DmlssServer;
  public loadingDmlssServer: boolean = false;

  public hasDmlssLiveDataEditPermission: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private dmlssApiService: DmlssApiService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              private dateTimePipe: DmlesDateTimePipe,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.getAllDmlssServers();
    this.hasDmlssLiveDataEditPermission = this.permissionService.checkElements(ElementConstants.DMLSS_LIVE_DATA_MANAGEMENT_EDIT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllDmlssServers(): void {
    this.loadingDmlssServer = true;
    this.dmlssApiService.getAllDmlssServers()
      .pipe(takeUntil(this.destroy$))
      .subscribe(servers => {
        this.dmlssServers = servers;
        this.dmlssServers.forEach(server => this.populateExtraFields(server));
        this.dmlssServerWrapperComponent.populateDataList(this.dmlssServers);
        this.loadingDmlssServer = false;
      });
  }

  private populateExtraFields(server: DmlssServer) {
    server.dmlssServerFunctions.forEach(serverFunction => {
      if (serverFunction.dmlssFunctionRef.name) {
        let fieldName = serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'LastPullDate';
        if (serverFunction.lastTransaction && !server[fieldName]) {
          server[fieldName] = this.dateTimePipe.transform(serverFunction.lastTransaction.requestDate);
        }

        fieldName = serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'LastPullStatus';
        if (serverFunction.lastTransaction && !server[fieldName]) {
          server[fieldName] = serverFunction.lastTransaction.status;
        }

        fieldName = serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'IsAllowed';
        if (serverFunction.serverConfiguration && !server[fieldName]) {
          server[fieldName] = serverFunction.serverConfiguration.isAllowed;
        }

        const sortField1 = {
          name: serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'LastPullDate',
          label: serverFunction.dmlssFunctionRef.name + ' Date'
        };

        if (this.dmlssServerWrapperSettings.filterSettings.fields.indexOf(sortField1.name) === -1) {
          this.dmlssServerWrapperSettings.sortSettings.sortFields.push(sortField1);
          this.dmlssServerWrapperSettings.filterSettings.fields.push(sortField1.name);
        }

        const sortField2 = {
          name: serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'LastPullStatus',
          label: serverFunction.dmlssFunctionRef.name + ' Status'
        };
        if (this.dmlssServerWrapperSettings.filterSettings.fields.indexOf(sortField2.name) === -1) {
          this.dmlssServerWrapperSettings.sortSettings.sortFields.push(sortField2);
          this.dmlssServerWrapperSettings.filterSettings.fields.push(sortField2.name);
        }

        const sortField3 = {
          name: serverFunction.dmlssFunctionRef.name.replace(/\s/g, '') + 'IsAllowed',
          label: serverFunction.dmlssFunctionRef.name + ' Is Allowed'
        };
        if (this.dmlssServerWrapperSettings.filterSettings.fields.indexOf(sortField3.name) === -1) {
          this.dmlssServerWrapperSettings.sortSettings.sortFields.push(sortField3);
          this.dmlssServerWrapperSettings.filterSettings.fields.push(sortField3.name);
        }

      }
    });
  }

  public createNewDmlssServer(): void {
    this.newDmlssServer = new DmlssServer();
    this.newSelected = true;
  }

  public cancelCreateNew(): void {
    this.newSelected = false;
  }

  public toggleRowEdit(dmlssServer: DmlssServer): void {
    this.dmlssServerCopy = this.utilService.deepCopy(dmlssServer);
    this.selectedDmlssServer = dmlssServer.id;
  }

  public cancelRowEdit(index: number): void {
    this.dmlssServers[index] = this.dmlssServerCopy;
    this.selectedDmlssServer = '';
  }

  public dmlssServerDataDisplayUpdated(data: Array<DmlssServer>): void {
    this.dmlssServers = data.length ? data : [];
  }

  public trackDmlssHosts(index: number, dmlssServer: DmlssServer) {
    return dmlssServer.id;
  }

  public trackDmlssFunction(index: number, dmlssFunction: any) {
    return dmlssFunction.dmlssFunctionRef.id;
  }

  public saveDmlssServer(dmlssServer: DmlssServer): void {
    this.dmlssApiService.saveDmlssServer(dmlssServer)
      .pipe(takeUntil(this.destroy$))
      .subscribe(server => {
        if (this.newSelected) {
          this.notificationService.successMsg('Dmlss Server created');
          this.getAllDmlssServers();
          this.newSelected = false;
        } else {
          this.notificationService.successMsg('Dmlss Server saved');
          dmlssServer = server;
          this.selectedDmlssServer = '';
        }
      });
  }

  public deleteDmlssServer(dmlssServer: DmlssServer): void {
    this.dmlssApiService.deleteDmlssServer(dmlssServer.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(status => {
        if (status) {
          this.notificationService.successMsg('Dmlss Server deleted');
          this.getAllDmlssServers();
          this.selectedDmlssServer = '';
        }
      });
  }

  public setAllowDmlssServerFunction(dmlssServer: DmlssServer, dmlssServerFunction: DmlssServerFunction) {
    this.dmlssApiService.setAllowDmlssServerFunction(dmlssServer.id, dmlssServerFunction.dmlssFunctionRef.id, dmlssServerFunction.serverConfiguration.isAllowed)
      .pipe(takeUntil(this.destroy$))
      .subscribe(dmlssServerConfiguration => {
        if (dmlssServerConfiguration) {
          dmlssServerFunction.serverConfiguration = dmlssServerConfiguration;
          this.notificationService.successMsg(dmlssServerFunction.dmlssFunctionRef.name + ' was ' + (dmlssServerFunction.serverConfiguration.isAllowed ? 'enabled' : 'disabled'));
        }
      });
  }

  private setAllowAllDmlssServerFunction(dmlssFunctionDefinition: DmlssFunctionDefinition, isAllowed: boolean): void {
    this.dmlssApiService.setAllowAllDmlssServerFunction(dmlssFunctionDefinition, isAllowed)
      .pipe(takeUntil(this.destroy$))
      .subscribe(servers => {
        if (servers) {
          this.dmlssServers = servers;
          this.dmlssServerWrapperComponent.populateDataList(this.dmlssServers);
          this.notificationService.successMsg('Enabled Critical Item Inventory for all servers');
        }
      });
  }


  public enableAllCriticalItem(): void {
    this.setAllowAllDmlssServerFunction(DmlssFunctionDefinition.CRITICAL_ITEM_INVENTORY_PULL, true);
  }

  public disableAllCriticalItem(): void {
    this.setAllowAllDmlssServerFunction(DmlssFunctionDefinition.CRITICAL_ITEM_INVENTORY_PULL, false);
  }

  public enableAllEquipmentRecordServerPulls(): void {
    this.setAllowAllDmlssServerFunction(DmlssFunctionDefinition.EQUIPMENT_RECORD_PULL, true);
  }

  public disableAllEquipmentRecordServerPulls(): void {
    this.setAllowAllDmlssServerFunction(DmlssFunctionDefinition.EQUIPMENT_RECORD_PULL, false);
  }

  public testMyBatisConnectivity(dmlssServer: DmlssServer): void {
    this.dmlssApiService.checkDmlssServerConnectivity(dmlssServer.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('MyBatis Connectivity Test started');
      });
  }

  public clearCriticalItemInventoryRecords(dmlssServer: DmlssServer): void {
    this.dmlssApiService.clearCriticalItemInventoryRecords(dmlssServer.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Clearing of Critical Items initiated');
      });
  }

  public testAllMyBatisConnectivity(): void {
    this.dmlssApiService.checkAllDmlssServersConnectivity()
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('MyBatis Connectivity Test started');
      });
  }

  public cancelServerFunctionRowEdit(i: number) {
    this.editableDmlssServerFunction = null;
    this.editableDmlssServerFunctionId = '';
    this.editableDmlssServerFunctionDmlssServerId = '';
  }

  public saveDmlssServerFunctionConfiguration(dmlssServerId: string, dmlssServerFunction: DmlssServerFunction) {
    this.dmlssApiService.saveDmlssServerFunctionConfiguration(dmlssServerId, dmlssServerFunction)
      .pipe(takeUntil(this.destroy$))
      .subscribe(updatedDmlssServerFunctionConfiguration => {
        this.notificationService.successMsg('Dmlss Server saved');
        this.editableDmlssServerFunction.serverConfiguration = updatedDmlssServerFunctionConfiguration;
        this.editableDmlssServerFunction = null;
        this.editableDmlssServerFunctionCopy = null;
        this.editableDmlssServerFunctionId = '';
        this.editableDmlssServerFunctionDmlssServerId = '';

      });
  }

  public toggleServerFunctionRowEdit(dmlssServerId: string, dmlssServerFunction: DmlssServerFunction) {
    this.editableDmlssServerFunction = dmlssServerFunction;
    const a = JSON.stringify(dmlssServerFunction);
    this.editableDmlssServerFunctionCopy = JSON.parse(a);
    this.editableDmlssServerFunctionId = dmlssServerFunction.dmlssFunctionRef.id;
    this.editableDmlssServerFunctionDmlssServerId = dmlssServerId;
  }
}
