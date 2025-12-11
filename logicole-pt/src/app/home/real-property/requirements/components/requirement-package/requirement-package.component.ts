import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, QueryList, SimpleChanges, ViewChild, ViewChildren} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {RequirementsService} from '../../../services/requirements.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementSummary} from '../../models/requirement-summary.model';
import {RequirementRef} from '../../models/requirement-ref.model';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {Requirement} from '../../models/requirement.model';
import {RequirementPackage} from '../../models/requirement-package.model';

@Component({
  selector: 'lc-requirement-package',
  templateUrl: './requirement-package.component.html'
})
export class RequirementPackageComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public newRequirement: boolean = false;
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;
  @Output() public savedRequirementPackage: EventEmitter<RequirementPackage[]> = new EventEmitter<RequirementPackage[]>();
  @Output() private packageChanges = new EventEmitter<Requirement>();

  public editingPackage: boolean = false;
  public packageCollapsed: boolean = false;
  public loadingRequirements: boolean = false;
  public requirements: RequirementSummary[] = [];
  public isAllSelected: boolean = false;
  public associatedRequirementList: RequirementPackage[] = [];
  public selectedRequirements: RequirementSummary[] = [];
  public allAvailableRequirements: RequirementSummary[] = [];
  public currentAvailableRequirements: RequirementSummary[] = [];
  public canEditAssociatedRequirements: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_PACKAGE_UPDATE;
  public totalEstimateWorkAmount: number = 0;
  public packageReq: Requirement;

  @ViewChild('availableRequirementsTableWrapper')
  public availableRequirementsTableWrapperComponent: LcDataWrapperComponent;
  public availableRequirementsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableRequirementsTableWrapper',
    title: 'All Requirements',
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requester', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'requirementType', label: 'Requirement Type', sortable: true, filterable: true, exportable: true},
      {name: 'requirementCode', label: 'Requirement Code', sortable: true, filterable: true, exportable: true},
      {name: 'requirementClass', label: 'Requirement Class', sortable: true, filterable: true, exportable: true},
      {name: 'requirementPriority', label: 'Requirement Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'estimateWorkAmt', label: 'Work Estimate', sortable: true, filterable: true, exportable: true},
      {name: 'workflowCurrentStepName', label: 'Current Status', sortable: true, filterable: true, exportable: true},
      {name: 'workflowPreviousActionName', label: 'Last Action', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableRequirementsPagingSelections: number[] = [10, 25, 50, 75, 100];

  @ViewChildren('requirementPackageForm')
  public requirementPackageForm: QueryList<NgForm>;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    } else {
      this.loadPackage();
    }
  }

  private refreshRequirements(): void {
    this.associatedRequirementList = [];
    this.loadPackage();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      if (!this.utilService.compareObjectsById(changes.requirement.currentValue, changes.requirement.previousValue)
        || changes.requirement.currentValue.isRecordActive !== changes.requirement.previousValue.isRecordActive) {
        this.refreshRequirements();
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setEditing(value) {
    this.editingPackage = value;
    this.requirementsService.editingAnyComponent = value;
  }

  public cancelEditPackage(): void {
    this.setEditing(false);
  }

  public editPackage() {
    this.setEditing(true);
    this.selectedRequirements = [];
    this.loadRequirements();
  }

  private loadPackage() {
    if (this.utilService.isArrayNullOrEmpty(this.associatedRequirementList)) {
       this.requirementsService.getRequirementPackagesByPackageId(this.requirement.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
            this.totalEstimateWorkAmount = 0;
            this.associatedRequirementList = this.utilService.sortByName(result, 'requirementNumber');
            for (const requirement of this.associatedRequirementList) {
              requirement.isRecordActiveFormatted = this.utilService.getActiveFormatted(requirement.recordStatus);
              requirement.requestDateFormatted = this.datePipe.transform(requirement.requestDate);
              requirement.totalEstimate = requirement.estimateDesignAmt + requirement.estimateWorkAmt;
              if (this.requirement.workflowState && this.requirement.workflowState.currentStep) {
                requirement.workflowCurrentStepName = this.requirement.workflowState.currentStep.name;
                requirement.workflowPreviousActionName = this.requirement.workflowState.currentStep.previousActionName;
              }
              this.totalEstimateWorkAmount += requirement.estimateWorkAmt;
            }
          },
          (error) => {
            console.log(error);
          });
    }
  }


  public loadRequirements(): void {
    this.loadingRequirements = true;
    this.allAvailableRequirements = [];
    this.requirementsService.getAvailableRequirementsToPackage(this.requirement.id).pipe(
      tap(() => {
        this.loadingRequirements = false;
      }),
      takeUntil(this.destroy$))
      .subscribe(requirements => {
          this.allAvailableRequirements = this.utilService.sortByName(requirements, 'requirementNumber');
          this.setSelectedRequirements();
          for (let i = 0; i < this.allAvailableRequirements.length; i++) {
            this.requirementsService.getRequirementById(this.allAvailableRequirements[i].id)
              .pipe(
                takeUntil(this.destroy$)
              ).subscribe(requirement => {
              this.packageReq = new Requirement(requirement);
              this.allAvailableRequirements[i].workflowCurrentStepName = this.packageReq.workflowState.currentStep.name;
              this.allAvailableRequirements[i].workflowPreviousActionName = this.packageReq.workflowState.currentStep.previousActionName;
            });
            this.allAvailableRequirements[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(this.allAvailableRequirements[i].recordStatus);
            // If the value has already been selected we want it to be checked.
            this.allAvailableRequirements[i].selected = this.selectedRequirements.filter(selection => selection.id === this.allAvailableRequirements[i].id).length > 0;
            this.allAvailableRequirements[i].requestDateFormatted = this.datePipe.transform(this.allAvailableRequirements[i].requestDate);
            this.allAvailableRequirements[i].totalEstimate = this.allAvailableRequirements[i].estimateDesignAmt + this.allAvailableRequirements[i].estimateWorkAmt;
          }
          this.availableRequirementsTableWrapperComponent.populateDataList(this.allAvailableRequirements);
          this.loadingRequirements = false;
          this.isAllSelected = false;
        },
        (error) => {
          console.log(error);
          this.loadingRequirements = false;
        });
  }

  public setSelectedRequirements(): void {
    if (this.utilService.isArrayNullOrEmpty(this.associatedRequirementList)) {
      return;
    }
    this.totalEstimateWorkAmount = 0;
    for (let i = 0; i < this.associatedRequirementList.length; i++) {
      const requirement: RequirementSummary = new RequirementSummary();
      requirement.id = this.associatedRequirementList[i].id;
      requirement.requirementNumber = this.associatedRequirementList[i].requirementNumber;
      requirement.title = this.associatedRequirementList[i].title;
      requirement.requirementType = this.associatedRequirementList[i].requirementType;
      requirement.siteName = this.associatedRequirementList[i].siteName;
      requirement.facilityName = this.associatedRequirementList[i].facilityName;
      requirement.facilityNumber = this.associatedRequirementList[i].facilityNumber;
      requirement.facilityRpuid = this.associatedRequirementList[i].facilityRpuid;
      requirement.requester = this.associatedRequirementList[i].requester;
      requirement.requestDateFormatted = this.associatedRequirementList[i].requestDateFormatted;
      requirement.requirementPriority = this.associatedRequirementList[i].requirementPriority;
      requirement.workflowCurrentStepName = this.associatedRequirementList[i].workflowCurrentStepName;
      requirement.workflowPreviousActionName = this.associatedRequirementList[i].workflowPreviousActionName;
      requirement.isRecordActiveFormatted = this.utilService.getActiveFormatted(this.associatedRequirementList[i].recordStatus);
      requirement.requestDateFormatted = this.datePipe.transform(this.associatedRequirementList[i].requestDate);
      requirement.estimateDesignAmt = this.associatedRequirementList[i].estimateDesignAmt;
      requirement.estimateWorkAmt = this.associatedRequirementList[i].estimateWorkAmt;
      requirement.totalEstimate = this.associatedRequirementList[i].totalEstimate;

      this.totalEstimateWorkAmount += requirement.estimateWorkAmt;

      const index: number = this.selectedRequirements.findIndex(x => x.id === requirement.id);
      if (index === -1) {
        this.selectedRequirements.push(requirement);
      }
    }
  }

  public openConfirmDeletePackageBox() {
    this.requirementsService.setConfirmDeletePackageBoxOpen(this.requirement, true);
  }

  public savePackage() {
    if (this.selectedRequirements.length === 0) {
      if (this.requirement.workOrderRef || this.requirement.projectRef) {
        this.notificationService.warningMsg('Cannot disassociate all requirements from this package since it is currently associated to a work order or project.');
      } else {
        this.requirementsService.confirmationMessage = 'Disassociating all individual Requirements from a Package will Delete the Package. Do you want to continue?';
        this.openConfirmDeletePackageBox();
      }
    } else {
      this.requirementsService.requirementRefListToSend = [];
      if (this.selectedRequirements.length > 0) {
        for (let i = 0; i < this.selectedRequirements.length; i++) {
          const ref: RequirementRef = new RequirementRef();
          ref.id = this.selectedRequirements[i].id;
          ref.requirementNumber = this.selectedRequirements[i].requirementNumber;
          ref.title = this.selectedRequirements[i].title;
          this.requirementsService.requirementRefListToSend.push(ref);
        }
      }
      this.requirementsService.saveRequirementPackage(this.requirement)
        .pipe(takeUntil(this.destroy$))
        .subscribe(requirement => {
          this.savedRequirementPackage.emit(this.associatedRequirementList);
          this.setEditing(false);
          this.refreshRequirements();
          this.packageChanges.next(requirement);
        });
    }
  }

  public trackById(index, requirement: RequirementSummary): string {
    return requirement.id;
  }

  public availableRequirementsAllDataUpdated(data: any): void {
    this.allAvailableRequirements = data.length ? data : [];
  }

  public availableRequirementsDataUpdated(data: any): void {
    this.currentAvailableRequirements = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, requirement: RequirementSummary): void {
    if (selected) {
      this.selectedRequirements.push(requirement);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableRequirements.filter(selection => selection.id === requirement.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedRequirements.findIndex(x => x.id === requirement.id);
      if (index !== -1) {
        this.selectedRequirements.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedRequirements = [];
    }
    for (let i = 0; i < this.allAvailableRequirements.length; i++) {
      this.allAvailableRequirements[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedRequirements.findIndex(x => x.id === this.allAvailableRequirements[i].id);
        if (index === -1) {
          this.selectedRequirements.push(this.allAvailableRequirements[i]);
        }
      }
    }
  }

  public onRequirementSummaryClick(id: string): void {
    if (id !== null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
        id: id,
      });
    }
  }
}
