import {Component, OnDestroy, OnInit, Renderer2, ViewChild} from '@angular/core';
import {WindowService} from '../../../../../services/window.service';
import {ProjectService} from '../../../services/project.service';
import {Project} from '../../models/project.model';
import {LocationHierarchy, RealPropertyBase} from '../../../common/real-property.base';
import {ReplaySubject, Subject} from 'rxjs';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {FormBuilder, FormGroup} from '@angular/forms';
import {FacilityContainer} from '../../../models/location-hierarchy.container';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';
import {ProjectHeader} from '../../models/project-header.model';
import {ButtonTypeEnum, LcMessageBox2Component, LcMessageBoxComponent} from '@lc-common-components';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Transition} from '@uirouter/core';
import {SiteRef} from '../../../models/site-ref.model';
import {ProjectDetailsTabs, Tab, TabGroups, TabManagerService} from '../../../../../services/tab-manager.service';
import {ProjectSummary} from '../../models/project-summary.model';
import {ProjectWorkflowComponent} from '../../components/project-workflow/project-workflow.component';
import {WorkflowStepName} from '../../../../work-orders/constants/workflow-step-name.enum';
import {Requirement} from '../../../requirements/models/requirement.model';
import {WorkflowState} from '../../../../../common-components/lc-workflow/models/workflow-state.model';
import {mapOrgRefIdAndName} from '../../../common/real-property-utils';

@Component({
  selector: 'lc-project-details',
  templateUrl: './project-details.component.html'
})
export class ProjectDetailsComponent extends RealPropertyBase implements OnInit, OnDestroy {
  @ViewChild('confirmAssociateRequirementsBox', {static: true}) public confirmAssociateRequirementsBox: LcMessageBoxComponent;

  @ViewChild('confirmActiveChangeYesNoBox', {static: true}) public confirmActiveChangeYesNoBox: LcMessageBox2Component;
  @ViewChild('confirmActiveChangeCloseBox', {static: true}) public confirmActiveChangeCloseBox: LcMessageBox2Component;
  @ViewChild('confirmActiveChangeCascadeBox', {static: true}) public confirmActiveChangeCascadeBox: LcMessageBox2Component;

  @ViewChild('confirmConstructionContractBox', {static: true}) public confirmConstructionContractBox: LcMessageBoxComponent;
  @ViewChild('confirmChangeOrderBox', {static: true}) public confirmChangeOrderBox: LcMessageBoxComponent;
  @ViewChild('confirmFacilitiesBox', {static: true}) public confirmFacilitiesBox: LcMessageBoxComponent;
  @ViewChild('cancelConfirmMsgBox', {static: true}) public cancelConfirmMsgBox: LcMessageBox2Component;
  @ViewChild('projectWorkflowComponent') public projectWorkflowComponent: ProjectWorkflowComponent;

