import {Component, ElementRef, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../../models/project.model';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {ProjectChecklist} from '../../../models/project-checklist.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {Observable, of, Subject} from 'rxjs';
import {ProjectService} from '../../../../services/project.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-project-checklist',
  templateUrl: './project-checklist.component.html'
})
export class ProjectChecklistComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public collapsed: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;
  @Output() public refreshCallback = new EventEmitter();

  public loadingData: boolean = false;
  public duplicateError: string = null;
  public checklistDescriptionList: string[];
  public checklistStatusList: string[];
  public loadingChecklistDescriptionList: boolean = false;
  public loadingChecklistStatusList: boolean = false;
  public loadingChecklist: boolean = false;
  public canEditChecklist: boolean;
  public editingChecklist: boolean = false;

  public checklistData: {
    checklistFields: ProjectChecklist,
    dateSortValue: string
  }[] = [];

  public checklistToEdit: ProjectChecklist[] = [];
  public newChecklistToEdit: ProjectChecklist[] = [];
  public minValue = 0;
  public maxValue = 100;

  @ViewChild('checklistDataWrapper') public checklistDataWrapperComponent: LcDataWrapperComponent;
  public checklistDataWrapperSettings: LcDataWrapperSettings = {
    id: 'checklistDataWrapper',
    title: 'Project Checklist',
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'dateSortValue'
    },
    dataFields: [
      {name: 'checklistFields.checklistDescription', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'checklistFields.checklistStatus', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'checklistFields.checklistDate', label: 'Date', dataType: 'date', sortable: false, filterable: true, exportable: true},
      {name: 'dateSortValue', label: 'Date', sortable: true, filterable: false, exportable: false}
    ],
    showRefresh: true,
    showExport: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true
  };
  public checklistPagingSelections: number[] = [10, 25, 50, 75, 100];

  @ViewChild('checklistTable', {static: true})
  public checklistTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('projectChecklistForm') public projectChecklistForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private projectLookupService: ProjectLookupService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.populateChecklist();
    }
  }
  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CHECKLIST_UPDATE)){
      this.canEditChecklist = true;
    }
    this.initCheckLists();
  }

  private initCheckLists() {
    // call populateChecklist() after getProjectChecklistDescription & getProjectChecklistStatus have returned
    this.getProjectChecklistDescription()
      .pipe(switchMap(_ => this.getProjectChecklistStatus()))
      .subscribe(_ => {
        this.populateChecklist();
      });
  }

  public setEditing(value: boolean) {
    this.editingChecklist = value;
    this.projectService.editingChanged$.next(value);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public populateChecklist() {
    this.loadingChecklist = true;
    this.checklistData = [];
    if (!this.utilService.isNullOrEmpty(this.project.checklists)) {
      this.project.checklists.forEach(checkList => {
        this.checklistData.push({
          checklistFields: checkList,
          dateSortValue: this.datePipe.transform(checkList.checklistDate, ContentConstants.FORMAT_DATE) + ' - ' + checkList.checklistStatus
        });
      });
    }
    if (this.checklistDataWrapperComponent) {
      this.checklistDataWrapperComponent.populateDataList(this.checklistData);
    }
    this.loadingChecklist = false;
  }

  public addProjectChecklist() {
    this.collapsed = false;

    if (!this.checklistToEdit) {
      this.checklistToEdit = [];
    }
    this.newChecklistToEdit = this.utilService.deepCopy(this.checklistToEdit);
    const newChecklist: ProjectChecklist = new ProjectChecklist();
    newChecklist.isNewRecord = true;
    newChecklist.checklistStatus = 'Pending';
    newChecklist.checklistDate = new Date();
    this.newChecklistToEdit.splice(0, 0, newChecklist);
    this.checklistToEdit = this.utilService.deepCopy(this.newChecklistToEdit);

  }

  public removeProjectChecklist(index: number) {
    if (!this.utilService.isNullOrEmpty(this.checklistToEdit[index])) {
      this.checklistToEdit.splice(index, 1);
      this.duplicateError = null;
    }
  }

  public editProjectChecklist() {
    if (!this.utilService.isNullOrEmpty(this.project.checklists)) {
      this.checklistToEdit = this.utilService.deepCopy(this.project.checklists);
    }
    if (this.checklistToEdit.length === 0) {
      this.addProjectChecklist();
    }
    this.setEditing(true);
  }

  public cancelEditProjectChecklist() {
    this.setEditing(false);
    this.duplicateError = null;
    this.populateChecklist();
  }

  public saveProjectChecklist() {
    if (this.duplicateError !== null) {
      this.notificationService.errorMsg(this.duplicateError + ' has already been selected for this project');
    } else {
      if (this.projectChecklistForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectChecklistForm));
      } else {
        for (let i = 0; i < this.checklistToEdit.length; i++) {
          if (this.checklistToEdit[i].isMarkedForDelete) {
            this.checklistToEdit.splice(i, 1);
          }
        }
        this.projectService.saveProjectChecklist(this.checklistToEdit, this.project.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(project => this.setEditing(false));
      }
    }
  }

  public getProjectChecklistDescription(): Observable<string[]> {
    if (this.utilService.isArrayNullOrEmpty(this.checklistDescriptionList)) {
      this.loadingChecklistDescriptionList = true;
      return this.projectLookupService.getProjectChecklistDescription()
        .pipe(
          tap(result => {
            this.checklistDescriptionList = result.sort();
            this.loadingChecklistDescriptionList = false;
          }),
          takeUntil(this.destroy$)
        );
    } else {
      return of([]);
    }
  }

  public getProjectChecklistStatus(): Observable<string[]> {
    if (this.utilService.isArrayNullOrEmpty(this.checklistStatusList)) {
      this.loadingChecklistStatusList = true;
      return this.projectLookupService.getProjectChecklistStatus()
        .pipe(
          tap(result => {
            this.checklistStatusList = result.sort();
            this.loadingChecklistStatusList = false;
          }),
          takeUntil(this.destroy$),
        );
    } else {
      return of([]);
    }
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.checklistData = allData || [];
  }

  public onRefreshChecklist(): void {
    this.checklistDataWrapperComponent.filterText = '';
    this.populateChecklist();
  }
}

