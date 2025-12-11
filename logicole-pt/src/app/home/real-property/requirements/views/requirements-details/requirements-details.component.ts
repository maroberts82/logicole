import {Component, OnDestroy, OnInit, Renderer2, ViewChild} from '@angular/core';
import {RequirementsService} from '../../../services/requirements.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityService} from '../../../services/facility.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Observable, of, ReplaySubject, Subject} from 'rxjs';
import {concatMap, finalize, flatMap, switchMap, take, takeUntil, tap} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {Requirement} from '../../models/requirement.model';
import {NotificationService} from '@lc-services/*';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {PackageTotals, RequirementBase} from '../common/requirement.base';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {ProjectSummary} from '../../../project/models/project-summary.model';
import {ProjectService} from '../../../services/project.service';
import {WorkOrdersService} from '../../../../work-orders/services/work-orders.service';
import {LocationHierarchy} from '../../../common/real-property.base';
import {Transition} from '@uirouter/core';
import {FacilityContainer, LocationHierarchyContainer} from '../../../models/location-hierarchy.container';
import {RequirementsHeaderComponent} from '../requirements-header/requirements-header.component';
import {PermissionService} from '../../../../../services/permission.service';
import {RequirementAdditionalDetailsComponent} from '../../components/requirement-additional-details/requirement-additional-details.component';
import {RequirementSpaceComponent} from '../../components/requirement-space/requirement-space.component';
import {RequirementEquipmentComponent} from '../../components/requirement-equipment/requirement-equipment.component';
import {ButtonTypeEnum, LcMessageBox2Component, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ReviewStatus} from '../../constants/review-status';
import {RequirementSectionsComponent} from '../../components/requirement-sections/requirement-sections.component';
import {RequirementAnalysisComponent} from '../../components/requirement-analysis/requirement-analysis.component';
import {RequirementEstimateComponent} from '../../components/requirement-estimate/requirement-estimate.component';
import {SiteRef} from '../../../models/site-ref.model';
import {RequirementWorkflowComponent} from '../../components/requirement-workflow/requirement-workflow.component';
import {RequirementsTabs, Tab, TabGroups, TabManagerService} from '../../../../../services/tab-manager.service';
import {WorkflowStepName} from '../../../../work-orders/constants/workflow-step-name.enum';
import {WorkflowState} from '../../../../../common-components/lc-workflow/models/workflow-state.model';
import {FacilityRef} from '../../../models/facility-ref.model';
import {FacilityTypeRef} from '../../../models/facility-type-ref.model';
import {RequirementTypeRef} from '../../models/requirement-type-ref.model';
import {RequirementCodeRef} from '../../models/requirement-code-ref.model';
import {RequirementPackage} from '../../models/requirement-package.model';
import {WindowService} from '../../../../../services/window.service';

@Component({
  selector: 'lc-requirements-details',
  templateUrl: './requirements-details.component.html',
})
export class RequirementsDetailsComponent extends RequirementBase implements OnInit, OnDestroy {
  @ViewChild('requirementHeaderDetails') public requirementHeaderDetails: RequirementsHeaderComponent;
  @ViewChild('confirmActiveChangeYesNoBox') public confirmActiveChangeYesNoBox: LcMessageBox2Component;
  @ViewChild('requirementAdditionalDetailsComponent') public requirementAdditionalDetailsComponent: RequirementAdditionalDetailsComponent;
  @ViewChild('requirementSpaceComponent') public requirementSpaceComponent: RequirementSpaceComponent;
  @ViewChild('requirementEquipmentComponent') public requirementEquipmentComponent: RequirementEquipmentComponent;
  @ViewChild('requirementSectionsComponent') public requirementSectionsComponent: RequirementSectionsComponent;
  @ViewChild('requirementAnalysisComponent') public requirementAnalysisComponent: RequirementAnalysisComponent;
  @ViewChild('requirementEstimateComponent') public requirementEstimateComponent: RequirementEstimateComponent;
  @ViewChild('requirementWorkflowComponent') public requirementWorkflowComponent: RequirementWorkflowComponent;
  @ViewChild('updateAffectsWorkOrderConfirmationMsgBox', {static: true}) public promptForConfirmUpdateThatAffectsWorkOrderMsgBox: LcMessageBox2Component;
  @ViewChild('confirmRequirementDeleteBox', {static: true}) public confirmRequirementDeleteBox: LcMessageBox2Component;
  @ViewChild('requirementDeleteDeniedBox', {static: true}) public requirementDeleteDeniedBox: LcMessageBox2Component;
  @ViewChild('submitReviewMessageBox', {static: true}) public submitReviewMessageBox: LcMessageBoxComponent;

