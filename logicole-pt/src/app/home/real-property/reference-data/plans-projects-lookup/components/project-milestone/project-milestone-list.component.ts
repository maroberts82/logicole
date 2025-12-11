import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MilestoneRef} from '../../../../project/models/milestone-ref.model';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {takeUntil} from 'rxjs/operators';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-project-milestone-list',
  templateUrl: './project-milestone-list.component.html'
})
export class ProjectMilestoneListComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Milestone';
  public loadingData: boolean = false;
  public lookups: Array<MilestoneRef>;
  public editLookups: Array<MilestoneRef>;
  public editRow: MilestoneRef = null;
  public lookup: MilestoneRef = null;
  public lookupForDeletion: MilestoneRef = new MilestoneRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public projectMilestonePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_PLAN_MANAGEMENT_UPDATE;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('milestoneLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Milestone',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'Code'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'milestoneLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private projectLookupService: ProjectLookupService,
              private loginService: LoginService) {
  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public trackLookups(index: number, record: MilestoneRef) {
    return record.id;
  }

  public isEditingThisRow(record: MilestoneRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: MilestoneRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new MilestoneRef(obj));
  }

  public saveClicked(lookup: MilestoneRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.projectLookupService.getProjectMilestones()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: MilestoneRef[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: MilestoneRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new MilestoneRef();
    }
  }

  public deleteLookup(record: MilestoneRef) {
    this.loadingData = true;
    this.projectLookupService.deleteProjectMilestone(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: MilestoneRef): void {
    this.loadingData = true;
    this.projectLookupService.updateProjectMilestone(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.loadingData = false;
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new MilestoneRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.projectLookupService.addProjectMilestone(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe((value) => {
        this.lookup = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public cancelSaveNewLookup() {
    this.lookup = null;
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.code}`;
  }


}
