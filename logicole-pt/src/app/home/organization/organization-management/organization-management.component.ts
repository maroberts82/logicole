import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {concat, Observable, of, Subject} from 'rxjs';
import {OrganizationService} from '../services/organization.service';
import {OrganizationApiService} from '../services/organization-api.service';
import {LcNodeTree, Organization, OrganizationTypeReference} from '@lc-app-models';
import {concatMap, filter, takeUntil, tap} from 'rxjs/operators';
import {TreeNode} from '@circlon/angular-tree-component';
import {ElementConstants, OrganizationConstants, RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {LcTreeComponent} from '../../../common-components/tree/lc-tree.component';
import {UtilService} from '../../../services/util.service';
import {Consumer} from '../../../models/consumer.model';
import {PermissionService} from '../../../services/permission.service';
import {OrganizationBusinessServicesComponent} from '../components/organization-business-services/organization-business-services.component';

@Component({
  selector: 'lc-organization-management',
  templateUrl: './organization-management.component.html'
})
export class OrganizationManagementComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(OrganizationBusinessServicesComponent, {static: false})
  public organizationBusinessServicesComponent: OrganizationBusinessServicesComponent;

  @ViewChild('orgForm') private orgForm: NgForm;

  @ViewChild('orgTreeComponent') public orgTreeComponent: LcTreeComponent<Organization>;

  @Input() public isInnerCard: boolean = false;
  @Input() public showSelect: boolean = false;
  @Input() public showRefresh: boolean = true;
  @Input() public showDetail: boolean = true;
  @Input() public selectionTitle: string;
  @Input() public showCheckboxes: boolean = false;
  @Input() public showOnlyOrgsHereAndBelow: boolean = false;
  @Input() public preSelectionIds: string[];
  @Input() public viewOnly: boolean;

  @Output() public cancelEvent: EventEmitter<any> = new EventEmitter();
  @Output() public orgIdSelectedEmitter: EventEmitter<string> = new EventEmitter();

  @ViewChild('treeComponent')
  public treeComponent: LcTreeComponent<any>;

  public nodeChildrenLoading: boolean = false;
  public nodeDetailCache = {};
  public isTreeLoading: boolean = false;
  public loadingOrgTypes: boolean = false;
  public organizationTypes: OrganizationTypeReference[];
  public showExpandCollapse: boolean = false;
  public isCreateOrganization: boolean = false;
  public newOrganization: Organization;
  public isCreateButtonDisabled: boolean = false;
  public isRemoveButtonDisabled: boolean = false;
  public itemSelected: LcNodeTree<Organization>;
  public orgFoundId: string;
  public initialOrganizationFormValues: any = {};
  public resetToOriginalServices: boolean = false;
  public configurationButtonView: string = ElementConstants.ORGANIZATION_SERVICES;
  public isRootOrUserOrganization: boolean;
  public displayAssignBusinessServiceDefinitions: boolean;
  public headerClass = 'bg-gradient-secondary text-white';

  public get hasOrganizationTypeSelections(): boolean {
    return this.organizationTypes != null && this.organizationTypes.length > 1;
  }

  constructor(private logger: LoggerService,
              public loginService: LoginService,
              public simpleTreeService: DmlesSimpleTreeService<Organization>,
              public organizationService: OrganizationService,
              public organizationApiService: OrganizationApiService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
    this.simpleTreeService.childrenCB = this.getTreeData.bind(this);
    this.simpleTreeService.onExpandedCB = this.onItemExpanded.bind(this);
    this.simpleTreeService.onSelectedCB = this.onItemSelected.bind(this);
    this.simpleTreeService.onGetChildrenCB = this.onGetChildren.bind(this);

    this.simpleTreeService.nodeClicked
      .pipe(takeUntil(this.destroy$))
      .subscribe(value => {
        if (value) {
          this.onItemSelected(value);
        }
      });
  }

  public ngOnInit() {
    if (this.isInnerCard) {
      this.headerClass = '';
    }

    this.organizationService.currentUserOrganizationId = this.loginService.getCurrentUserProfileNodeRefId();
    this.simpleTreeService.viewOnly = !(this.navigationService.isCurrentState(RouteConstants.ORGANIZATION_MANAGEMENT.name));
    this.organizationService.viewOnlyTree = this.simpleTreeService.viewOnly;
    this.viewOnly = this.simpleTreeService.viewOnly;
    if (!this.viewOnly) {
      this.simpleTreeService.showCreate = true;
      this.simpleTreeService.showRefresh = true;
      this.simpleTreeService.showRefreshCache = true;
      this.simpleTreeService.showRemove = true;
      this.simpleTreeService.showReSync = true;
      this.simpleTreeService.showReSyncChildren = true;
    }
    this.simpleTreeService.setCurrentNodeId(this.organizationService.currentUserOrganizationId);
    this.simpleTreeService.showSelectButton = this.showSelect;
    this.displayAssignBusinessServiceDefinitions = this.permissionService.checkElements(ElementConstants.ORGANIZATION_ASSIGN_BUSINESS_SERVICE_DEFINITIONS);

    this.tableSetup(this.organizationService.currentUserOrganizationId, true, false)
      .pipe(
        concatMap(_ => this.simpleTreeService.itemsSelected)
      )
      .subscribe(_ => this.onCancelClicked());
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadOrgTypes(): Observable<OrganizationTypeReference[]> {
    const parentId = this.isCreateOrganization ? this.organizationService.getSelectedOrganization().id :
      this.organizationService.getSelectedOrganization().parentId;
    this.loadingOrgTypes = true;
    return this.organizationApiService.getAllowedChildOrgTypes(parentId)
      .pipe(
        tap(orgTypes => {
          this.organizationTypes = orgTypes;
          this.loadingOrgTypes = false;
        }, error => {
          this.loadingOrgTypes = false;
          this.notificationService.errorMsg(`The list of allowable organization types could not be loaded: ${JSON.stringify(error)}`);
        }),
        takeUntil(this.destroy$)
      );
  }

  private tableSetup(id: string, orgTreeLoading: boolean, includeSiblings: boolean): Observable<LcNodeTree<Organization>> {
    this.organizationService.currentUserOrganizationId = id;
    const organizationDefault$ = this.setCurrentOrganizationToDefault(id);
    const showOrgs$ = this.showOnlyOrgsHereAndBelow
      ? concat(organizationDefault$, this.getTreeDataHereAndBelow(orgTreeLoading))
      : concat(organizationDefault$, this.getTreeData(orgTreeLoading, includeSiblings));

    showOrgs$
      .pipe(
        filter(node => !!(node && node.data)),
      );
    return showOrgs$
      .pipe(takeUntil(this.destroy$));
  }


  private getTreeData(orgTreeLoading?: boolean, includeSiblings?: boolean): Observable<LcNodeTree<Organization>> {
    this.isTreeLoading = true;

    return this.organizationService.getOrganizationAncestryTreeById(this.organizationService.currentUserOrganizationId, includeSiblings)
      .pipe(
        tap(
          data => {
            this.simpleTreeService.addTreeData(data, orgTreeLoading);
            this.loadOrganizationDetails(this.organizationService.currentUserOrganizationId, true);
            this.orgTreeComponent.expandAll();
            this.simpleTreeService.setDataLoaded(this.simpleTreeService.treeData);
            this.isTreeLoading = false;
          }
        ));
  }

  private getTreeDataHereAndBelow(orgTreeLoading: boolean): Observable<LcNodeTree<Organization>> {
    this.isTreeLoading = true;

    return this.organizationService.getOrganizationTreeById(this.organizationService.currentUserOrganizationId)
      .pipe(
        tap(
          data => {
            this.simpleTreeService.treeData = [];
            this.simpleTreeService.addTreeData(data, orgTreeLoading);
            if (this.organizationService.currentUserOrganizationId !== undefined) {
              this.loadOrganizationDetails(this.organizationService.currentUserOrganizationId, true);
              this.orgTreeComponent.expandAll();
            }
            this.isTreeLoading = false;
            this.simpleTreeService.setDataLoaded(this.simpleTreeService.treeData);
          },
          error => {
            this.logger.error(`Error retrieving tree: ${JSON.stringify(error)}`);
          }
        )
      );
  }


  public loadOrganizationDetails(id: string, setSelected: boolean) {
    if (this.nodeDetailCache[id] !== undefined) {
      const nodeDetail = this.nodeDetailCache[id];
      if (setSelected) {
        this.organizationService.setSelectedOrganization(nodeDetail);
      }
    } else {
      this.organizationService.getOrganizationDetails(id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(
          data => {
            const orgDetail = new Organization(data);
            if (setSelected) {
              this.organizationService.setSelectedOrganization(orgDetail);
              this.enableDisableTreeButtonControls(orgDetail);
            }
            this.nodeDetailCache[orgDetail.id] = orgDetail;
          },
          error => {
            this.logger.error(`Error retrieving tree node: ${error}`);
          }
        );
    }
    const rootOrDevNodeUser: boolean = this.loginService.getCurrentUserProfileNodeRefName() === OrganizationConstants.LOGICOLE ||
      this.loginService.getCurrentUserProfileNodeRefName() === OrganizationConstants.DEV;
    this.isRootOrUserOrganization = (rootOrDevNodeUser || this.organizationService.currentUserOrganizationId === id);

  }

  public goToInfoEditMode() {
    this.organizationService.isInfoSectionEditable = true;
    this.organizationService.isStandardCodeSectionEditable = true;
    this.loadOrgTypes();
    if (this.organizationBusinessServicesComponent) {
      this.organizationBusinessServicesComponent.loadData();
    }
  }

  public saveInfoSectionEdit() {
    this.organizationService.isInfoSectionEditable = false;
    this.organizationService.isStandardCodeSectionEditable = false;
    this.organizationService.saveOrganization(this.organizationService.getSelectedOrganization())
      .pipe(takeUntil(this.destroy$))
      .subscribe((org) => {
        this.onRefresh(org.id, true);
      });

  }

  public cancelInfoSectionEdit() {
    if (this.organizationBusinessServicesComponent) {
      this.organizationBusinessServicesComponent.onCancel();
    }
    this.organizationService.isInfoSectionEditable = false;
    this.organizationService.isStandardCodeSectionEditable = false;
    this.loadOrganizationDetails(this.organizationService.getSelectedOrganization().id, true);
    this.resetToOriginalServices = true;
  }

  public onItemSelected(row: LcNodeTree<Organization>): void {
    this.nodeChildrenLoading = true;
    this.cancelInfoSectionEdit();
    if (row && row.data) {
      this.emmitOrgIdSelected(row.data.id);
      this.loadOrganizationDetails(row.data.id, true);
      this.enableDisableTreeButtonControls(row.data);
      this.itemSelected = row;
    }
    this.isCreateOrganization = false;
  }

  private enableDisableTreeButtonControls(organization: Organization) {
    if (organization) {
      switch (organization.organizationTypeRef.name) {
        // If the Organization is at the DEV level, disable Create & Remove buttons
        case OrganizationConstants.DEV:
          this.isCreateButtonDisabled = true;
          this.isRemoveButtonDisabled = true;
          break;
        // If the Organization is at the ROOT level, disable Remove button
        case OrganizationConstants.ROOT:
          this.isCreateButtonDisabled = false;
          this.isRemoveButtonDisabled = true;
          break;
        default:
          this.isCreateButtonDisabled = false;
          this.isRemoveButtonDisabled = false;
      }
    }
  }

  public onItemExpanded(row: LcNodeTree<Organization>) {
    this.nodeChildrenLoading = true;
    if (row != null) {
      this.loadOrganizationDetails(row.data.id, false);
    }
    this.organizationService.isStandardCodeSectionEditable = false;
  }

  public onRefresh(id?: string, showSiblings?: boolean, cache: boolean = false): void {
    const onTreeLoad = true;
    const refreshOrganizationTree$ = (cache) ? this.organizationApiService.refreshOrganizationTree() : of(true);
    refreshOrganizationTree$
      .pipe(
        tap(_ => {
          this.nodeDetailCache = {};
          this.simpleTreeService.treeFilter = null;

          if (!id) {
            id = this.loginService.getCurrentUserProfileNodeRefId();
          }
          this.organizationService.isInfoSectionEditable = false;
          this.isCreateOrganization = false;
        }),
        concatMap(_ => this.tableSetup(id, onTreeLoad, showSiblings)),
        takeUntil(this.destroy$)
      )
      .subscribe(_ => this.notificationService.successMsg('Organization Tree Refreshed'));
  }

  public onGetChildren(node: TreeNode): any {
    return this.organizationService.getOrganizationTreeChildren(node);
  }

  public createOrganization(): void {
    this.newOrganization = new Organization({id: null});
    this.isCreateOrganization = true;
    this.loadOrgTypes();
  }

  public deleteOrganization() {
    const parentId: string = this.organizationService.getSelectedOrganization().parentId;
    this.organizationService.removeOrganization(this.organizationService.getSelectedOrganization())
      .pipe(takeUntil(this.destroy$))
      .subscribe((_) => {
        this.onRefresh(parentId, true);
      });
  }

  private setCurrentOrganizationToDefault(id?: string): Observable<LcNodeTree<Organization>> {
    let newId: string = this.organizationService.currentUserOrganizationId;
    if (id) {
      newId = id;
    }

    return this.organizationService.getOrganizationDetails(newId)
      .pipe(
        tap((data) => {
          this.simpleTreeService.setCurrentNodeId(this.organizationService.currentUserOrganizationId);
          this.simpleTreeService.setCurrentNodeTree(data);
        })
      );
  }

  public onOrgFound($event: string) {
    if ($event) {
      this.logger.info(`Parent Component - onOrgFound: ${$event}`);
      this.nodeDetailCache = {};
      this.simpleTreeService.treeFilter = null;
      this.orgFoundId = $event;
      this.tableSetup($event, false, false)
        .subscribe();
    }
  }

  private emmitOrgIdSelected(id: string) {
    this.orgIdSelectedEmitter.emit(id);
  }

  public onCancelClicked() {
    this.cancelEvent.emit('hide org tree');
  }

  public onReSyncClicked() {
    this.organizationService.reSyncOrganizationTree();
  }

  public onChildrenReSyncClicked() {
    this.organizationService.reSyncOrganizationChildren();
  }

  public cancelCreateOrganization() {
    this.isCreateOrganization = false;
  }

  public saveCreateOrganization() {
    if (this.orgForm.valid) {
      this.isCreateOrganization = false;

      const selectedOrganization = this.organizationService.getSelectedOrganization();
      this.newOrganization.parentId = selectedOrganization.id;
      this.newOrganization.milServiceId = selectedOrganization.milServiceId;

      this.organizationApiService.createNewOrganization(this.newOrganization)
        .pipe(takeUntil(this.destroy$))
        .subscribe((savedOrg) => {
          this.onRefresh(savedOrg.id, true);
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.orgForm));
      return false;
    }
  }


  public goToAddConsumer() {
    this.organizationService.selectedConsumer = new Consumer();
    this.navigationService.navigateToState(RouteConstants.ORGANIZATION_CONSUMER_ADD_UPDATE);
  }

  public goToConfiguration() {
    this.navigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES);
  }


}

