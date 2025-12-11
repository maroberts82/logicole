import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {RequirementLookupApiService} from '../../../../services/requirements-lookup-api.service';
import {RequirementType} from '../../../../requirements/models/requirement-type.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component( {
  selector: 'lc-requirement-type',
  templateUrl: './requirement-type.component.html',
  styles: []
})

export class RequirementTypeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Requirement Type';
  public loadingData: boolean = false;
  public lookups: Array<RequirementType>;
  public editLookups: Array<RequirementType>;
  public editRow: RequirementType = null;
  public lookup: RequirementType = null;
  public lookupForDeletion: RequirementType = new RequirementType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public requirementTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_REQUIREMENTS_UPDATE;

  @ViewChild('messageBox', { static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('requirementTypeLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Requirement Type',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'code'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'requirementTypeLookups',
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

   public dataDisplayUpdated(data: RequirementType[]): void {
     this.lookups = data || [];
   }

   public trackLookups(index: number, record: RequirementType) {
     return record.id;
   }

   public isEditingThisRow(record: RequirementType): boolean {
     return this.editRow && this.editRow.id === record.id;
   }

   public isEditingAnyRow(): boolean {
     return this.editRow !== null;
   }

   public editClicked(record: RequirementType): void {
     this.editRow = record;
     this.editLookups = this.lookups.map(obj => new RequirementType(obj));
   }

   public saveClicked(lookup: RequirementType): void {
     this.saveLookup(lookup);
   }

   public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
   }

   public getAllLookups(): void {
     this.loadingData = true;
     this.requirementLookupApiService.getAllRequirementTypes()
       .pipe(takeUntil(this.destroy$))
       .subscribe(lookups => {
         this.lookups = lookups;
         this.checkManagedByNulls();
         this.populateDataWrapper();
         this.loadingData = false;
       });
   }

   public saveLookup(lookup: RequirementType): void {
     this.loadingData = true;
     this.requirementLookupApiService.updateRequirementType(lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.editRow = null;
         this.editLookups = null;
         this.loadingData = false;
       });
   }

   public setDeletionLookup(lookup: RequirementType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
   }

   public confirmDeletion(value){
     if (value === 'Yes') {
       this.deleteLookup(this.lookupForDeletion);
     } else {
       this.lookupForDeletion = new RequirementType();
     }
   }

   public deleteLookup(record: RequirementType) {
     this.loadingData = true;
     this.requirementLookupApiService.deleteRequirementType(record.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public ngOnDestroy(): void {
     this.destroy$.next(true);
     this.destroy$.complete();
   }

   public addLookup() {
     this.lookup = new RequirementType();
   }

   public addingLookup(): boolean {
     return this.lookup === null;
   }

   public saveNewLookup() {
     this.loadingData = true;
     this.requirementLookupApiService.createRequirementType(this.lookup)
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

