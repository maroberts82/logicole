import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {LoginService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {ProjectType} from '../../../../project/models/project-type.model';

@Component({
  selector: 'lc-rpir-project-type',
  templateUrl: './rpir-project-type.component.html'
})
export class RpirProjectTypeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Government Agency Project Type';
  public loadingData: boolean = false;
  public lookups: ProjectType[];
  public editLookups: ProjectType[];
  public editRow: ProjectType = null;
  public lookup: ProjectType = null;
  public lookupForDeletion: ProjectType = new ProjectType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public projectTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_PLAN_MANAGEMENT_UPDATE;
  public userCurrentNodeRefId: string = '';

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    modalSize: 'medium'
  };

  @ViewChild('projectTypeLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Government Agency Project Type',
    dataFields: [
      {name: 'type', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'rpirProjectTypeLookups',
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
    this.userCurrentNodeRefId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    this.getAllLookups();
  }

  public trackLookups(index: number, record: ProjectType) {
    return record.id;
  }

  public editClicked(record: ProjectType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ProjectType(obj));
  }

  public saveClicked(lookup: ProjectType): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.projectLookupService.getProjectTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups.filter(type => type.isRpir).map(type => new ProjectType(type));
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: ProjectType[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: ProjectType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ProjectType();
    }
  }

  public deleteLookup(record: ProjectType) {
    this.loadingData = true;
    this.projectLookupService.deleteProjectType(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: ProjectType): void {
    this.loadingData = true;
    this.projectLookupService.updateProjectType(lookup)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.loadingData = false;
        })
      )
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new ProjectType();
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.projectLookupService.addProjectType({...this.lookup, isRpir: true})
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.getAllLookups();
          this.loadingData = false;
        })
      )
      .subscribe(_ => {
        this.lookup = null;
      });

  }

  public cancelSaveNewLookup() {
    this.lookup = null;
  }
}
