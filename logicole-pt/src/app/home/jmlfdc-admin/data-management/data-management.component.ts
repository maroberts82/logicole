import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SystemApiService} from '../../../services/system-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService, ProfileApiService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssignableRolesCleanupResponse} from './models/assignable-roles-cleanup-response.model';
import {AssignableRolesCleanupResponseWrapper} from './models/assignable-roles-cleanup-response-wrapper.model';
import {PermissionService} from '../../../services/permission.service';
import {DataManagementElementConstants} from './constants/data-management-element.constants';
import {FMUserOrganizationConversionResponse} from './models/fm-user-organization-conversion-response.model';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'lc-data-management',
  templateUrl: './data-management.component.html'
})
export class DataManagementComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean;

  private initialResponseMessage: string = 'Cleanup Assignable Roles and click ID to view JSON data.';
  public cleanupResponse: string = this.initialResponseMessage;
  public fmConversionResponse: string = "";
  public fmAppUserProfileResponse: string = "";
  public fmAppUserProfileBackupResponse: string = "";
  public isRunBackup: boolean = true;
  public canCleanDevProfiles: boolean = false;

  @ViewChild('assignableRolesCleanupResponseDataWrapper', {static: true})
  public assignableRolesCleanupResponseDataWrapper: LcDataWrapperComponent;
  public assignableRolesCleanupResponseDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assignableRolesCleanupResponseDataWrapper',
    title: 'Cleanup Results',
    showExport: true,
    sortSettings: {
      defaultSortField: 'id',
      sortDirection: '-'
    },
    exportSettings: {
      fileName: 'assignableRolesCleanupResponseData'
    },
    dataFields: [
      {name: 'id', label: 'ID', filterable: true, sortable: true, exportable: true, clickCallback: (item: AssignableRolesCleanupResponse) => this.onItemClicked(item)},
      {name: 'profileName', label: 'Profile Name', filterable: true, sortable: true, exportable: true},
      {name: 'firstName', label: 'First Name', filterable: true, sortable: true, exportable: true},
      {name: 'lastName', label: 'Last Name', filterable: true, sortable: true, exportable: true},
      {name: 'email', label: 'Email', filterable: true, sortable: true, exportable: true},
      {name: 'removedRolesCount', label: 'Removed Roles', filterable: true, sortable: true, exportable: true},
      {name: 'addedRolesCount', label: 'Added Roles', filterable: true, sortable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 50
    },
    isInnerObject: true
  };

  public displayAssignableRolesCleanupResponse: AssignableRolesCleanupResponse[];

  @ViewChild('realPropertyProfileConversionDataWrapper', {static: true})
  public realPropertyProfileConversionDataWrapper: LcDataWrapperComponent;
  public realPropertyProfileConversionDataWrapperSettings: LcDataWrapperSettings = {
    id: 'realPropertyProfileConversionDataWrapper',
    title: 'Conversion Results',
    showExport: true,
    sortSettings: {
      defaultSortField: 'email',
      sortDirection: ''
    },
    exportSettings: {
      fileName: 'realPropertyProfileConversionData'
    },
    dataFields: [
      {name: 'userId', label: 'User ID', filterable: true, sortable: true, exportable: true, clickCallback: (item: FMUserOrganizationConversionResponse) => this.onFmItemClicked(item)},
      {name: 'profileName', label: 'Profile Name', filterable: true, sortable: true, exportable: true},
      {name: 'email', label: 'Email', filterable: true, sortable: true, exportable: true},
      {name: 'firstName', label: 'First Name', filterable: true, sortable: true, exportable: true},
      {name: 'lastName', label: 'Last Name', filterable: true, sortable: true, exportable: true},
      {name: 'conversionStatus', label: 'Conversion Status', filterable: true, sortable: true, exportable: true},
      {name: 'flattenedMessages', label: 'Messages', filterable: false, sortable: false, exportable: true, tableViewable: false}
    ],
    paginationSettings: {
      itemsPerPage: 50
    },
    isInnerObject: true
  };

  public displayRealPropertyProfileConversion: FMUserOrganizationConversionResponse[];

  constructor(private systemApi: SystemApiService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private profileApi: ProfileApiService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(DataManagementElementConstants.DEV_PROFILE_SYNC)){
      this.canCleanDevProfiles = true;
    }
  }

  public onCleanupAssignableRolesClick() {
    this.executeAssignableRolesCleanup();
  }

  public onRevertClick() {
    this.executeRevert();
  }

  private executeAssignableRolesCleanup(): void {
    this.assignableRolesCleanupResponseDataWrapper.populateDataList([]);
    this.isLoading = true;
    this.profileApi.getAssignableRolesCleanupResponse(this.isRunBackup)
    .pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe((response: AssignableRolesCleanupResponseWrapper) => {
      this.assignableRolesCleanupResponseDataWrapper.populateDataList(this.mapExtraFields(response.cleanupResponses));
    });
  }

  private executeRevert(): void {
    this.isLoading = true;
    this.profileApi.revertAppUserProfileCollection()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      ).subscribe((response: boolean) => {
      this.notificationService.successMsg('AppUserProfile Reverted');
    });
  }

  private executeConversion(){
    this.isLoading = true;
    this.profileApi.updateFMUserOrganizations()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(_ => {

        this.notificationService.successMsg('Service and Installation RP Profiles Converted');

        this.profileApi.updateFMSiteUserOrganizations()
          .pipe(takeUntil(this.destroy$))
          .subscribe(_ => {
            this.notificationService.successMsg('Site RP Profiles Converted');
            this.isLoading = false;
          });

      });
  }

  private executeClearUserBackup(){
    this.isLoading = true;
    this.profileApi.clearUserBackup()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(_ => {
        this.notificationService.successMsg('User Backup Cleared');
        this.isLoading = false;
      });
  }

  private executeGetConversionResults(){
    this.isLoading = true;
    this.profileApi.getFMUserOrganizationConversions()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(response => {
        this.isLoading = false;
        this.realPropertyProfileConversionDataWrapper.populateDataList(this.mapExtraRpFields(response));
      });
  }

  private executeClearConversionResults(){
    this.isLoading = true;
    this.profileApi.clearConversionResults()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(_ => {
        this.isLoading = false;
        this.fmConversionResponse = '';
        this.fmAppUserProfileResponse = '';
        this.fmAppUserProfileBackupResponse = '';
        this.realPropertyProfileConversionDataWrapper.populateDataList([]);
      });
  }

  private executeGetProfileById(userId: string){
    this.profileApi.getUserProfileById(userId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(data => {
        this.fmAppUserProfileResponse = JSON.stringify(data, null, 4);
      });
  }

  private executeGetBackupProfileById(userId: string){
    this.profileApi.getBackupUserProfileById(userId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(data => {
        this.fmAppUserProfileBackupResponse = JSON.stringify(data, null, 4);
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEnumSync(): void {
    this.isLoading = true;
    this.systemApi.updateEnumCollections()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(_ => {
        this.notificationService.successMsg('Enum Data Synced');
        this.isLoading = false;
      });
  }

  public onDevProfileCleanup(): void {
    this.isLoading = true;
    this.profileApi.cleanUpDevProfiles()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(_ => {
        this.notificationService.successMsg('Dev Profiles cleaned up');
        this.isLoading = false;
      });
  }

  public onConvertClick() {
    this.executeConversion();
  }

  public onClearBackupClick() {
    this.executeClearUserBackup();
  }

  public onConversionDataClick() {
    this.executeGetConversionResults();
  }

  public onClearConversionResultsClick() {
    this.executeClearConversionResults();
  }

  private onItemClicked(item: AssignableRolesCleanupResponse) {
    this.cleanupResponse = JSON.stringify(item, null, 4);
  }

  private onFmItemClicked(item: FMUserOrganizationConversionResponse) {
    this.fmConversionResponse = JSON.stringify(item, null, 4);
    this.executeGetProfileById(item.userId);
    this.executeGetBackupProfileById(item.userId);
  }

  private mapExtraFields(assignableRoles: AssignableRolesCleanupResponse[]): AssignableRolesCleanupResponse[] {
    return assignableRoles.map(assignableRole => {
      return {
        ...assignableRole,
        removedRolesCount: assignableRole.removedAssignableRoles.length,
        addedRolesCount: assignableRole.addedAssignableRoles.length
      };
    });
  }

  private mapExtraRpFields(conversionResponses: FMUserOrganizationConversionResponse[]): FMUserOrganizationConversionResponse[] {
    return conversionResponses.map(conversionResponse => {
      return {
        ...conversionResponse,
        flattenedMessages: this.flattenMessages(conversionResponse.messages)
      };
    });
  }

  private flattenMessages(messages: string[]): string {
    const msgs = messages;
    let flattenedMessages: string = '';
    for(const key in msgs) {
      flattenedMessages = flattenedMessages + (this.utilService.convertStringToInteger(key) + 1) + ' - ' + msgs[key] + '\n';
    }

    return flattenedMessages.trim();
  }

}