  public promptForConfirmUpdateThatAffectsWorkOrderMsgBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons'
  };

  public confirmActiveChangeYesNoBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };

  public submitReviewMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };

  public requirementDeleteDeniedBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };
  public confirmRequirementDeleteBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'small',
    allowBackdropClickToClose: false
  };
  public noDeleteWorkflow: boolean = false;
  public noDeleteProject: boolean = false;
  public noDeleteWorkOrder: boolean = false;
  public noDeletePackage: boolean = false;
  private updateThatAffectsWorkOrderType: string;

  public editingHeader: boolean = false;
  public loadingLocationHierarchy: boolean = false;
  public packageRequirement: Requirement = new Requirement();
  public packageTotals: PackageTotals = this.getPackageTotals();
  public packageListRequirements$: Subject<RequirementPackage[]>;
  public isPackage: boolean = true;
  public canViewProject: boolean = false;
  public canViewWorkOrder: boolean = false;
  public canEditActive: boolean = true;
  public isRecordActive: boolean = false;
  public isEditable: boolean = true;
  public hasInterimFacilityNumber: boolean = false;
  public locationHierarchies: LocationHierarchy[] = [];
  public locationHierarchy$: ReplaySubject<LocationHierarchy> = new ReplaySubject<LocationHierarchy>();
  public displayCreateProjectButton: boolean;
  public displayCreateWorkOrderButton: boolean;
  public displayAddLikeButton: boolean;
  public disabledGenerateFormsButton: boolean = true;
  public locationHierarchyContainer: LocationHierarchyContainer;
  public allowHeaderEdit: boolean = false;
  public tabId: string = RequirementsTabs.detailsTab.id;
  public packageDeleteElement: String = ElementConstants.REAL_PROPERTY_REQUIREMENT_PACKAGE_DELETE;
  public requirementDeleteElement: String = ElementConstants.REAL_PROPERTY_REQUIREMENT_DELETE;
  public generateFormElement: String = ElementConstants.REAL_PROPERTY_REQUIREMENT_GENERATE_DD_FORM;

  public reviewSelectedOption: string;
  public reviewSubmitComment: string;
  public reviewOptions: Array<String> = [];
  private transitionParams: any;

  public requirement: Requirement;
  public toEditRequirement: Requirement;
  public WorkflowStepName = WorkflowStepName;
  public workflowItem: Requirement;

  public createRequirementElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_CREATE;
  public convertToProjectElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_CONVERT_TO_PROJECT;
  public convertToWorkOrderElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_CONVERT_TO_WORK_ORDER;
  public updateRequirementHeaderElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_HEADER_UPDATE;

  private pageChanged$: Subject<number> = new Subject<number>();

  // const used in template
  public RequirementsTabs = RequirementsTabs;

  constructor(public requirementsService: RequirementsService,
              private navigationService: StateNavigationService,
              private requirementsApiService: RequirementsApiService,
              public installationSiteService: InstallationSiteService,
              public installationSiteApiService: InstallationSiteApiService,
              public facilityApiService: FacilityApiService,
              public facilityService: FacilityService,
              public utilService: UtilService,
              public notificationService: NotificationService,
              public sidePanelService: SidePanelService,
              private projectService: ProjectService,
              private workOrdersService: WorkOrdersService,
              private transition: Transition,
              public locationHierarchyService: LocationHierarchyService,
              private permissionService: PermissionService,
              private tabManagerService: TabManagerService,
              private windowService: WindowService,
              private renderer: Renderer2) {
    super(requirementsService, utilService, notificationService, facilityService, facilityApiService, installationSiteService, installationSiteApiService, locationHierarchyService);
    this.requirementsService.editingAnyComponent = false;
    this.requirementsService.editingAnalysisTitle = '';
  }

  public ngOnInit() {
    this.canEditActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_STATUS_EDIT);
    this.canViewProject = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
    this.canViewWorkOrder = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
    this.transitionParams = this.transition.params();
    if (this.transitionParams && this.transitionParams.id) {
      this.loadRequirement(this.transitionParams.id);
    } else {
      this.loadDetails();
    }

    this.requirementsService.currentRequirementChanged$
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe((requirement) => {
        this.setRequirement(requirement);
        this.isEditable = this.setIsEditable(this.requirement, this.isEditable);
      });

    if (this.requirementsService.requirementSelections.length > 1) {
      this.pageChanged();
    }
  }

  private setIsEditable(requirement: Requirement, editable: boolean): boolean {
    if (requirement && requirement.workflowState && requirement.workflowState.currentStep
      && (requirement.workflowState.currentStep.name === WorkflowStepName.CLOSED || requirement.workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow)) {
      return false;
    }
    return editable;
  }

  private loadRequirement(id: string): void {
    this.requirementsService.getRequirementById(id)
      .pipe(
      takeUntil(this.destroy$)
    ).subscribe(requirement => {
      this.requirement = new Requirement(requirement);
      this.loadDetails();
    });
  }

  private loadDetails() {
    // This occurs when creating a new Requirement
    if (!this.requirement && this.transitionParams.requirement) {
      this.requirement = new Requirement(this.transitionParams.requirement);
    }
    this.isEditable = this.setIsEditable(this.requirement, this.isEditable);
    const tabGroup = this.tabManagerService.getTabGroup(TabGroups.RP_REQUIREMENTS);
    if (tabGroup && tabGroup.selectedTab) {
      this.tabId = tabGroup.selectedTab.id;
    }

    this.isPackage = (this.requirement && this.requirement.isPackageInd);
    this.isRecordActive = (this.requirement && this.requirement.isRecordActive);
    if (this.isPackage) {
      this.packageListRequirements$ = new Subject<RequirementPackage[]>();
      this.packageListRequirements$
        .pipe(
          concatMap(requirementPackageList => this.getRequirementsList(requirementPackageList.map(item => new RequirementPackage({
            ...item,
            workflowCurrentStepName: '',
            workflowPreviousActionName: ''
          })))),
          concatMap(requirements => of(this.getPackageTotals(requirements))),
          tap(packageTotals => this.packageTotals = packageTotals),
          concatMap(packageTotals => this.loadLHForAssociatedFacilityRefs())
        ).subscribe(_ => {
          this.setWorkflowItem(this.requirement);
          this.showCreateButtons();
        });

      if (this.requirement && this.requirement.facilityRef) {
        this.locationHierarchyService.loadLocationHierarchy(this.requirement.facilityRef.id)
          .pipe(
            concatMap(_ => this.getFacilitySummaryFromMeasurement()),
            tap(facilitySummary => this.facilitySummary = facilitySummary),
            concatMap(_ => this.requirementsService.getRequirementPackagesByPackageId(this.requirement.id)),
            take(1),
          )
          .subscribe(requirementReferences => {
            this.packageListRequirements$.next(requirementReferences);
          });
      } else if (this.requirement && this.requirement.siteRef) {
        this.locationHierarchyService.loadLocationHierarchyForSite(this.requirement.siteRef.id)
          .pipe(
            concatMap(_ => this.requirementsService.getRequirementPackagesByPackageId(this.requirement.id)),
            take(1),
          )
          .subscribe(requirementReferences => {
            this.packageListRequirements$.next(requirementReferences);
          });
      }
    } else {
      if (this.requirement && this.requirement.facilityRef && !this.utilService.isNullOrEmpty(this.requirement.facilityRef.id)) {
        const selectedFacility$ = (requirement) => {
          return this.locationHierarchyService.loadLocationHierarchy(requirement.facilityRef.id)
            .pipe(
              tap(locationHierarchy => {
                this.resetLocationHierarchies();
                this.addToLocationHierarchy(locationHierarchy);
              }),
              concatMap(locationHierarchy => this.getFacilitySummaryFromMeasurement()),
              tap(facilitySummary => this.facilitySummary = facilitySummary),
              concatMap(facilitySummary => this.requirementsService.getRequirementById(requirement.id)),
              tap(requirement => this.requirementsService.associatedFacilityRefs = [requirement.facilityRef])
            );
        };

        const selectedFacilityWithPackageRef$ = (requirement) => {
          return selectedFacility$(requirement)
            .pipe(
              concatMap(requirement => this.requirementsService.getRequirementById(requirement.packageRefId)),
              tap(requirement => this.packageRequirement = new Requirement(requirement)),
            );
        };

        const requirement$ = (this.requirement.packageRefId) ? selectedFacilityWithPackageRef$(this.requirement) : selectedFacility$(this.requirement);
        requirement$
          .pipe(take(1))
          .subscribe(requirement => {
            this.setWorkflowItem(new Requirement(requirement));
            this.requirementsService.readonlySelectedRequirement = this.isInClosedWorkflowStep();
            this.showCreateButtons();
          });
      } else if (this.requirement && !this.utilService.isNullOrEmpty(this.requirement.siteRef)) {
        this.locationHierarchyService.loadLocationHierarchyForSite(this.requirement.siteRef.id)
          .pipe(
            concatMap(_ => this.requirementsService.getRequirementById(this.requirement.id)),
            take(1),
          )
          .subscribe(requirement => {
            this.facilityService.selectedFacility = null;
            this.requirement = new Requirement(requirement);
            this.setWorkflowItem(this.requirement);
            this.requirementsService.readonlySelectedRequirement = this.isInClosedWorkflowStep();
            if (this.requirement.interimFacilityNumber) {
              this.hasInterimFacilityNumber = true;
            }
            this.showCreateButtons();
          });
      }
      this.disabledGenerateFormsButton = false;
    }
  }

  private loadLHForAssociatedFacilityRefs(): Observable<LocationHierarchy> {
    return this.requirementsService.getAssociatedFacilityRefs(this.requirement)
      .pipe(
        tap(_ => this.resetLocationHierarchies()),
        flatMap(facilityRef => facilityRef),
        concatMap(facilityRef => this.locationHierarchyService.loadLocationHierarchy(facilityRef.id)),
        tap(locationHierarchy => this.addToLocationHierarchy(locationHierarchy)),
        finalize(() => this.disabledGenerateFormsButton = false)
      );
  }

  private showCreateButtons() {
    this.displayCreateProjectButton = false;
    this.displayCreateWorkOrderButton = false;
    this.displayAddLikeButton = true;

    // TODO requirementsService.editingAnyComponent & requirementsService.readonlySelectedRequirement needs to be removed from the service, these should be passed in as
    //  @Inputs to the children components
    if (this.isInApprovedWorkflowStep()) {
      if (!this.requirement.packageRefId) {
        this.displayCreateProjectButton = true;
        this.displayCreateWorkOrderButton = true;
      }
    }

    if (this.requirementsService.editingAnyComponent ||
      this.editingHeader ||
      this.requirement.isPackageInd ||
      this.isInClosedWorkflowStep()) {
      this.displayAddLikeButton = false;
    }
  }

  private isInApprovedWorkflowStep(): boolean {
    const workflowState = this.requirement.workflowState;
    if ( !this.utilService.isNullOrEmpty(workflowState) && !this.utilService.isNullOrEmpty(workflowState.currentStep)) {
      if (WorkflowStepName.APPROVED === this.requirement.workflowState.currentStep.name ) {
        return true;
      }
    }
    return false;
  }

  public cancelRequirementEdit(): void {
    this.setEditing(false);
  }

  public editRequirement() {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing(true);
    this.locationHierarchyContainer = this.updateLocationHierarchyContainer(this.toEditRequirement, this.locationHierarchies);
    this.allowHeaderEdit = this.isHeaderEditable();
  }

  public setEditing(value: boolean) {
    this.editingHeader = value;
    this.requirementsService.editingAnyComponent = value;
  }

  public goBack() {
    this.navigationService.back();
  }

  public onTabClicked(tab?: Tab) {
    if (tab) {
      this.tabManagerService.setSelectedTab(TabGroups.RP_REQUIREMENTS, tab.id);
      setTimeout(() => {
        this.renderer.selectRootElement('#' + tab.paneName, true).focus();
        this.windowService.scrollToTop();
      }, 100);
      this.tabId = tab.id;
    }
  }

  public goToPackageDetails() {
    this.setRequirement(this.packageRequirement);

    // Reset package after setting it as a main requirement
    this.packageRequirement = new Requirement();
    this.loadDetails();
  }

  public goToProjectDetails() {
    const projectSummary = new ProjectSummary();
    projectSummary.id = this.requirement.projectRef.id;
    projectSummary.projectNumber = this.requirement.projectRef.projectNumber;
    this.projectService.goToProject(projectSummary);
  }

  public goToWorkOrderDetails() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: this.requirement.workOrderRef.id}, true);
  }

  public promptForConfirmUpdateThatAffectsWorkOrder(updateType: string): void {
    this.updateThatAffectsWorkOrderType = updateType;
    this.promptForConfirmUpdateThatAffectsWorkOrderMsgBox.showDialog();
  }

  // TODO:  FIX: Should never call methods on children components directly, we need to communicate from Parent -> Child via Inputs and Child -> Parent as Output events
  public confirmUpdateThatAffectsWorkOrder(buttonType: ButtonTypeEnum): void {
    switch (this.updateThatAffectsWorkOrderType) {
      case 'saveRequirement': {
        this.saveRequirement(buttonType);
        break;
      }
      case 'saveRequirementClassification': {
        this.requirementAdditionalDetailsComponent.saveRequirementClassification(buttonType);
        break;
      }
      case 'saveRequirementDescription': {
        this.requirementAdditionalDetailsComponent.saveRequirementDescription(buttonType);
        break;
      }
      case 'saveRequirementJustification': {
        this.requirementAdditionalDetailsComponent.saveRequirementJustification(buttonType);
        break;
      }
      case 'saveRequirementProgram': {
        this.requirementAdditionalDetailsComponent.saveRequirementProgram(buttonType);
        break;
      }
      case 'saveRequirementRequest': {
        this.requirementAdditionalDetailsComponent.saveRequirementRequest(buttonType);
        break;
      }
      case 'saveRequirementArea': {
        this.requirementAdditionalDetailsComponent.saveRequirementArea(buttonType);
        break;
      }
      case 'saveRequirementAudit': {
        this.requirementAdditionalDetailsComponent.saveRequirementAudit(buttonType);
        break;
      }
      case 'saveRequirementAdditional': {
        this.requirementAdditionalDetailsComponent.saveRequirementAdditional(buttonType);
        break;
      }
      case 'saveRequirementCustomFieldValues': {
        this.requirementAdditionalDetailsComponent.saveRequirementCustomFieldValues(buttonType);
        break;
      }
      case 'saveRooms': {
        this.requirementSpaceComponent.saveRooms(buttonType);
        break;
      }
      case 'saveZones': {
        this.requirementSpaceComponent.saveZones(buttonType);
        break;
      }
      case 'saveRequirementEquipment': {
        this.requirementEquipmentComponent.saveAssets(buttonType);
        break;
      }
      case 'saveSections': {
        this.requirementSectionsComponent.saveSections(buttonType);
        break;
      }
      case 'saveImpactNotProvided': {
        this.requirementAnalysisComponent.saveRequirementImpactNotProvided(buttonType);
        break;
      }
      case 'saveCurrentSituation': {
        this.requirementAnalysisComponent.saveRequirementCurrentSituation(buttonType);
        break;
      }
      case 'saveEconomicAnalysis': {
        this.requirementAnalysisComponent.saveRequirementEconomicAnalysis(buttonType);
        break;
      }
      case 'saveRequirementExplanation': {
        this.requirementAnalysisComponent.saveRequirementExplanation(buttonType);
        break;
      }
      case 'saveHazmatInfo': {
        this.requirementAnalysisComponent.saveRequirementHazmatInfo(buttonType);
        break;
      }
      case 'saveProjectExplanation': {
        this.requirementAnalysisComponent.saveRequirementProjectExplanation(buttonType);
        break;
      }
      case 'savePhasingSummary': {
        this.requirementAnalysisComponent.saveRequirementPhasingSummary(buttonType);
        break;
      }
      case 'saveOtherProposedProjects': {
        this.requirementAnalysisComponent.saveRequirementOtherProposedProjects(buttonType);
        break;
      }
      case 'saveEstimateDetails': {
        this.requirementEstimateComponent.saveEstimateDetails(buttonType);
        break;
      }
      case 'saveValidation': {
        this.requirementEstimateComponent.saveValidation(buttonType);
        break;
      }
      case 'saveOverheadCost': {
        this.requirementEstimateComponent.saveOverheadCost(buttonType);
        break;
      }
    }
    this.updateThatAffectsWorkOrderType = null;
  }

  public onConfirmSaveRequirement(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.updateThatAffectsWorkOrderType = 'saveRequirement';
      this.promptForConfirmUpdateThatAffectsWorkOrderMsgBox.showDialog();
    } else {
      this.saveRequirement(ButtonTypeEnum.OK);
    }
  }

  public saveRequirement(buttonType: ButtonTypeEnum) {
    const requirement = (this.toEditRequirement) ? this.toEditRequirement : this.requirement;
    // TODO: Remove popup dependency, saving a requirement should not check if a popup submitted an OK or not
    if (ButtonTypeEnum.OK === buttonType) {
      const requirementHeaderForm = this.requirementHeaderDetails.requirementHeaderForm;
      if (requirementHeaderForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(requirementHeaderForm));
      } else {
        const facilityContainer: FacilityContainer = requirementHeaderForm.controls['locationHierarchy'].value.facility;
        if (facilityContainer && facilityContainer.facilityRef) {
          this.locationHierarchyService.loadLocationHierarchy(facilityContainer.facilityRef.id)
            .pipe(
              tap(locationHierarchy => {
                this.resetLocationHierarchies();
                this.addToLocationHierarchy(locationHierarchy);
                this.facilityService.selectedFacility = locationHierarchy.facility;
                requirement.facilityRef = facilityContainer.facilityRef;
                requirement.siteRef = new SiteRef({
                  hashValue: 0,
                  id: locationHierarchy.site.id,
                  name: locationHierarchy.site.name,
                  rpsuid: locationHierarchy.site.rpsuid
                });
              }),
              concatMap(_ => this.requirementsService.saveRequirementHeader(requirement).pipe(
                tap(requirement => {
                  this.setRequirement(requirement);
                  this.requirementsService.getAssociatedFacilityRefs(this.requirement)
                    .pipe(takeUntil(this.destroy$)).subscribe();
                }))
              ),
              takeUntil(this.destroy$),
              finalize(() => {
                this.setEditing(false);
                this.showCreateButtons();
              })
            ).subscribe();
        } else {
          requirement.facilityRef = null;
          this.facilityService.selectedFacility = null;
          this.requirementsService.saveRequirementHeader(requirement)
            .pipe(
              takeUntil(this.destroy$),
              finalize(() => {
                this.setEditing(false);
                this.showCreateButtons();
              })
            )
            .subscribe( requirement => {
              this.setRequirement(requirement);
              this.requirementsService.getAssociatedFacilityRefs(this.requirement)
                .pipe(takeUntil(this.destroy$)).subscribe();
            });
        }
      }
    } else {
      this.setEditing(false);
    }
  }

  public onCloneRequirement() {
    const clonedRequirement = new Requirement();
    clonedRequirement.siteRef = new SiteRef(this.requirement.siteRef);
    clonedRequirement.facilityRef = this.requirement.facilityRef ? new FacilityRef(this.requirement.facilityRef) : null;
    clonedRequirement.interimFacilityNumber = this.requirement.interimFacilityNumber;
    clonedRequirement.facilityTypeRef = new FacilityTypeRef(this.requirement.facilityTypeRef);
    clonedRequirement.requesterName = this.requirement.requesterName;
    clonedRequirement.requesterPhoneNumber = this.requirement.requesterPhoneNumber;
    clonedRequirement.title = this.requirement.title;
    clonedRequirement.typeRef = new RequirementTypeRef(this.requirement.typeRef);
    clonedRequirement.requirementClass = this.requirement.requirementClass;
    clonedRequirement.codeRef = new RequirementCodeRef(this.requirement.codeRef);
    clonedRequirement.priority = this.requirement.priority;
    clonedRequirement.description = this.requirement.description;
    clonedRequirement.requestDate = new Date();
    clonedRequirement.managedByNodeRef = this.requirement.managedByNodeRef;
    clonedRequirement.primarySystemRef = this.requirement.primarySystemRef;

    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT, {
      'requirement': new Requirement(clonedRequirement),
    });
  }

  public onSavedRequirementRefs($event: RequirementPackage[]) {
    this.packageListRequirements$.next($event);
  }

  public onOpenConfirmPackageDeleteBox() {
    this.requirementsService.confirmationMessage = 'Package will be deleted.  Do you wish to continue?';
    this.requirementsService.setConfirmDeletePackageBoxOpen(this.requirement, true);
  }

  public onOpenConfirmRequirementDeleteBox() {
    if (!this.utilService.isNullOrEmpty(this.requirement.getWorkflowState().currentStep)) {
      this.noDeleteWorkflow = (this.requirement.getWorkflowState().currentStep.workflowStepDefinition.position || 0) !== 0;
    } else {
      this.noDeleteWorkflow = false;
    }
    this.noDeleteProject = !this.utilService.isNullOrEmpty(this.requirement.projectRef);
    this.noDeleteWorkOrder = !this.utilService.isNullOrEmpty(this.requirement.workOrderRef);
    this.noDeletePackage = !this.utilService.isNullOrEmpty(this.requirement.packageRefId);

    if (this.noDeletePackage || this.noDeleteProject || this.noDeleteWorkflow || this.noDeleteWorkOrder) {
      this.requirementDeleteDeniedBox.showDialog();
    } else {
      this.confirmRequirementDeleteBox.showDialog();
    }
  }

  public onConfirmRequirementDeleteBox(action: ButtonTypeEnum) {
    switch (action) {
      case ButtonTypeEnum.No:
        this.confirmRequirementDeleteBox.hideDialog();
        break;
      case ButtonTypeEnum.Yes:
        this.requirementsService.deleteRequirement(this.requirement)
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => {
              this.confirmRequirementDeleteBox.hideDialog();
            })
          )
          .subscribe(result => {
            if (result) {
              this.notificationService.successMsg('Requirement ' + this.requirement.requirementNumber + ' has been deleted');
              this.requirementsService.refreshRequirementManagement$.next(true);
              this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
            } else {
              this.notificationService.errorMsg('Requirement ' + this.requirement.requirementNumber + ' could not be deleted');
            }
          }, error => {
            this.notificationService.errorMsg('Requirement ' + this.requirement.requirementNumber + ' could not be deleted');
          });
        break;
    }
  }

  public onRequirementDeleteDeniedBox() {
    this.requirementDeleteDeniedBox.hideDialog();
  }

  public createProjectFromRequirement() {
    this.requirementsService.confirmationMessage = this.requirement.isPackageInd ?
      'A new project will be created based on the current package.  Do you wish to continue?' :
      'A new project will be created based on the current requirement.  Do you wish to continue?';
    this.requirementsService.setConfirmCreateProjectBoxOpen(this.requirement, true);
  }

  public createWorkOrderFromRequirement(): void {
    if (this.requirementValidForWorkOrder()) {
      this.requirementsService.confirmationMessage = 'A new work order will be created based on the current requirement.  Do you wish to continue?';
      this.requirementsService.setConfirmCreateWorkOrderBoxOpen(this.requirement, true);
    }
  }

  private requirementValidForWorkOrder(): boolean {
    let retVal = true;
    const requirement = this.requirement;

    if (!requirement.isRecordActive) {
      this.notificationService.warningMsg('Cannot create a Work Order for a Requirement that is in an inactive status');
      retVal = false;
    } else if (requirement.workOrderRef && requirement.workOrderRef.id) {
      this.notificationService.warningMsg('A Work Order already exists for this Requirement');
      retVal = false;
    } else if (requirement.projectRef && requirement.projectRef.id) {
      this.notificationService.warningMsg(
        'Cannot create a Work Order for this Requirement because a Project has already been associated');
      retVal = false;
    } else if ((!requirement.facilityRef || !requirement.facilityRef.id) && !requirement.isPackageInd) {
      this.notificationService.warningMsg(
        'A Work Order can only be created for a Requirement if a Facility has been selected');
      retVal = false;
    } else if (this.utilService.isArrayNullOrEmpty(requirement.spaceRefList) &&
      (requirement.otherLocation === null || this.utilService.isStringNullOrEmpty(requirement.otherLocation))) {
      this.notificationService.warningMsg('When creating a Work Order, either a Room or Other Location is required');
      retVal = false;
    }
    return retVal;
  }

  public onPageChanged(index: number): void {
    this.pageChanged$.next(index);
  }

  private pageChanged() {
    this.pageChanged$
      .pipe(
        switchMap(index => {
          return this.requirementsService.getRequirementById(this.requirementsService.requirementSelections[index].id);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(requirement => {
        if ((!requirement.isPackageInd && this.tabId === RequirementsTabs.associatedRequirementsTab.id)
          || (this.tabId === RequirementsTabs.fundingTab.id && !requirement.showFunding)) {
          this.tabManagerService.setSelectedTab(TabGroups.RP_REQUIREMENTS, RequirementsTabs.detailsTab.id);
          this.tabId = RequirementsTabs.detailsTab.id;
        }
        // Complete Observable since we are loading a new Requirement
        if (this.packageListRequirements$) {
          this.packageListRequirements$.complete();
        }

        this.setRequirement(requirement);
        this.loadDetails();
      });
  }

  public onGenerateForms() {
    this.requirementsService.getRequirementSummaryById(this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirementSummary => {
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENT_FORM_GENERATION, {requirementSummaries: [requirementSummary]});
        }
      );
  }

  public getCurrentWorkflowStepName (workflowState: WorkflowState): string {
    if (workflowState && workflowState.currentStep) {
      return workflowState.currentStep.name || '';
    }
    return '';
  }

  public onValidateActiveChange(): boolean {
    if (!this.canEditActive) {
      return false;
    } else if (this.requirement.isRecordActive && this.getCurrentWorkflowStepName(this.requirement.getWorkflowState()) !== WorkflowStepName.CLOSED) {
      this.notificationService.errorMsg('A Requirement must be closed before it can be set to Inactive');
      return false;
    } else if (!this.utilService.isNullOrUndefined(this.requirement.packageRefId)){
        if (this.requirement.isRecordActive) {
          this.notificationService.errorMsg('Requirement is part of package and cannot be individually set to Inactive');
        } else if (!this.requirement.isRecordActive) {
          this.notificationService.errorMsg('Requirement is part of package and cannot be individually set to Active');
        }
       return false;
    }

    return true;
  }

  public onActiveChange(isActive: boolean): void {
    if (this.canEditActive && isActive !== this.requirement.isRecordActive) {
      const currentWorkflowStepName = this.getCurrentWorkflowStepName(this.requirement.getWorkflowState());
      if (
        (!this.requirement.isPackageInd && (isActive || currentWorkflowStepName === WorkflowStepName.CLOSED))
        || (this.requirement.isPackageInd)
      ) {
        this.confirmActiveChangeYesNoBox.showDialog();
      }
    }
  }

  public onConfirmActiveChange(action: ButtonTypeEnum, messageBox: LcMessageBox2Component) {
    if (this.canEditActive && (action === ButtonTypeEnum.Yes)) {
      this.setRequirementActive(this.isRecordActive, true, messageBox);
    } else {
      this.isRecordActive = this.requirement.isRecordActive;
      messageBox.hideDialog();
    }
  }

  private setRequirementActive(isActive: boolean, cascade: boolean, messageBox: LcMessageBox2Component) {
    if (this.canEditActive) {
      cascade = true;  // we always cascade when setting package to inactive or active.
      this.requirementsService.setRequirementActive(this.requirement, isActive, cascade)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            if (!this.utilService.isNullOrEmpty(messageBox)) {
              messageBox.hideDialog();
            }
          })
        )
        .subscribe(requirement => {
          this.isRecordActive = requirement.isRecordActive;
          this.notificationService.successMsg('Record has been set to ' + (requirement.isRecordActive ? 'Active' : 'Inactive'));
          this.requirementsService.currentRequirementChanged$.next(requirement);
          this.requirementsService.refreshRequirementManagement$.next(true);
        }, (errResponse: any) => {
          this.isRecordActive = this.requirement.isRecordActive;
        });
    } else {
      this.isRecordActive = this.requirement.isRecordActive;
      if (!this.utilService.isNullOrEmpty(messageBox)) {
        messageBox.hideDialog();
      }
    }
  }

  public openSubmitReview(options: String[]): void {
    this.reviewOptions = options;
    this.reviewSelectedOption = '';
    this.reviewSubmitComment = '';
    this.submitReviewMessageBox.showDialog();
  }

  public submitReviewMessageBoxButtonClicked(value: string) {
    if (value === 'OK') {
      if (!this.reviewSelectedOption || this.utilService.isNullOrEmpty(this.reviewSubmitComment)) {
        this.notificationService.errorMsg('Please fill out the required fields before submitting review.');
        return;
      }

      this.submitReviewResult(this.reviewSelectedOption, this.reviewSubmitComment);
    }
    this.submitReviewMessageBox.hideDialog();
  }

  private submitReviewResult(reviewSelectedOption: string, reviewSubmitComment: string): void {
    const selectedReview = this.requirementsService.selectedReview;
    selectedReview.reviewStatus = ReviewStatus.SUBMITTED;
    selectedReview.reviewSelection = reviewSelectedOption;
    selectedReview.reviewComment = reviewSubmitComment;

    this.requirementWorkflowComponent.submitReviewResult(this.requirement.id, selectedReview);
  }

  private isHeaderEditable(): boolean {
    // Is editable only when all the following properties are null or undefined
    return !!!this.requirement.packageRefId && !!!this.requirement.projectRef && !!!this.requirement.workOrderRef;
  }

  private addToLocationHierarchy(locationHierarchy: LocationHierarchy) {
    this.locationHierarchies.push(locationHierarchy);
    this.locationHierarchy$.next(locationHierarchy);
  }

  public isInClosedWorkflowStep(): boolean {
    if ( !this.utilService.isNullOrEmpty(this.requirement.workflowState) &&
      !this.utilService.isNullOrEmpty(this.requirement.workflowState.currentStep)) {
      if (WorkflowStepName.CLOSED === this.requirement.workflowState.currentStep.name ) {
        return true;
      }
    }
    return false;
  }

  public onAdditionalChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onEquipmentChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onSectionChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onSpaceChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onAnalysisChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onEstimateChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onFundingChanges(requirement: Requirement) {
    this.setRequirement(requirement);
  }

  public onPackageChanges(requirement: Requirement) {
    this.setRequirement(requirement);
    this.loadDetails();
  }

  public onWorkflowChanges(requirement: Requirement) {
    this.setRequirement(requirement);
    this.setWorkflowItem(this.requirement);
    this.showCreateButtons();
  }

  private setRequirement(requirement: Requirement) {
    this.requirement = new Requirement(requirement);
  }

  private resetLocationHierarchies() {
    this.locationHierarchies = [];
  }

  public setWorkflowItem(workflowItem: Requirement) {
    this.workflowItem = workflowItem;
  }

  public ngOnDestroy() {
    // Reset back to defaults i.e. detailsTab
    this.tabManagerService.setTabGroupToDefaults(TabGroups.RP_REQUIREMENTS);
    super.ngOnDestroy();
  }
}
