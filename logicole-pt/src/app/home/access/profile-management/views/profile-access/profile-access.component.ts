import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {CurrentUserProfile, LcNodeTree, Organization, OrganizationRef, OrganizationTypeReference} from '@lc-app-models';
import {InvitationApiService} from '../../services/invitation-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UtilService} from '../../../../../services/util.service';
import {AccessSelection} from '../../models/access-selection';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {UserRequestApiService} from '../../../user-request-management/services/user-request-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {OrganizationManagementComponent} from '../../../../organization/organization-management/organization-management.component';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-profile-access',
  templateUrl: './profile-access.component.html'
})
export class ProfileAccessComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoadingAccessTo: boolean;
  public newProfileMode: boolean;

  private NODE_TYPE_ROOT_ID: string = '58efd64244c0a5e103d6f38a';
  private NODE_TYPE_DEV_ROOT_ID: string = '59c92bfb67c093f90b2f1159';
  public orgTypeRefOptions: any[];
  private orgTypeRefs: OrganizationTypeReference[];

  public orgTypeIdSelected: string;
  public orgTypeRefSelected: OrganizationTypeReference;
  public preSelectionIds: string[] = [];
  public scopeNodeRefs: OrganizationRef[];
  public scopeCovers: Organization[] = [];
  public scopeSelected: any = {};
  private scopeSelectedList: any[] = [];
  public title: string = 'Profile Access';
  public accessSelected: AccessSelection = new AccessSelection();

  @Input() public editProfileMode: boolean;
  @Input() public editGroupInvitationMode: boolean;
  @Input() public userRequestMode: boolean;
  @Input() public editingAccess: boolean;
  @Output() public editingAccessChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('organizationManagementComponent')
  public organizationManagementComponent: OrganizationManagementComponent;

  @ViewChild('orgForm', { static: true })
  public orgForm: NgForm;

  constructor(private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private organizationService: OrganizationService,
              private profileApiService: ProfileApiService,
              private scopeCoversService: ScopeCoversService,
              private simpleTreeService: DmlesSimpleTreeService<Organization>,
              public userProfileManagementService: ProfileManagementService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              private utilService: UtilService) {

  }

  public ngOnInit(): void {

    this.newProfileMode = this.userProfileManagementService.isNewInvitation();

    if (this.userRequestMode) {
      this.scopeNodeRefs = this.userRequestManagementService.userRequest.scopeNodeRefs;
      const currentUser: CurrentUserProfile = this.loginService.getCurrentUser();
      this.orgTypeRefSelected = (this.userRequestManagementService.userRequest != null
        && this.userRequestManagementService.userRequest.nodeTypeRef != null
        && this.userRequestManagementService.userRequest.nodeTypeRef.id != null) ? this.userRequestManagementService.userRequest.nodeTypeRef : currentUser.profile.nodeTypeRef;
    } else if (this.userProfileManagementService.userProfile) {
      this.scopeNodeRefs = this.userProfileManagementService.userProfile.scopeNodeRefs;
      this.orgTypeRefSelected = this.userProfileManagementService.userProfile.nodeTypeRef;
    } else if (this.userProfileManagementService.groupInvitation) {
      this.scopeNodeRefs = this.userProfileManagementService.groupInvitation.userProfileTemplate.scopeNodeRefs;
      this.orgTypeRefSelected = this.userProfileManagementService.groupInvitation.userProfileTemplate.nodeTypeRef;
    } else {
      this.goToUserProfileManagement();
    }

    this.setupSimpleTree();
    this.orgTypeIdSelected = this.orgTypeRefSelected.id;
    this.getPreSelections();
    this.loadOrganizationTypes();
  }

  private setupSimpleTree(): void {
    this.simpleTreeService.setCurrentNodeId(null);
    this.simpleTreeService.nodeChecked
      .pipe(takeUntil(this.destroy$))
      .subscribe(org => {
        this.onNodeClicked(org);
      });
    this.simpleTreeService.nodeClicked
      .pipe(takeUntil(this.destroy$))
      .subscribe(org => {
        this.onNodeClicked(org);
      });
  }

  private loadOrganizationTypes(): void {
    this.organizationService.getOrganizationTypesReduced().subscribe(orgTypeRefs => {
      this.orgTypeRefs = orgTypeRefs;
      this.orgTypeRefOptions = orgTypeRefs.map(orgTypeRef => {
        return {
          text: orgTypeRef.name,
          value: orgTypeRef.id
        };
      });
    });
  }

  private isCurrentUserInRootOrganizationType() {
    return this.loginService.getCurrentUser().profile.nodeTypeRef.id === this.NODE_TYPE_ROOT_ID
      || this.loginService.getCurrentUser().profile.nodeTypeRef.id === this.NODE_TYPE_DEV_ROOT_ID;
  }

  private getPreSelections(): void {
    if (this.userRequestMode) {
      if (this.userRequestManagementService.userRequest == null
        || this.userRequestManagementService.userRequest.scopeNodeRefs == null
        || this.userRequestManagementService.userRequest.scopeNodeRefs.length < 1) {
        const currentUserNode: OrganizationRef = this.loginService.getCurrentUser().profile.currentNodeRef;
        this.preSelectionIds.push(currentUserNode.id);
        this.simpleTreeService.setCurrentNodeId(currentUserNode.id);
        this.updateScopeSelected(currentUserNode.id, currentUserNode.name, true);
      } else {
        this.scopeNodeRefs.forEach(nodeRef => {
          this.preSelectionIds.push(nodeRef.id);
          this.simpleTreeService.setCurrentNodeId(nodeRef.id);
          this.updateScopeSelected(nodeRef.id, nodeRef.name, true);
        });
      }
    } else {
      this.scopeNodeRefs.forEach(nodeRef => {
        this.preSelectionIds.push(nodeRef.id);
        this.simpleTreeService.setCurrentNodeId(nodeRef.id);
        this.updateScopeSelected(nodeRef.id, nodeRef.name, true);
      });
    }
    this.processScope();
  }

  private processScope() {
    this.isLoadingAccessTo = true;
    if (this.scopeSelected && this.utilService.getHashLength(this.scopeSelected) > 0) {
      const nodeTypeId = this.orgTypeIdSelected;
      const scopeSelectedIdList = this.utilService.convertHashToList(this.scopeSelected, 'id');
      this.scopeSelectedList = this.utilService.convertHashToList(this.scopeSelected);
      this.scopeCoversService.getScopeCoversByOrganizationIds(nodeTypeId, scopeSelectedIdList).subscribe(organizations => {
        this.scopeCovers = organizations;
        this.setAccessSelected();
        this.isLoadingAccessTo = false;
      }, error => {
        this.logger.error(`Error getting scope covers by org ids: ${JSON.stringify(error)}`);
        this.scopeCovers = [];
        this.setAccessSelected();
        this.isLoadingAccessTo = false;
      });
    } else {
      this.scopeCovers = [];
      this.setAccessSelected();
    }
  }

  private setAccessSelected(): void {
    this.accessSelected = new AccessSelection();
    this.accessSelected.nodeTypeSelected = this.orgTypeRefSelected;
    this.accessSelected.scopeSelectedList = this.scopeSelectedList;
    this.accessSelected.scopeCovers = this.scopeCovers;
  }

  private updateScopeSelected(nodeId: string, nodeName: string, isChecked: boolean): void {
    const scopeObj: any = {
      id: nodeId,
      name: nodeName
    };

    if (isChecked) {
      this.scopeSelected[scopeObj.id] = scopeObj;
    } else {
      delete this.scopeSelected[scopeObj.id];
    }
  }

  private onNodeClicked(row: LcNodeTree<Organization>): void {

    const rowData = row;

    this.updateScopeSelected(rowData.id, rowData.name, row.checked);
    this.processScope();
  }

  public isScopeCovered() {
    return this.scopeCovers && this.scopeCovers.length > 0;
  }

  public isScopeSelected() {
    return this.utilService.getHashLength(this.scopeSelected) > 0;
  }

  public updateScopeCovered(orgTypeId: string) {
    this.orgTypeIdSelected = orgTypeId;
    this.orgTypeRefSelected = this.orgTypeRefs.find(ref => ref.id === this.orgTypeIdSelected);
    this.processScope();
  }

  public getSelectedScopes() {
    const scopes = [];
    for (const scope of Object.keys(this.scopeSelected)) {
      scopes.push(this.scopeSelected[scope]);
    }
    return scopes;
  }

  public saveAccess(): void {
    if (this.isValid()) {
      this.processAccess();
      if (this.userProfileManagementService.userProfile) {
        this.saveUserProfileAccess();
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
      } else {
        this.saveGroupInvitationAccess();
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
      }
    }
  }

  private saveUserProfileAccess(): boolean {
    if (!this.orgForm.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.orgForm));
      return true;
    }

    this.profileApiService.updateProfileAccess(this.userProfileManagementService.userProfile).subscribe(userProfile => {
      this.userProfileManagementService.profileData$.next(true);
      if (userProfile) {
        this.userProfileManagementService.userProfile = userProfile;
        this.userProfileManagementService.refreshProfile = true;
        this.notificationService.successMsg('Access updated');
        if (this.editProfileMode) {
          this.editingAccess = false;
          this.editingAccessChange.emit(this.editingAccess);
        } else {
          this.navigationService.back();
        }
      } else {
        this.notificationService.errorMsg('An error while updating access');
      }
    });
  }

  private saveGroupInvitationAccess(): void {
    const invitationUrl = this.userProfileManagementService.groupInvitation.invitationUrl;
    this.invitationApiService.updateGroupInvitation(this.userProfileManagementService.groupInvitation).subscribe(groupInvitation => {
      if (groupInvitation) {
        this.userProfileManagementService.groupInvitation = groupInvitation;
        this.userProfileManagementService.groupInvitation.invitationUrl = invitationUrl;
        this.userProfileManagementService.refreshGroupInvitation = true;
        this.notificationService.successMsg('Access updated');
        if (this.editGroupInvitationMode) {
          this.editingAccess = false;
          this.editingAccessChange.emit(this.editingAccess);
        } else {
          this.navigationService.back();
        }
      } else {
        this.notificationService.errorMsg('An error while updating access');
      }
    });
  }

  public isValid(): boolean {
    return this.isLevelValid() && this.isScopeValid() && this.isScopeCoversValid();
  }

  public isLevelValid(): boolean {
    return this.accessSelected.nodeTypeSelected && this.accessSelected.nodeTypeSelected.id;
  }

  public isScopeValid(): boolean {
    return this.accessSelected.scopeSelectedList && this.accessSelected.scopeSelectedList.length > 0;
  }

  public isScopeCoversValid(): boolean {
    return this.scopeCovers.length > 0;
  }

  public processAccess(): void {
    const firstInScope = this.accessSelected.scopeCovers[0];
    if (this.userRequestMode) {
      this.userRequestManagementService.userRequest.managedByNodeRef = this.loginService.getCurrentUser().profile.currentNodeRef;
      if (this.accessSelected.nodeTypeSelected != null) {
        this.userRequestManagementService.userRequest.nodeTypeRef = this.buildOrganizationTypeRef(this.accessSelected.nodeTypeSelected);
      }
      if (this.accessSelected.scopeSelectedList != null && this.accessSelected.scopeSelectedList.length > 0) {
        this.userRequestManagementService.userRequest.scopeNodeRefs = this.accessSelected.scopeSelectedList;
      }
    } else if (this.userProfileManagementService.userProfile) {
      this.userProfileManagementService.userProfile.managedByNodeRef = this.loginService.getCurrentUser().profile.currentNodeRef;
      this.userProfileManagementService.userProfile.nodeTypeRef = this.buildOrganizationTypeRef(this.accessSelected.nodeTypeSelected);
      this.userProfileManagementService.userProfile.currentNodeRef = this.buildOrganizationRef(firstInScope.id, firstInScope.name);
      this.userProfileManagementService.userProfile.scopeNodeRefs = this.accessSelected.scopeSelectedList;
    } else {
      this.userProfileManagementService.groupInvitation.userProfileTemplate.managedByNodeRef = this.loginService.getCurrentUser().profile.currentNodeRef;
      this.userProfileManagementService.groupInvitation.userProfileTemplate.nodeTypeRef = this.buildOrganizationTypeRef(this.accessSelected.nodeTypeSelected);
      this.userProfileManagementService.groupInvitation.userProfileTemplate.currentNodeRef = this.buildOrganizationRef(firstInScope.id, firstInScope.name);
      this.userProfileManagementService.groupInvitation.userProfileTemplate.scopeNodeRefs = this.accessSelected.scopeSelectedList;
    }
  }

  private goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }

  public goBack(): void {
    if (this.newProfileMode) {
      this.goToNewInvitation();
    } else {
      this.navigationService.back();
    }
  }

  private goToNewInvitation(): void {
    if (this.userProfileManagementService.userProfile) {
      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION);
    } else {
      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION);
    }
  }

  public goToRoles(): void {
    if (this.isValid()) {
      this.processAccess();
      if (this.userProfileManagementService.userProfile) {
        this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION_ROLES);
      } else {
        this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_ROLES);
      }
    }
  }

  private buildOrganizationRef(id: string, name: string): OrganizationRef {
    const nodeRef = new OrganizationRef();
    nodeRef.id = id;
    nodeRef.name = name;
    return nodeRef;
  }

  private buildOrganizationTypeRef(nodeType: OrganizationTypeReference): OrganizationTypeReference {
    const nodeTypeRef = new OrganizationTypeReference();
    nodeTypeRef.id = nodeType.id;
    nodeTypeRef.name = nodeType.name;
    nodeTypeRef.level = nodeType.level;
    return nodeTypeRef;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
