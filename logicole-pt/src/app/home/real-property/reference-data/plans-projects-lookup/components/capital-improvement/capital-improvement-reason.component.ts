import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CapitalImprovementReasonRef} from '../../../../project/models/capital-improvement-reason-ref.model';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-capital-improvement',
  templateUrl: './capital-improvement-reason.component.html'
})
export class CapitalImprovementReasonComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Capital Improvement';
  public loadingData: boolean = false;
  public lookups: Array<CapitalImprovementReasonRef>;
  public editLookups: Array<CapitalImprovementReasonRef>;
  public editRow: CapitalImprovementReasonRef = null;
  public lookup: CapitalImprovementReasonRef = null;
  public lookupForDeletion: CapitalImprovementReasonRef = new CapitalImprovementReasonRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public capitalImprovementPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_PLAN_MANAGEMENT_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('capitalImprovementLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Capital Improvement',
    dataFields: [
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Description', fieldName: 'description'},
        {header: 'Code', fieldName: 'Code'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'capitalImprovementLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };


  constructor(private projectLookupService: ProjectLookupService,
              private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
  }

  public trackLookups(index: number, record: CapitalImprovementReasonRef) {
    return record.id;
  }

  public isEditingThisRow(record: CapitalImprovementReasonRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: CapitalImprovementReasonRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new CapitalImprovementReasonRef(obj));
  }

  public saveClicked(lookup: CapitalImprovementReasonRef): void {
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
    this.projectLookupService.getCapitalImprovementReasons()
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

  public dataDisplayUpdated(data: CapitalImprovementReasonRef[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: CapitalImprovementReasonRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new CapitalImprovementReasonRef();
    }
  }

  public deleteLookup(record: CapitalImprovementReasonRef) {
    this.loadingData = true;
    this.projectLookupService.deleteCapitalImprovementReason(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: CapitalImprovementReasonRef): void {
    this.loadingData = true;
    this.projectLookupService.updateCapitalImprovementReason(lookup)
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
    this.lookup = new CapitalImprovementReasonRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.projectLookupService.addCapitalImprovementReason(this.lookup)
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
    return `Are you sure you want to delete ${this.lookupForDeletion.description}`;
  }


}
