import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Role} from '@lc-app-models';
import {RoleSelectionService} from '../../services/role-selection.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {RoleApiService} from '../../services/role-api.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-role-details',
  templateUrl: './role-details.component.html'
})
export class RoleDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public role: Role;
  public loading: boolean;

  public canEditRole: string = ElementConstants.ROLE_MANAGEMENT_EDIT_ROLE;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private roleSelectionService: RoleSelectionService,
              private roleApiService: RoleApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.role = this.roleSelectionService.selectedRole;
    if (this.role === null) {
      this.goToRoleManagement();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToRoleManagement(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESS_ROLE_MANAGEMENT);
  }

  public onDeleteRoleClick() {
    this.deletePermission();
  }

  private deletePermission(): void {
    this.loading = true;
    this.roleApiService.deleteRoleById(this.role.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loading = false; }))
      .subscribe(() => {
        this.notificationService.successMsg('Role removed and profiles updated');
        this.goToRoleManagement();
      });
  }
}
