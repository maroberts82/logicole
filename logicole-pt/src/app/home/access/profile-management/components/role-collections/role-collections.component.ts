import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output} from '@angular/core';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {RoleRef} from '../../../../../models/role-ref.model';
import {Role} from '../../../../../models/role.model';
import {RoleFunctionalAreaConfig} from '../../../../../models/role-functional-area-config.model';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {RoleCollection} from '../../models/role-collection';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationRef} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-role-collections',
  templateUrl: './role-collections.component.html'
})
export class RoleCollectionsComponent implements OnChanges, OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() private roleRefs: RoleRef[];
  @Input() public viewOnly: boolean;
  @Input() public userRequestMode: boolean;
  @Input() public allAssignableRolesMode: boolean;
  @Input() public isAssignableRoles: boolean;

  @Output() public roleWithAssignableRolesIsSelected: EventEmitter<boolean> = new EventEmitter();
  @Output() public isLoading: EventEmitter<boolean> = new EventEmitter();

  public loadingRoleCollections: boolean = true;
  private allRoles: Role[];
  private roleOpts: any[];
  private roleFunctionalAreas: RoleFunctionalAreaConfig[];
  public roleCollections: RoleCollection[] = [];
  private scopedOrgIds: string[] = [];

  constructor(private arraySortPipe: ArraySortPipePipe,
              private logger: LoggerService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private roleApiService: RoleApiService,
              private scopeCoversService: ScopeCoversService,
              private userProfileManagementService: ProfileManagementService,
              private userRequestManagementService: UserRequestManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {}

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(): void {
    this.loadFunctionalAreaOptions();
  }

  private loadFunctionalAreaOptions(): void {
    this.roleApiService.getFunctionalAreaOptions().subscribe(roleFunctionalAreas => {
      this.roleFunctionalAreas = roleFunctionalAreas;
      this.determineRoleDataCall();
    });
  }

  private determineRoleDataCall(): void {
    this.isAssignableRoles ? this.loadAssignableRolesData() : this.loadRolesData();
  }

  private determineNodeTypeId(): string {
    let nodeTypeId: string;
    if (this.userRequestMode) {
      if (this.userRequestManagementService.userRequest.nodeTypeRef != null
        && this.userRequestManagementService.userRequest.nodeTypeRef.id != null) {
        nodeTypeId = this.userRequestManagementService.userRequest.nodeTypeRef.id;
      }
    } else if (this.userProfileManagementService.userProfile != null) {
      nodeTypeId = this.userProfileManagementService.userProfile.nodeTypeRef.id;
    } else if (this.userProfileManagementService.groupInvitation) {
      nodeTypeId = this.userProfileManagementService.groupInvitation.userProfileTemplate.nodeTypeRef.id;
    }
    return nodeTypeId;
  }

  private determineScopeNodeRefs(): OrganizationRef[] {
    let scopeNodeRefs: OrganizationRef[] = [];
    if (this.userRequestMode) {
      if (this.userRequestManagementService.userRequest.scopeNodeRefs != null && this.userRequestManagementService.userRequest.scopeNodeRefs.length > 0) {
        scopeNodeRefs = this.userRequestManagementService.userRequest.scopeNodeRefs;
      }
    } else if (this.userProfileManagementService.userProfile != null) {
      scopeNodeRefs = this.userProfileManagementService.userProfile.scopeNodeRefs;
    } else if (this.userProfileManagementService.groupInvitation) {
      scopeNodeRefs = this.userProfileManagementService.groupInvitation.userProfileTemplate.scopeNodeRefs;
    }
    return scopeNodeRefs;
  }

  // Get Orgs the profile has access to
  private getScopeCovers(): void {
    const nodeTypeId: string = this.determineNodeTypeId();
    const scopeNodeRefs: OrganizationRef[] = this.determineScopeNodeRefs();
    const scopeSelectedIdList = this.utilService.convertHashToList(scopeNodeRefs, 'id');

    if (this.utilService.isNullOrEmpty(nodeTypeId) || this.utilService.isArrayNullOrEmpty(scopeNodeRefs)) {
      this.roleCollections = [];
      this.loadingRoleCollections = false;
      return;
    }

    this.scopeCoversService.getScopeCoversByOrganizationIds(nodeTypeId, scopeSelectedIdList).subscribe(organizations => {
      if (organizations != null && organizations.length > 0) {
        organizations.forEach(orgRef => {
          if (orgRef != null) {
            this.scopedOrgIds.push(orgRef.id);
          }
        });
        this.determineRoleDataCall();
      }
    }, () => {
      this.notificationService.errorMsg('Error retrieving scope covered');
    });
  }

  // private loadAssignableRoleDataByNodeIds(): void {
  //   this.roleOpts = [];
  //
  //   if (this.scopedOrgIds.length < 1) {
  //     this.getScopeCovers();
  //     return;
  //   } else {
  //     if (this.userRequestMode) {
  //       this.roleApiService.getUserRequestAssignableRolesByNodeIds(this.userRequestManagementService.userRequest.id, this.scopedOrgIds)
  //         .subscribe((roles: Role[]) => {
  //           this.allRoles = roles;
  //           this.buildRoleOpts();
  //         });
  //     } else {
  //       if (!this.utilService.isNullOrEmpty(this.userProfileManagementService.userProfile)) {
  //         if (this.utilService.isStringNullOrEmpty(this.userProfileManagementService.userProfile.id)) {
  //           this.userProfileManagementService.userProfile.id = '';
  //         }
  //         this.roleApiService.getAssignableRolesByNodeIds(this.userProfileManagementService.userProfile.id, this.scopedOrgIds)
  //           .subscribe((roles: Role[]) => {
  //             this.allRoles = roles;
  //             this.buildRoleOpts();
  //           });
  //       } else if (this.userProfileManagementService.groupInvitation) {
  //         if (this.utilService.isStringNullOrEmpty(this.userProfileManagementService.groupInvitation.id)) {
  //           this.userProfileManagementService.groupInvitation.id = '';
  //         }
  //         this.roleApiService.getGroupInvitationAssignableRolesByNodeIds(this.userProfileManagementService.groupInvitation.id, this.scopedOrgIds)
  //           .subscribe((roles: Role[]) => {
  //             this.allRoles = roles;
  //             this.buildRoleOpts();
  //           });
  //       }
  //     }
  //   }
  // }

  // private loadAssignableRoleData(): void {
  //   this.roleOpts = [];
  //   const nodeTypeId: string = this.determineNodeTypeId();
  //   const scopeNodeRefs: OrganizationRef[] = this.determineScopeNodeRefs();
  //   const scopeSelectedIdList = this.utilService.convertHashToList(scopeNodeRefs, 'id');
  //
  //   if (this.utilService.isNullOrEmpty(nodeTypeId) || this.utilService.isArrayNullOrEmpty(scopeNodeRefs)) {
  //     this.roleCollections = [];
  //     this.loadingRoleCollections = false;
  //     return;
  //   }
  //
  //   if (this.userRequestMode) {
  //     this.roleApiService.getUserRequestAssignableRolesHereAndBelow(this.userRequestManagementService.userRequest.id, nodeTypeId, scopeSelectedIdList)
  //       .subscribe((roles: Role[]) => {
  //         this.allRoles = roles;
  //         this.buildRoleOpts();
  //       });
  //   } else {
  //     if (!this.utilService.isNullOrEmpty(this.userProfileManagementService.userProfile)) {
  //       if (this.utilService.isStringNullOrEmpty(this.userProfileManagementService.userProfile.id)) {
  //         this.userProfileManagementService.userProfile.id = '';
  //       }
  //       this.roleApiService.getAssignableRolesHereAndBelow(this.userProfileManagementService.userProfile.id, nodeTypeId, scopeSelectedIdList)
  //         .subscribe((roles: Role[]) => {
  //           this.allRoles = roles;
  //           this.buildRoleOpts();
  //         });
  //     } else if (this.userProfileManagementService.groupInvitation) {
  //       if (this.utilService.isStringNullOrEmpty(this.userProfileManagementService.groupInvitation.id)) {
  //         this.userProfileManagementService.groupInvitation.id = '';
  //       }
  //       this.roleApiService.getGroupInvitationAssignableRolesHereAndBelow(this.userProfileManagementService.groupInvitation.id, nodeTypeId, scopeSelectedIdList)
  //         .subscribe((roles: Role[]) => {
  //           this.allRoles = roles;
  //           this.buildRoleOpts();
  //         });
  //     }
  //   }
  // }

  // Gets Roles at Node Ids (Role Section)
  private loadRolesData(): void {
    this.roleOpts = [];

    if (this.scopedOrgIds.length < 1) {
      this.getScopeCovers();   // Go get'em and come back
      return;
    } else {

      if (this.userProfileManagementService.userProfile){
        this.isLoading.emit(true);
        this.roleApiService.getProfileRoles(this.userProfileManagementService.userProfile).pipe(
          takeUntil(this.destroy$),
          finalize(() =>
            this.isLoading.emit(false)
          )
        ).subscribe(roles => {
          this.allRoles = roles;
          this.buildRoleOpts();
        });
      } else if (this.userProfileManagementService.groupInvitation){
        this.isLoading.emit(true);
        this.roleApiService.getGroupProfileRoles(this.userProfileManagementService.groupInvitation).pipe(
          takeUntil(this.destroy$),
          finalize(() =>
            this.isLoading.emit(false)
          )
        ).subscribe(roles => {
          this.allRoles = roles;
          this.buildRoleOpts();
        });
      } else {
        this.notificationService.errorMsg("Invitation information missing");
        // go back to access page
      }

    }
  }

  // Gets All Roles Here and Below (Assignable Roles)
  private loadAssignableRolesData(): void {
    this.roleOpts = [];
    const nodeTypeId: string = this.determineNodeTypeId();
    const scopeNodeRefs: OrganizationRef[] = this.determineScopeNodeRefs();

    if (this.utilService.isNullOrEmpty(nodeTypeId) || this.utilService.isArrayNullOrEmpty(scopeNodeRefs)) {
      this.roleCollections = [];
      this.loadingRoleCollections = false;
      return;
    }

    if (this.userProfileManagementService.userProfile){
      this.isLoading.emit(true);
      this.roleApiService.getProfileAssignableRoles(this.userProfileManagementService.userProfile)
        .pipe(
          finalize(() => {
            this.isLoading.emit(false);
          }),
          takeUntil(this.destroy$))
        .subscribe(roles => {
          this.allRoles = roles;
          this.buildRoleOpts();
        });
    } else if (this.userProfileManagementService.groupInvitation){
      this.roleApiService.getGroupProfileAssignableRoles(this.userProfileManagementService.groupInvitation)
        .pipe(
          finalize(() => {
            this.isLoading.emit(false);
          }),
          takeUntil(this.destroy$))
        .subscribe(roles => {
          this.allRoles = roles;
          this.buildRoleOpts();
        });
    } else {
      this.notificationService.errorMsg("Missing assignable roles information");
      // TODO: Back to access
    }

  }

  // Populates Functional Areas
  private populateRoleCollections(allRoles: any[]) {
    this.roleCollections = [];
    this.roleFunctionalAreas.forEach(funcArea => {
      let roles = allRoles.filter(role => role.functionalArea === funcArea.displayName);
      roles = this.arraySortPipe.transform(roles, 'name');

      if (roles.length > 0) {
        this.roleCollections.push(new RoleCollection(funcArea.displayName, roles));
      }
    });
    this.loadingRoleCollections = false;
  }

  // Populates checkboxes
  public buildRoleOpts() {

    const currentUserAssignableRoleRefs: Array<RoleRef> = this.loginService.getCurrentUser().profile.assignableRoleRefs;
    const currentUserAssignableRoleIds = currentUserAssignableRoleRefs.map(currentUserAssignableRole => currentUserAssignableRole.id);

    for (const role of this.allRoles) {
      let allowed: boolean = false;
      let allowedText: string = 'checkbox is not checked';
      let disabled: boolean = false;

      if (currentUserAssignableRoleIds && !this.loginService.getCurrentUser().profile.isAllAssignableRoles) {
        if (currentUserAssignableRoleIds.indexOf(role.id) == -1) {
          disabled = true;
        }
      }

      const profileRoleRef = this.roleRefs.find(roleRef => roleRef.id === role.id);
      if (profileRoleRef) {
        allowed = true;
        allowedText = 'checkbox is checked';
      }

      let alreadyExistsInArray: boolean = false;
      for (let i = 0; i < this.roleOpts.length; i++) {
        const roleOpt = this.roleOpts[i];
        if (roleOpt.id === role.id) {
          alreadyExistsInArray = true;
          break;
        }
      }

      if (!alreadyExistsInArray) {
        this.roleOpts.push({
          'id': role.id,
          'name': role.name,
          'allowed': allowed,
          'readOnly': role.systemRole,
          'functionalArea': role.functionalArea,
          'systemRole': role.systemRole,
          'isActive': role.isActive,
          'allowedText': allowedText,
          'disabled': disabled
        });
      }
    }

    if (this.viewOnly) {
      this.populateRoleCollections(this.roleOpts.filter(role => role.allowed));
    } else {
      this.populateRoleCollections(this.roleOpts);
    }
  }

  public determineIfRoleWithAssignableRolesAssigned($event): void {
    this.roleWithAssignableRolesIsSelected.emit($event);
  }

}
