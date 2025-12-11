import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {map} from 'rxjs/operators';
import {Role} from '../../../../../models/role.model';
import {RoleApiService} from '../../services/role-api.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationTypeReference} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-role-information',
  templateUrl: './role-information.component.html'
})
export class RoleInformationComponent implements OnInit {

  @Input() public role: Role;

  @ViewChild('editRoleForm') public editRoleForm: NgForm;

  public canEditRole: boolean = false;
  public functionalAreaOptions: Array<any> = [];
  public organizationTypes: OrganizationTypeReference[];
  public nodeTypeRefs: string[];
  public editRoleInfo: boolean = false;
  public roleJson: string = '';
  public showJson: boolean = false;
  public newRole: boolean;
  public enabledSwitchLabel: string = 'Enabled';

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private roleApiService: RoleApiService,
              private organizationApiService: OrganizationApiService,
              private utilService: UtilService) {
  }

  public ngOnInit() {

    if (this.permissionService.checkElements(ElementConstants.ROLE_MANAGEMENT_EDIT_ROLE)) {
      this.canEditRole = true;
    }

    this.newRole = this.role.id === null || this.role.id === '';
    this.roleJson = JSON.stringify(this.role, null, 4);
    this.nodeTypeRefs = this.role.nodeTypeRefs.map(node => node.name);
    this.loadFunctionalAreaOptions();
    this.organizationApiService.getOrganizationTypes().subscribe(orgTypes => {
      this.organizationTypes = orgTypes;
    });
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public editRoleGeneralInfo(): void {
    this.editRoleInfo = true;
  }

  public submitRoleInfo(): void {
    if (this.editRoleForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editRoleForm));
    } else {
      this.editRoleInfo = false;
      this.roleApiService.saveRoleInformation(this.role).subscribe(role => {
        this.role = role;
        this.editRoleInfo = false;
        this.roleApiService.refreshRolesRequired = true;
        this.notificationService.successMsg('Role Information successfully updated.');
      }, error => {
        this.logger.error(`Error updating role information:${JSON.stringify(error)}`);
        this.notificationService.errorMsg('An error occurred while updating the role information.');
      });
    }
  }

  public cancelEditRoleInfo(): void {
    this.editRoleInfo = false;
  }

  private loadFunctionalAreaOptions() {
    this.roleApiService.getFunctionalAreaOptions().pipe(
      map(funcAreas => {
        const options = [];
        funcAreas.forEach(funcArea => options.push({text: funcArea.displayName, value: funcArea.option}));
        return options;
      })
    ).subscribe(areas => {
      this.functionalAreaOptions = areas;
    });
  }

  public nodeChanged(): void {
    this.role.nodeTypeRefs = this.organizationTypes.filter(nodeTypeRefs => this.nodeTypeRefs.indexOf(nodeTypeRefs.name) > -1);
  }

}
