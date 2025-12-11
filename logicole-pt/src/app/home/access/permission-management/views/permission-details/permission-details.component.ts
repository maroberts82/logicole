import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionSelectionService} from '../../services/permission-selection.service';
import {PermissionApiService} from '../../services/permission-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-permission-details',
  templateUrl: './permission-details.component.html',
  styleUrls: ['./permission-details.component.scss']
})
export class PermissionDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public permission: PermissionDetailed = null;
  public loading: boolean;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionApiService: PermissionApiService,
              private permissionSelectionService: PermissionSelectionService) {
  }

  public ngOnInit(): void {
    this.loadPermission();
    this.permission = this.permissionSelectionService.permission;
    if (this.permission === null) {
      this.goToPermissionAdmin();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToPermissionAdmin(): void {
    this.navigationService.back();
  }

  private loadPermission(): void {
    if (this.permissionSelectionService.permission) {
      this.loading = true;
      this.permissionApiService.getPermissionById(this.permissionSelectionService.permission.id)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.loading = false; }))
        .subscribe(permission => {
        this.permissionSelectionService.permission = permission;
        this.permission = permission;
      });
    }
  }

  public onDeletePermissionClick() {
    this.deletePermission();
  }

  private deletePermission(): void {
    this.loading = true;
    this.permissionApiService.deletePermissionById(this.permissionSelectionService.permission.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loading = false; }))
      .subscribe(() => {
        this.notificationService.successMsg('Permission removed and roles updated');
          this.goToPermissionAdmin();
      });
  }

}
