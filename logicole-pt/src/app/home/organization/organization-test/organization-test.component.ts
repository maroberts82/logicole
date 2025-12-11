import {Component, OnInit, ViewChild} from '@angular/core';
import {OrganizationManagementComponent} from '../organization-management/organization-management.component';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService} from '@lc-services/*';
import {OrganizationService} from '../services/organization.service';
import {LcNodeTree, Organization, RoleRef} from '@lc-app-models';
import {TestService} from './test-service';
import {HDataType} from '../../../models/hdatatype.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {OrganizationHierDataService} from '../services/organization-hier-data-service';
import {RoleApiService} from '../../../services/role-api.service';
import {HierData} from '../../../models/hier-data.model';
import {DmlesSimpleTreeService} from '@lc-common-components';

@Component({
  selector: 'lc-organization-test',
  templateUrl: './organization-test.component.html'
})
export class OrganizationTestComponent implements OnInit {

  public destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public orgData: string;
  public userOrgId: Array<string> = [];
  public consumerService: TestService;
  public organization: Organization;
  public organization2: Organization;
  public hDataTypeList: Array<HDataType> = [];
  public selectedHDataType: HDataType;
  public roleRefList: Array<RoleRef> = [];
  public selectedRoleRefList: Array<RoleRef> = [];
  public savedHierData: HierData;
  public hierDataJson: string;

  @ViewChild('organizationTreeComponent1')
  public organizationTreeComponent1: OrganizationManagementComponent;

  @ViewChild('organizationTreeComponent2')
  public organizationTreeComponent2: OrganizationManagementComponent;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              public organizationService: OrganizationService,
              private organizationHierDataService: OrganizationHierDataService,
              private roleService: RoleApiService,
              private simpleTreeService: DmlesSimpleTreeService<Organization>
  ) {
  }

  public ngOnInit(): void {
    this.userOrgId.push(this.loginService.getCurrentUserProfileNodeRefId());
    this.loadHDataTypes();
    this.loadAllRoleRefs();
    this.setupSimpleTree();
  }

  public submitData() {
    this.isLoading = true;
    if (this.organizationService.selectedOrganization == null) {
      this.notificationService.errorMsg('An organization selection is required.');
    } else {
      this.submitAndGetOrgData();
    }
  }

  private submitAndGetOrgData() {
    this.loadResults(this.organizationService.selectedOrganization);
  }

  private loadResults(result: Organization) {
    this.orgData = JSON.stringify(result, null, 4);
    if (this.orgData === null || this.orgData === '') {
      this.orgData = 'No organization / provider data found';
    }
  }

  private setupSimpleTree(): void {
    this.simpleTreeService.setCurrentNodeId(null);
    this.simpleTreeService.nodeClicked
      .pipe(takeUntil(this.destroy$))
      .subscribe(org => {
        this.onNodeClicked(org);
      });
  }

  public setSelectedOrganizationConsumers(value: Organization) {
    this.organization = value;
  }

  public setHierData() {
    this.savedHierData = null;
    this.organizationHierDataService.setHierDataRoleRefs(this.organizationService.selectedOrganization.id,
      this.selectedHDataType, this.selectedRoleRefList)
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe((_) => {
        this.notificationService.successMsg('Hier data saved');
        this.getOrganizationHData(this.organizationService.selectedOrganization.id, this.selectedHDataType);
      });
  }

  private getOrganizationHData(nodeId: string, hDataType: HDataType) {
    this.organizationHierDataService.getHierData(nodeId, hDataType)
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe((hdata) => {
          this.savedHierData = hdata;
          this.hierDataJson = JSON.stringify(this.savedHierData, null, 4);
      });
  }



  private loadHDataTypes(): void {
    this.isLoading = true;
    this.organizationHierDataService.getHDataTypes()
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe(hDataTypes => {
        this.hDataTypeList = hDataTypes.filter((h:HDataType) => h.value == 'ACCESS');
        this.isLoading = false;
      });
  }

  private loadAllRoleRefs(): void {
    this.isLoading = true;
    this.roleService.getAllRoleRefs()
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe(roleRefs => {
        this.roleRefList = roleRefs;
        this.isLoading = false;
      });
  }

  private onNodeClicked(row: LcNodeTree<Organization>): void {

    const rowData = row;
    this.organization2 = rowData.data;
    if (this.selectedHDataType) {
      this.getOrganizationHData(this.organization2.id, this.selectedHDataType);
    }

  }
}
