import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {RequirementLookupApiService} from '../../../../services/requirements-lookup-api.service';
import {RequirementExecutionMethod} from '../../../../requirements/models/requirement-execution-method.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component( {
  selector: 'lc-requirement-execution-method',
  templateUrl: './requirement-execution-method.component.html',
  styles: []
})

export class RequirementExecutionMethodComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Requirement Execution Method';
  public loadingData: boolean = false;
  public lookups: Array<RequirementExecutionMethod>;
  public editLookups: Array<RequirementExecutionMethod>;
  public editRow: RequirementExecutionMethod = null;
  public lookup: RequirementExecutionMethod = null;
  public lookupForDeletion: RequirementExecutionMethod = new RequirementExecutionMethod();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public requirementExecutionPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_REQUIREMENTS_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('requirementExecutionMethodLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Requirement Execution Method',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'code'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'requirementExecutionMethodLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private requirementLookupApiService: RequirementLookupApiService, private loginService: LoginService) { }

   public ngOnInit() {
     this.getAllLookups();
   }

   public populateDataWrapper() {
     this.lookupWrapperComponent.populateDataList(this.lookups);
   }

   public dataDisplayUpdated(data: RequirementExecutionMethod[]): void {
     this.lookups = data || [];
   }

   public trackLookups(index: number, record: RequirementExecutionMethod) {
     return record.id;
   }

   public isEditingThisRow(record: RequirementExecutionMethod): boolean {
     return this.editRow && this.editRow.id === record.id;
   }

   public isEditingAnyRow(): boolean {
     return this.editRow !== null;
   }

   public editClicked(record: RequirementExecutionMethod): void {
     this.editRow = record;
     this.editLookups = this.lookups.map(obj => new RequirementExecutionMethod(obj));
   }

   public saveClicked(lookup: RequirementExecutionMethod): void {
     this.saveLookup(lookup);
   }

   public cancelClicked(): void {
     this.lookups = this.editLookups;
     this.editRow = null;
   }

   public getAllLookups(): void {
     this.loadingData = true;
     this.requirementLookupApiService.getAllRequirementExecutionMethods()
       .pipe(takeUntil(this.destroy$))
       .subscribe(lookups => {
         this.lookups = lookups;
         this.checkManagedByNulls();
         this.populateDataWrapper();
         this.loadingData = false;
       });
   }

   public saveLookup(lookup: RequirementExecutionMethod): void {
     this.loadingData = true;
     this.requirementLookupApiService.updateRequirementExecutionMethod(lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe(_ => {
         this.editRow = null;
         this.editLookups = null;
         this.loadingData = false;
       });
   }

   public setDeletionLookup(lookup: RequirementExecutionMethod) {
     this.lookupForDeletion = lookup;
     this.messageBox.showDialog();
   }

   public confirmDeletion(value){
     if (value === 'Yes') {
       this.deleteLookup(this.lookupForDeletion);
     } else {
       this.lookupForDeletion = new RequirementExecutionMethod();
     }
   }

   public deleteLookup(record: RequirementExecutionMethod) {
     this.loadingData = true;
     this.requirementLookupApiService.deleteRequirementExecutionMethod(record.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe(_ => {
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public ngOnDestroy(): void {
     this.destroy$.next(true);
     this.destroy$.complete();
   }

   public addLookup() {
     this.lookup = new RequirementExecutionMethod();
   }

   public addingLookup(): boolean {
     return this.lookup === null;
   }

   public saveNewLookup() {
     this.loadingData = true;
     this.requirementLookupApiService.createRequirementExecutionMethod(this.lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe( (val) => {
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

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUserProfileNodeRefId();
  }

  private checkManagedByNulls() {
    if (this.lookups != null) {}
      this.lookups.forEach((lookup) => {
        if (lookup.managedByNodeRef === null) {
          lookup.managedByNodeRef = new OrganizationRef();
        }
      });
  }
}

