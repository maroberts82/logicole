import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionApiService} from '../../services/permission-api.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-permission-information',
  templateUrl: './permission-information.component.html'
})
export class PermissionInformationComponent implements OnInit, OnDestroy {

  @Input() public permission: PermissionDetailed;

  @ViewChild('editPermissionForm') public editPermissionForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public functionalAreaOptions: Array<string> = [];
  public editPermissionInfo: boolean = false;
  public permissionJson: string = '';
  public showJson: boolean = false;
  public newPermission: boolean;
  public roles: string;

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private permissionApiService: PermissionApiService, private utilService: UtilService) {
  }

  public ngOnInit() {
    this.newPermission = this.permission.id === null || this.permission.id === '';
    this.permissionJson = JSON.stringify(this.permission, null, 4);
    this.loadFunctionalAreaOptions();
    this.loadRelatedRoles();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public editPermissionGeneralInfo(): void {
    this.editPermissionInfo = true;
  }

  public submitPermissionInfo(): void {
    if (this.editPermissionForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editPermissionForm));
    } else {
      this.editPermissionInfo = false;
      this.permissionApiService.savePermissionInformation(this.permission).subscribe(permission => {
        this.permission = permission;
        this.editPermissionInfo = false;
        this.permissionJson = JSON.stringify(this.permission, null, 4);
        this.notificationService.successMsg('Permission Information successfully updated.');
      });
    }
  }

  public cancelEditPermissionInfo(): void {
    this.editPermissionInfo = false;
  }

  private loadFunctionalAreaOptions() {
    this.permissionApiService.loadFunctionalAreaOptions().subscribe(areas => this.functionalAreaOptions = areas);
  }

  private loadRelatedRoles() {
    if (this.permission.id) {
      this.permissionApiService.getRolesRelatedToPermission(this.permission.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(roles => {
          this.roles = roles.toString().split(',').join(', ');
        });
    }
  }
}
