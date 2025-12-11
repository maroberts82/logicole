import {Component, OnInit} from '@angular/core';
import {SlepApiService} from '../services/slep-api.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepPermission} from '../models/slep-permission';
import {SlepUser} from '../models/slep-user';
import {AccessControlApiService} from './services/access-control-api.service';
import {AngularCsv} from 'angular7-csv/dist/Angular-csv';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {PermissionService} from '../../../services/permission.service';
import {SlepAppUserProfile} from '../models/slep-app-user-profile';
import {SlepUserProfile} from '../models/slep-user-profile';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'app-access-control',
  templateUrl: './access-control.component.html'
})
export class AccessControlComponent implements OnInit {

  public isSlepAccessGranted: boolean;
  public hasEditPermission: boolean;

  public userRadioFilter: string = 'All';
  public userTxtFilter: string = '';

  public serviceAgencyList: Array<string> = [];
  public serviceAgencyFilterValue: string = '';

  public dodaacList: Array<any> = [];
  public dodaacFilterValue: string = '';

  public selectedUser: any = null;
  public userList: Array<any> = [];
  public roleConstants: any = {};

  public originalPermissions: SlepPermission = new SlepPermission();
  public selectedPermissions: SlepPermission = new SlepPermission();

  public saving: boolean = false;

