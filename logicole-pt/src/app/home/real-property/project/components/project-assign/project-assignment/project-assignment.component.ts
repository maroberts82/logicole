import {Component, ElementRef, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ProjectAssign} from '../../../models/project-assign.model';
import {ProjectService} from '../../../../services/project.service';
import {Project} from '../../../models/project.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil, tap} from 'rxjs/operators';
import {ProjectLookupApiService} from '../../../../services/project-lookup-api.service';
import {Subject} from 'rxjs';
import {AbstractControl, FormArray, FormBuilder, FormGroup, ValidatorFn} from '@angular/forms';
import {Contact, PhoneNumber} from '@lc-app-models';
import {BusinessContactRef} from '../../../../../utilities/business-contacts/models/business-contact-ref.model';
import {ProjectBusinessContact} from '../../../models/project-business-contact';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-project-assignment',
  templateUrl: './project-assignment.component.html',
})
export class ProjectAssignmentComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  public assignmentReasonList: string[];
  public loadingAssignmentReasonList: boolean = false;
  public isBusinessOptionsLoading: boolean;
  public isPersonnelLoading: boolean;
  public collapsed: boolean = false;
  public hasEditAssignmentPermission: boolean = false;
  public loadingAssignments: boolean = false;
  public businessOptions: BusinessContactRef[];
  public dateCompareErrorMessage: string = 'Assignment Completion Date must be equal to or after Assignment Date';
  public editingAssignment: boolean = false;

  @ViewChild('assignmentDataWrapper') public assignmentDataWrapperComponent: LcDataWrapperComponent;
  public assignmentDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assignmentDataWrapper',
    dataFields: [
      {name: 'assignmentDate', label: 'Assignment Date', sortable: true, filterable: true, exportable: true},
      {name: 'assignmentReason', label: 'Assignment Reason', sortable: true, filterable: true, exportable: true},
      {name: 'businessContactRef.name', label: 'Organization', sortable: true, filterable: true, exportable: true},
      {name: 'formattedName', label: 'POC', sortable: true, filterable: true, exportable: true},
      {name: 'formattedPhoneNumbers', label: 'Phone', sortable: true, filterable: true, exportable: true},
      {name: 'selectedContact.dutyTitle', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'completionDate', label: 'Completion Date', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'assignmentDate', label: 'Assignment Date'},
        {name: 'assignmentReason', label: 'Assignment Reason'},
        {name: 'businessContactRef.name', label: 'Organization'},
        {name: 'formattedName', label: 'POC'},
        {name: 'formattedPhoneNumbers', label: 'Phone'},
        {name: 'selectedContact.dutyTitle', label: 'Title'},
        {name: 'completionDate', label: 'Completion Date'}
      ],
      sortDirection: '',
      defaultSortField: 'assignmentDate'
    },
    exportSettings: {
      columns: [
        {header: 'Assignment Date', fieldName: 'assignmentDate'},
        {header: 'Assignment Reason', fieldName: 'assignmentReason'},
        {header: 'Organization', fieldName: 'businessContactRef.name'},
        {header: 'POC', fieldName: 'formattedName'},
        {header: 'Phone', fieldName: 'formattedPhoneNumbers'},
        {header: 'Title', fieldName: 'selectedContact.dutyTitle'},
        {header: 'Completion Date', fieldName: 'completionDate'}
      ],
      generateHeaders: true,
      fileName: 'JournalAssignmentInfo',
      exportAsExcelCsv: false
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true
  };

  public assignmentsPagingSelections: number[] = [5, 10, 25, 50, 75, 100];
  @ViewChild('assignmentTable', {static: true})
  public assignmentTable: ElementRef<HTMLTableElement>;

  public projectAssignmentForm: FormGroup;
  public assignmentsControlOriginal: FormArray = new FormArray([]);
  public assignments: FormArray;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              public projectLookupApiService: ProjectLookupApiService,
              public notificationService: NotificationService,
              public permissionService: PermissionService,
              public utilService: UtilService,
              private formBuilder: FormBuilder) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.populateAssignment();
    }
  }

  public ngOnInit() {
    this.createForm();
    this.assignments = this.projectAssignmentForm.get('assignments') as FormArray;
    this.hasEditAssignmentPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ASSIGNMENT_UPDATE);
    this.populateAssignment();
  }

  private createForm(): void {
    this.projectAssignmentForm = this.formBuilder.group({
      assignments: this.formBuilder.array([]),
    });
  }

  public populateAssignment(): void {
    this.assignments.clear();
    if (!this.utilService.isNullOrEmpty(this.project.assignList)) {
      if (this.project.assignList.length > 0) {
        this.project.assignList.forEach(assignment => {
          const businessContact: ProjectBusinessContact = assignment.businessContact;
          assignment.businessContactRef = businessContact.businessContactRef;
          assignment.isBusinessContactDeleted = businessContact.isBusinessContactDeleted;
          assignment.address = businessContact.address;
          if (this.utilService.isNullOrEmpty(assignment.businessContact.contact)) {
            assignment.selectedContact = new Contact();
            assignment.isContactDeleted = false;
            assignment.formattedName = '';
            assignment.formattedPhoneNumbers = '';
            assignment.dropdownContact = '';
          } else {
            assignment.selectedContact = businessContact.contact;
            assignment.isContactDeleted = businessContact.contact ? businessContact.contact.isDeleted : false;
            assignment.formattedName = !this.utilService.isNullOrEmpty(businessContact.contact) ? this.formatLastNameFirst(businessContact.contact) : '';
            assignment.formattedPhoneNumbers = !this.utilService.isNullOrEmpty(businessContact.contact) ? this.formatPhones(businessContact.contact.phoneNumbers) : '';
            assignment.dropdownContact = {
              ...businessContact.contact,
              text: assignment.formattedName,
              value: !this.utilService.isNullOrEmpty(businessContact.contact) ? businessContact.contact.contactId : ''
            };
          }

          this.addToAssignments(assignment);
        });
      }
    }

    if (this.assignmentDataWrapperComponent) {
      this.assignmentDataWrapperComponent.populateDataList(this.assignments.value);
    }
  }

  private formatLastNameFirst(contact: Contact): string {
    let fullName: string = (!this.utilService.isNullOrEmpty(contact.lastName) ? contact.lastName : '');
    fullName += (!this.utilService.isNullOrEmpty(fullName) && !this.utilService.isNullOrEmpty(contact.firstName) ? ', ' : '');
    fullName += (!this.utilService.isNullOrEmpty(contact.firstName) ? contact.firstName : '');
    if (contact.isDeleted) {
      fullName += ' (DELETED)';
    }
    return fullName;
  }

  public formatPhones(phones: Array<PhoneNumber>): string {
    let formattedPhones: string = '';
    if (!this.utilService.isNullOrEmpty(phones)) {
      phones.forEach(phone => {
        if (!this.utilService.isNullOrEmpty(formattedPhones)) {
          formattedPhones += ',';
        }
        formattedPhones += ('(' + phone.phoneNumberType + ') ' + phone.value);
      });
    }
    return formattedPhones;
  }

  public assignmentDataUpdated(assignments: ProjectAssign[]): void {
    this.assignments.clear();
    this.assignmentsControlOriginal.clear();
    assignments.forEach(assignment => {
      this.addToAssignments(assignment);
    });
  }

  public addProjectAssignment(): void {
    this.collapsed = false;
    const newAssignment: ProjectAssign = new ProjectAssign();
    newAssignment.isNewRecord = true;
    newAssignment.assignmentDate = new Date();
    this.assignments.push(this.getAssignmentControl(newAssignment));
  }

  private addToAssignments(projectAssign: ProjectAssign): void {
    this.assignments.push(this.getAssignmentControl(projectAssign));
    this.assignmentsControlOriginal.push(this.getAssignmentControl(projectAssign));

  }

  private getAssignmentControl(projectAssign: ProjectAssign): FormGroup {
    return this.formBuilder.group({
      assignmentDate: [projectAssign.assignmentDate],
      assignmentReason: [projectAssign.assignmentReason],
      businessContactRef: [projectAssign.businessContactRef],
      selectedContact: [projectAssign.selectedContact],
      dropdownContact: [projectAssign.dropdownContact],
      businessContactOptions: [projectAssign.businessContactOptions],
      formattedName: [projectAssign.formattedName],
      formattedPhoneNumbers: [projectAssign.formattedPhoneNumbers],
      completionDate: [projectAssign.completionDate, this.completionDateValidator()],
      isNewRecord: [projectAssign.isNewRecord],
      isMarkedForDelete: [projectAssign.isMarkedForDelete],
      hasDateError: [projectAssign.hasDateError],
      hasBusinessContactError: [projectAssign.hasBusinessContactError],
      hasPocError: [projectAssign.hasPocError],
      isBusinessContactDeleted: [projectAssign.isBusinessContactDeleted],
      isContactDeleted: [projectAssign.isContactDeleted],
      address: [projectAssign.address],
    });
  }

  private completionDateValidator(): ValidatorFn | null {
    return control => {
      if (!control.value || !control.parent) {
        return null;
      }
      const completionDate = new Date(control.value).setHours(0, 0, 0, 0);
      const assignmentDate = new Date(control.parent.get('assignmentDate').value).setHours(0, 0, 0, 0);
      // If completion date before assignment date -- error out
      if (completionDate < assignmentDate) {
        control.parent.get('hasDateError').patchValue(true);
        return {message: {errorMsg: this.dateCompareErrorMessage}};
      } else {
        control.parent.get('hasDateError').patchValue(false);
        return null;
      }
    };
  }

  public refreshProjectAssignments(): void {
    this.projectService.getProjectById(this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(project => {
        this.projectService.currentProjectChanged$.next(project);
      });
  }

  public removeProjectAssign(index: number): void {
    this.assignments.removeAt(index);
  }

  public editProjectAssignment(): void {
    this.getProjectAssignmentReasons();

    if ((this.assignments?.length || 0) === 0) {
      this.addProjectAssignment();
    }

    this.setEditing(true);

    this.assignments.controls.forEach(assign => this.loadPersonnel(assign));
    this.loadBusinessContacts();
  }

  public setEditing(value: boolean): void {
    this.editingAssignment = value;
    this.projectService.editingChanged$.next(value);
  }

  public getProjectAssignmentReasons(): void {
    if (this.utilService.isArrayNullOrEmpty(this.assignmentReasonList)) {
      this.loadingAssignmentReasonList = true;
      this.projectLookupApiService.getProjectAssignmentReasons()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.assignmentReasonList = result.sort();
          this.loadingAssignmentReasonList = false;
        });
    }
  }

  public loadPersonnel(assign: AbstractControl): void {
    const businessContactControl = assign.get('businessContactRef');

    if (businessContactControl && businessContactControl.value.id) {
      this.isPersonnelLoading = true;
      this.projectService.getProjectContactByBusinessContactId(businessContactControl.value.id).pipe(
        tap(() => this.isPersonnelLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContact => {
        assign.patchValue({address: businessContact.address});
        const contacts = this.utilService.sortByName(businessContact.contacts.filter(contact => !contact.isDeleted && (contact?.lastName || '') !== ''), 'lastName')
          .map((contact: Contact) => {
            return {
              ...contact,
              text: this.formatDropdownDisplayText(contact),
              value: contact.contactId
            };
          });
        assign.patchValue({businessContactOptions: [...contacts]});
      });
    }
  }

  private formatDropdownDisplayText(contact: Contact): string {
    let returnValue: string = '';
    returnValue += this.formatLastNameFirst(contact);
    return returnValue;
  }

  public loadBusinessContacts(): void {
    this.isBusinessOptionsLoading = true;
    this.projectService.getBusinessContactRefs(true).pipe(
      tap(() => this.isBusinessOptionsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessOptions = this.utilService.sortByName(businessContacts, 'name');
    });
  }

  public saveProjectAssignments(): void {
    if (this.isFormValid(this.projectAssignmentForm)) {
      const assignmentsToSave: ProjectAssign[] = [];
      this.assignments.controls
        .filter(assign => !assign.value.isMarkedForDelete)
        .forEach(assign => {
          // Only "Pick" properties that are needed for BT
          const projectAssign = new ProjectAssign;
          projectAssign.assignmentReason = assign.value.assignmentReason;
          projectAssign.assignmentDate = assign.value.assignmentDate;
          projectAssign.completionDate = assign.value.completionDate;
          if (!this.utilService.isNullOrEmpty(assign.value.businessContactRef.id)) {
            projectAssign.businessContact.businessContactRef = assign.value.businessContactRef;
            projectAssign.businessContact.address = assign.value.address;
            projectAssign.businessContact.isBusinessContactDeleted = assign.value.isBusinessContactDeleted;
            if (!this.utilService.isNullOrEmpty(assign.value.dropdownContact)) {
              projectAssign.businessContact.contact = assign.value.selectedContact;
            }
          } else {
            projectAssign.businessContact = null;
          }
          assignmentsToSave.push(projectAssign);
        });

      this.projectService.saveProjectAssignments(assignmentsToSave, this.project.id)
        .pipe(
          takeUntil(this.destroy$)
        )
        .subscribe(project => {
          this.notificationService.successMsg('Assignment updated successfully');
          this.projectService.currentProjectChanged$.next(project);
          this.projectService.refreshProjectManagementDataRequired$.next(true);
          this.setEditing(false);
        }, error => {
          this.notificationService.errorMsg(error.text);
        });
    }
  }

  public isFormValid(form: FormGroup): boolean {
    if (!form.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormGroupValidationError(form));
      return false;
    } else {
      return true;
    }
  }


  public cancelEditProjectAssignment(): void {
    this.setEditing(false);
    this.assignments.clear();
    this.assignmentsControlOriginal.controls
      .forEach(assignment => {
        this.assignments.push(assignment);
      });
  }

  public onAssignmentReasonChanged(assignmentReason: string, index: number): void {
    const businessContactRef = this.assignments.at(index).get('businessContactRef');
    if (assignmentReason && (businessContactRef.invalid || !businessContactRef.value || (businessContactRef.value && businessContactRef.value.id === ''))) {
      businessContactRef.setValidators(() => ({message: {errorMsg: 'Organization is a required field.'}}));
      businessContactRef.updateValueAndValidity();
    } else {
      businessContactRef.clearValidators();
      businessContactRef.updateValueAndValidity();
    }
  }

  public businessContactValueChanged(businessContactRef: BusinessContactRef, index: number): void {
    const assignmentControl = this.assignments.at(index);
    // Clear out POC value, since we are changing business contact a.k.a Organization
    assignmentControl.patchValue({dropdownContact: null});
    assignmentControl.patchValue({isBusinessContactDeleted: false});
    assignmentControl.patchValue({hasBusinessContactError: null});
    if (businessContactRef) {
      const businessContactRef = this.assignments.at(index).get('businessContactRef');
      this.loadPersonnel(assignmentControl);
      businessContactRef.clearValidators();
      businessContactRef.updateValueAndValidity();
    } else {
      assignmentControl.patchValue({businessContactOptions: []});
    }
  }

  public pocValueChanged(dropdownContact: any, index: number): void {
    const assignmentControl = this.assignments.at(index);
    assignmentControl.patchValue({isContactDeleted: false});
    assignmentControl.patchValue({selectedContact: dropdownContact});

  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