  public cancelConfirmMsgBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };

  public confirmActiveChangeYesNoBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  public confirmActiveChangeCloseBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  public confirmActiveChangeCascadeBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoCascadeButtons',
    modalSize: 'large',
    allowBackdropClickToClose: false
  };
  public locationHierarchy$: ReplaySubject<LocationHierarchy> = new ReplaySubject<LocationHierarchy>();
  public locationHierarchies: LocationHierarchy[] = [];
  public project: Project;
  public currentProjectHeader: ProjectHeader;
  public currentPage: number = 1;
  public isEditable: boolean = true;
  public isPagingActive: boolean = false;
  public isStatusEditable: boolean = false;
  public canEditActive: boolean = false;
  public projectHeaderForm: FormGroup;
  public tabId: string = 'detailsTab';
  public associatedRequirements: Requirement[] = [];
  public associatedOpenRequirements: number = 0;
  private transitionParams: any;
  public isFacilityDeleted: boolean = false;
  public noFacilityDeleted: boolean = false;

  public canEditHeader: boolean;

  public editingDescription: boolean = false;
  public editingJustification: boolean = false;
  public editingProjectHeader: boolean = false;
  public isLoadingLocationHierarchies: boolean = false;

  // constants used in template
  public ProjectDetailsTabs = ProjectDetailsTabs;
  public WorkflowStepName = WorkflowStepName;

  protected destroy$: Subject<boolean> = new Subject<boolean>();
  private pageChanged$: Subject<number> = new Subject<number>();

  constructor(private windowService: WindowService,
              private renderer: Renderer2,
              public projectService: ProjectService,
              public locationHierarchyService: LocationHierarchyService,
              public permissionService: PermissionService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private formBuilder: FormBuilder,
              public utilService: UtilService,
              private transition: Transition,
              private tabManagerService: TabManagerService) {

    super();
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_HEADER_UPDATE)){
      this.canEditHeader = true;
    }

    this.transitionParams = this.transition.params();
    if (this.transitionParams && this.transitionParams.id) {
      this.loadProject();
    } else {
      this.loadDetails();
    }

    this.projectService.currentProjectChanged$
      .pipe(takeUntil(this.destroy$))
      .subscribe((project) => {
        this.setProject(project);
      });

    this.projectService.editingChanged$
      .pipe(takeUntil(this.destroy$))
      .subscribe((editing) => {
        this.isEditable = this.setIsEditable(this.project, !editing);
        this.isPagingActive = !editing;
        this.isStatusEditable = !editing;
      });

    if (this.projectService.selectedProjectSummaries.length > 1) {
      this.pageChanged();
    }
  }

  private loadProject(): void {
    this.projectService.getProjectById(this.transitionParams.id)
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe(project => {
        this.setProject(project);
        this.loadDetails();
      });
  }

  private setProject(project: Project) {
    this.project = new Project(project);
    this.isEditable = this.setIsEditable(this.project, this.isEditable);
    this.isPagingActive = true;
    this.isStatusEditable = true;
  }

  private setIsEditable(project: Project, editable: boolean): boolean {
    if (project.workflowState && project.workflowState.currentStep) {
      if (project.workflowState.currentStep.name === WorkflowStepName.CLOSED || project.workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow) {
        return false;
      }
    }
    return editable;
  }

  private loadDetails(): void {
    // This occurs when creating a new Project
    if (!this.project && this.transitionParams.project) {
      this.setProject(this.transitionParams.project);
    }

    const tabGroup = this.tabManagerService.getTabGroup(TabGroups.RP_PROJECTS);
    if (tabGroup && tabGroup.selectedTab) {
      this.tabId = tabGroup.selectedTab.id;
    }
    this.canEditActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_STATUS_EDIT);

    this.getLocationHierarchies();

    this.projectHeaderForm = this.createForm();

    this.projectService.isConfirmAssociatedRequirementBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmAssociateRequirementsBox) {
          if (isOpen) {
            this.confirmAssociateRequirementsBox.showDialog();
          } else {
            this.confirmAssociateRequirementsBox.hideDialog();
          }
        }
      });

    this.projectService.isConfirmConstructionContractBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmConstructionContractBox) {
          if (isOpen) {
            this.confirmConstructionContractBox.showDialog();
          } else {
            this.confirmConstructionContractBox.hideDialog();
          }
        }
      });

    this.projectService.isConfirmChangeOrderBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmChangeOrderBox) {
          if (isOpen) {
            this.confirmChangeOrderBox.showDialog();
          } else {
            this.confirmChangeOrderBox.hideDialog();
          }
        }
      });

    this.projectService.isConfirmDeleteFacilitiesBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmFacilitiesBox) {
          if (isOpen) {
            this.confirmFacilitiesBox.showDialog();
          } else {
            this.confirmFacilitiesBox.hideDialog();
          }
        }
      });
  }

  private getLocationHierarchies() {
    if (this.project.facilityRefList && this.project.siteRef) {
      const facilityIds: string[] = [];
      this.project.facilityRefList.forEach(facilityRef => {
        facilityIds.push(facilityRef.id);
      });

      this.isLoadingLocationHierarchies = true;
      this.locationHierarchyService.loadLocationHierarchies(this.project.siteRef.id, this.project.managedByNodeRef.id, facilityIds, this.destroy$)
        .pipe(
          finalize(() => {this.isLoadingLocationHierarchies = false; }),
          takeUntil(this.destroy$)
        )
        .subscribe(locationHierarchies => {
          this.locationHierarchies = [];
          locationHierarchies.forEach(locationHierarchy => {
            this.locationHierarchies.push(locationHierarchy);
            this.locationHierarchy$.next(locationHierarchy);
          });
      });
    }
  }

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'description':
        this.editingDescription = value;
        break;
      case 'justification':
        this.editingJustification = value;
        break;
      case 'header':
        this.editingProjectHeader = value;
        break;
    }
    this.projectService.editingChanged$.next(value);
  }

  public onDescriptionBoxClosed() {
    this.projectService.descriptionBoxClicked = false;
  }

  public onJustificationBoxClosed() {
    this.projectService.justificationBoxClicked = false;
  }

  private editLocationHierarchies() {
    if (this.project.facilityRefList && this.project.facilityRefList.length > 0) {
      // Just get the first facilityRef from the locationHierarchy, since installation and site is the same, no need to loop
      const locationHierarchy = this.locationHierarchies[0];
      const facilityContainerRefs: FacilityContainer[] = [];
      this.project.facilityRefList.forEach(facilityRef => {
        facilityContainerRefs.push({
          name: `${facilityRef.facilityNumber} - ${facilityRef.name}`,
          facilityRef: facilityRef,
        });
      });
      this.projectHeaderForm.patchValue({
        locationHierarchy: {
          installation: {
            name: locationHierarchy.installation.name,
            installation: locationHierarchy.installation,
          },
          site: {
            name: `${locationHierarchy.site.rpsuid} - ${locationHierarchy.site.name}`,
            site: locationHierarchy.site,
          },
          responsibleOrganization: {
            name: mapOrgRefIdAndName(this.project.managedByNodeRef),
            organizationRef: this.project.managedByNodeRef,
          },
          facility: facilityContainerRefs,
        },
        projectNumber: this.project.projectNumber,
        dmlssProjectNumber: this.project.dmlssProjectNumber,
        projectTitle: this.project.title,
        projectActive: this.project.isRecordActive
      });
    }
  }

  private createForm(): FormGroup {
    return this.formBuilder.group({
      locationHierarchy: [''],
      projectNumber: [''],
      dmlssProjectNumber: [''],
      projectTitle: [''],
      projectActive: [this.project.isRecordActive]
    });
  }

  public goBack() {
    this.navigationService.back();
  }

  public onTabClicked(tab?: Tab) {
    if (tab) {
      this.tabManagerService.setSelectedTab(TabGroups.RP_PROJECTS, tab.id);
      setTimeout(() => {
        this.renderer.selectRootElement('#' + tab.paneName, true).focus();
        this.windowService.scrollToTop();
      }, 100);
      this.tabId = tab.id;
    }
    this.windowService.scrollToTop();
  }

  public onEditProjectHeader() {
    this.setEditing('header', true);
    this.editLocationHierarchies();
  }

  public onCancelEditProjectHeader() {
    this.setEditing('header', false);
  }

  public openConfirmDeleteFacilitiesBox() {
    this.projectService.setFacilitiesBox(true, this.project.id);
  }

  public onSaveProjectHeader() {
    if (this.locationHierarchyService.isFormValid(this.projectHeaderForm)) {
      const title = this.projectHeaderForm.get('projectTitle').value;
      const projectNumber = this.projectHeaderForm.get('projectNumber').value;
      const dmlssProjectNumber = this.projectHeaderForm.get('dmlssProjectNumber').value;
      const facilityRefContainerList = this.projectHeaderForm.get('locationHierarchy').value.facility;
      const siteRefContainerList = this.projectHeaderForm.get('locationHierarchy').value.site;
      const managedByNodeRef = this.projectHeaderForm.get('locationHierarchy').value.responsibleOrganization.organizationRef;

      const projectHeader = new ProjectHeader();
      projectHeader.id = this.project.id;
      projectHeader.title = title;
      projectHeader.projectNumber = projectNumber;
      projectHeader.dmlssProjectNumber = dmlssProjectNumber;
      projectHeader.facilityRefList = facilityRefContainerList.map(facilityContainer => facilityContainer.facilityRef);
      projectHeader.siteRef = new SiteRef({
        hashValue: 0,
        id: siteRefContainerList.site.id,
        name: siteRefContainerList.site.name,
        rpsuid: siteRefContainerList.site.rpsuid
      });
      projectHeader.managedByNodeRef = managedByNodeRef;
      this.currentProjectHeader = projectHeader;

      for (let i = 0; i < this.project.facilityRefList.length; i++) {
        if (facilityRefContainerList.find(facilRef => facilRef.facilityRef.id === this.project.facilityRefList[i].id)) {
          this.isFacilityDeleted = false;
        } else {
          this.isFacilityDeleted = true;
          this.openConfirmDeleteFacilitiesBox();
          break;
        }
      }

     if (!this.isFacilityDeleted) {
       this.noFacilityDeleted = true;
       this.completeSaveProjectHeader();
      }
    }
  }

  public completeSaveProjectHeader() {
    if (this.projectService.removeFacilities || this.noFacilityDeleted) {
      this.projectService.saveProjectHeader(this.currentProjectHeader)
        .pipe(takeUntil(this.destroy$))
        .subscribe(project => {
          this.setEditing('header', false);
          this.projectService.currentProjectChanged$.next(project);

          this.locationHierarchies = [];
          this.getLocationHierarchies();

          this.notificationService.successMsg('Project header information saved successfully.');
        }, _ => {
          this.notificationService.errorMsg('Project header information could not be saved.');
        }, () => {
          this.projectService.refreshProjectManagementDataRequired$.next(true);
        });
    }
  }

  public onCloseConfirmDeleteAssociateRequirementBox(buttonType) {
    const type: string = buttonType;
    this.projectService.setAssociatedRequirementsBox(false, this.project.id, type);
  }

  public onCloseConfirmDeleteConstructionContractBox(buttonType) {
    const type: string = buttonType;
    this.projectService.setConstructionContractBox(false, this.project.id, type);
  }

  public onCloseConfirmDeleteFacilitiesBox(buttonType) {
    const type: string = buttonType;
    this.projectService.setFacilitiesBox(false, this.project.id, type);
    if (this.projectService.removeFacilities) {
      this.noFacilityDeleted = false;
      this.completeSaveProjectHeader();
    } else {
      this.notificationService.infoMsg('Cancel Project Header Edit or re-select removed facilities.');
    }
  }

  public onCloseConfirmDeleteChangeOrderBox(buttonType) {
    const type: string = buttonType;
    this.projectService.setChangeOrderBox(false, this.project.id, type);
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
    } else if (this.project.isRecordActive && this.getCurrentWorkflowStepName(this.project.workflowState) !== WorkflowStepName.CLOSED) {
      this.notificationService.errorMsg('A Project must be closed before it can be set to Inactive');
      return false;
    }
    return true;
  }

  public onActiveChange(isActive: boolean): void {
    if (this.canEditActive && isActive !== this.project.isRecordActive && this.getCurrentWorkflowStepName(this.project.workflowState) === WorkflowStepName.CLOSED) {
      this.associatedRequirements = [];
      this.associatedOpenRequirements = 0;
      if (this.project.requirementRefList.length > 0) {
        const requirementIds: string[] = [];
        this.project.requirementRefList.forEach(requirement => {
          requirementIds.push(requirement.id);
        });
        this.projectService.getRequirementsByIds(requirementIds)
          .pipe(takeUntil(this.destroy$))
          .subscribe(results => {
            results.forEach(requirement => {
              const currentRequirement = new Requirement(requirement);
              this.associatedRequirements.push(currentRequirement);
              if (this.getCurrentWorkflowStepName(currentRequirement.workflowState) !== WorkflowStepName.CLOSED) {
                this.associatedOpenRequirements++;
              }
            });
            if (this.associatedOpenRequirements === 0 && !isActive) {
              this.confirmActiveChangeYesNoBox.showDialog();
            } else if (this.associatedRequirements.length > 0 && !isActive) {
              this.confirmActiveChangeCloseBox.showDialog();
            } else if (this.associatedRequirements.length > 0 && isActive) {
              this.confirmActiveChangeCascadeBox.showDialog();
            }
          });
      } else {
        this.confirmActiveChangeYesNoBox.showDialog();
      }
    } else {
      this.setIsActiveFormFieldValue(this.project.isRecordActive);
    }
  }

  private setIsActiveFormFieldValue(isActive: boolean) {
    this.projectHeaderForm.patchValue({projectActive: isActive});
  }

  private setProjectActive(isActive: boolean, cascade: boolean, messageBox: LcMessageBox2Component) {
    if (this.canEditActive) {
      this.projectService.setProjectActive(this.project.id, isActive, cascade)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.setIsActiveFormFieldValue(this.project.isRecordActive);
            if (!this.utilService.isNullOrEmpty(messageBox)) {
              messageBox.hideDialog();
            }
          })
        )
        .subscribe(project => {
          this.setProject(project);
          this.projectService.currentProjectChanged$.next(project);
          this.notificationService.successMsg('Record has been set to ' + (this.project.isRecordActive ? 'Active' : 'Inactive'));
          this.projectService.refreshProjectManagementDataRequired$.next(true);
        });
    } else {
      this.setIsActiveFormFieldValue(this.project.isRecordActive);
      if (!this.utilService.isNullOrEmpty(messageBox)) {
        messageBox.hideDialog();
      }
    }
  }

  public onConfirmActiveChange(action: ButtonTypeEnum, messageBox: LcMessageBox2Component) {
    switch (action) {
      case ButtonTypeEnum.Yes:
      case ButtonTypeEnum.YesCascade:
        this.setProjectActive(<boolean>this.projectHeaderForm.get('projectActive').value, (action === ButtonTypeEnum.YesCascade), messageBox);
        break;
      case ButtonTypeEnum.No:
      case ButtonTypeEnum.Close:
        this.setIsActiveFormFieldValue(this.project.isRecordActive);
        messageBox.hideDialog();
        break;
    }
  }

  public onRefreshWorkflowSteps(project: Project) {
    this.project = new Project(project);
  }

  public onPageChanged(index: number): void {
    this.pageChanged$.next(index);
  }

  private pageChanged() {
    this.pageChanged$
      .pipe(
        switchMap(index => {
          return this.projectService.getProjectById(this.projectService.selectedProjectSummaries[index].id);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(project => {
          this.project = new Project(project);
          this.getLocationHierarchies();
        }
      );
  }


  public onOpenCancelProjectDlg() {
    this.cancelConfirmMsgBox.showDialog();
  }

  public cancelProject(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.Yes === buttonType) {
      this.projectWorkflowComponent.submitCancelProject();
    }
    this.cancelConfirmMsgBox.hideDialog();
  }

  public ngOnDestroy() {
    // Reset back to defaults i.e. detailsTab
    this.tabManagerService.setTabGroupToDefaults(TabGroups.RP_PROJECTS);
    super.ngOnDestroy();
  }

  public onAdditionalDetailsEditingChanged($event: { component: string; isEditing: boolean }) {
    this.setEditing($event.component, $event.isEditing);
  }

  public onFundingChanges($event: any) {

  }
}