  constructor(private accessControlApiService: AccessControlApiService,
              private loggerService: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private siteManagementApiService: SiteManagementApiService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.slepApiService.getUser().subscribe(user => {
      this.isSlepAccessGranted = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_GRANTED) || user['slepUserProfile'] != null;

      if (this.isSlepAccessGranted) {
        this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_CONTROL_MANAGE);
        this.initServiceAgencyList();
        this.getAccessControlRoles();
        this.getUsersList();
      }
    });
  }

  public initServiceAgencyList(): void {
    this.siteManagementApiService.getInventoryServiceAgencyList().subscribe(
      result => {
        this.serviceAgencyList = result;
      }
    );
  }

  public initDodaacList(): void {
    this.siteManagementApiService.getDoDAACList([this.selectedPermissions.service], [], [true]).subscribe(
      result => {
        this.dodaacList = result;
      }
    );
  }

  public getAccessControlRoles(): void {
    this.accessControlApiService.getSlepRolesConstants().subscribe(
      result => {
        for (let i: number = 0; i < result.length; i++) {
          this.roleConstants[result[i].name] = result[i];
        }
      }
    );
  }

  public getUsersList(): void {
    this.accessControlApiService.getUserList().subscribe(
      result => {
        this.userList = [];

        if (result) {
          for (let profileIndex: number = 0; profileIndex < result.length; profileIndex++) {
            const currentProfile: SlepUser = result[profileIndex];
            const logicoleEntry: SlepAppUserProfile = currentProfile['appUserProfile'];
            const slepEntry: SlepUserProfile = currentProfile['slepUserProfile'];

            const userDodaacIds: Array<string> = [];
            if (slepEntry && slepEntry.dodaacs){
              for (let i: number = 0; i < slepEntry.dodaacs.length; i++){
                userDodaacIds.push(slepEntry.dodaacs[i].dodaacId);
              }
            }

            this.userList.push({
              lastName: logicoleEntry.lastName,
              firstName: logicoleEntry.firstName,
              id: logicoleEntry.id,
              email: logicoleEntry.email,
              created: (!this.utilService.isNullOrEmpty(logicoleEntry._metadata) && !this.utilService.isNullOrEmpty(logicoleEntry._metadata.createdDate)
                ? (new Date(logicoleEntry._metadata.createdDate)) : 'No Date Found'),
              creator: (logicoleEntry.createdBy ? logicoleEntry.createdBy : ''),
              lastLogin: (logicoleEntry.lastLoginDate ? (new Date(logicoleEntry.lastLoginDate)) : 'No Date Found'),
              phone: logicoleEntry.phoneNumber,
              reason: logicoleEntry.reasonForAccess,
              slepRole: logicoleEntry.slepRoleName,
              updated: ((slepEntry && slepEntry.updatedDate) ? (new Date(slepEntry.updatedDate)) : undefined),
              updater: (slepEntry ? ' By: ' + slepEntry.updatedBy : ''),
              service: (slepEntry ? slepEntry.customer : undefined),
              dodaacIds: userDodaacIds,
              comment: (slepEntry ? slepEntry.comment : '')
            });
          }

          this.sortUserList();
        }
      }
    );
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public userSelected(): void {
    this.originalPermissions = new SlepPermission({
      comment: this.selectedUser.comment,
      service: this.selectedUser.service,
      dodaacIds: this.selectedUser.dodaacIds ? this.selectedUser.dodaacIds : []
    });

    this.selectedPermissions = new SlepPermission(this.originalPermissions);

    this.initDodaacList();
  }

  public equals(permission1: SlepPermission, permission2: SlepPermission): boolean {
    if (permission1 == null && permission2 == null) {
      return true;
    }

    if (permission1 == null && permission2 != null ||
      permission2 == null && permission1 != null) {
      return false;
    }

    if (permission1.dodaacIds.length !== permission2.dodaacIds.length){
      return false;
    }

    for (let i: number = 0; i < permission1.dodaacIds.length; i++) {
      if (permission1.dodaacIds[i] !== permission2.dodaacIds[i]) {
        return false;
      }
    }

    return permission1.comment === permission2.comment &&
      permission1.service === permission2.service;
  }

  public saveChanges(): void {
    this.saving = true;

    if (this.selectedPermissions.service.length === 0 && this.selectedUser.slepRole !== 'SLEP DOD Program Manager') {
      this.notificationService.warningMsg('The current role requires a Service / Agency.');
      this.saving = false;
    } else if (this.selectedPermissions.dodaacIds.length === 0 &&
      (this.selectedUser.slepRole === 'SLEP Service/Agency Representative' ||
        this.selectedUser.slepRole === 'SLEP Unit Monitor')) {
      this.notificationService.warningMsg('The current role requires a DoDAAC.');
      this.saving = false;
    } else {
      this.clearSelectionFilters();

      this.accessControlApiService.updateUser(this.selectedUser, this.selectedPermissions).subscribe(
        () => {
          this.notificationService.successMsg('Your changes have been saved.');
          this.getUsersList();
          this.originalPermissions = new SlepPermission(this.selectedPermissions);
          this.saving = false;
        },
        () => {
          this.saving = false;
        }
      );
    }
  }

  public resetChanges(): void {
    this.selectedPermissions = new SlepPermission(this.originalPermissions);
    this.initDodaacList();
  }

  public exportUsers(): void {
    const options = {
      fieldSeparator: ',',
      decimalseparator: '.',
      showLabels: false,
      showTitle: false,
      useBom: true,
      headers: ['Last Name', 'First Name', 'User Profile Id', 'Email', 'Created On', 'Created By', 'Last Login', 'Phone',
        'Reason for Access', 'SLEP Role', 'Updated On', 'Updated By', 'Service/Agency', 'DoDAAC(s)', 'Comments']
    };

    const obj = new AngularCsv(this.getExportableUsers(), 'users', options);
  }

  private clearSelectionFilters() {
    this.serviceAgencyFilterValue = '';
    this.dodaacFilterValue = '';
  }

  private sortUserList(): void {
    this.userList.sort((user1: any, user2: any) => {
      if (user1.slepRole === user2.slepRole) {
        if (user1.service === user2.service) {
          if (user1.lastName === user2.lastName) {
            if (user1.firstName === user2.lastName) {
              return 0;
            } else {
              return user1.firstName > user2.firstName ? 1 : -1;
            }
          } else {
            return user1.lastName > user2.lastName ? 1 : -1;
          }
        } else {
          return user1.service > user2.service ? 1 : -1;
        }
      } else {
        return user1.slepRole > user2.slepRole ? 1 : -1;
      }
    });
  }

  private getExportableUsers(): Array<Array<string>> {
    const csvContent: Array<Array<string>> = [];

    for (let rowIndex: number = 0; rowIndex < this.userList.length; rowIndex++) {
      const currentRow: any = this.userList[rowIndex];
      const row: Array<string> = [];

      for (const eachField in currentRow) {
        if (eachField === '$$hashKey') {
          continue;
        } else if (!(Boolean(currentRow[eachField]))) {
          row.push('');
        } else if (eachField === 'dodaacIds') {
          let dodaacIdsString = '';
          for (let i = 0; i < currentRow.dodaacIds.length; i++) {
            if (dodaacIdsString.length !== 0) {
              dodaacIdsString += ', ';
            }
            dodaacIdsString += currentRow.dodaacIds[i];
          }
          row.push(dodaacIdsString);
        } else {
          row.push(currentRow[eachField].toString());
        }
      }

      csvContent.push(row);
    }

    return csvContent;
  }
}
