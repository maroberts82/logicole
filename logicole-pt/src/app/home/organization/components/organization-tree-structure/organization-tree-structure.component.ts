import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {IOrgTypeRefSelection, Organization, OrganizationTypeReference} from '@lc-app-models';
import {OrganizationService} from '../../services/organization.service';
import {Subject} from 'rxjs';
import {map, takeUntil} from 'rxjs/operators';
import {OrganizationTreeStructure} from '../../../../models/organization-tree-structure.model';
import {UtilService} from '../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-organization-tree-structure',
  templateUrl: './organization-tree-structure.component.html'
})
export class OrganizationTreeStructureComponent implements OnInit, OnDestroy, OnChanges {


  private destroy$: Subject<boolean> = new Subject<boolean>();

  private _edit: boolean = false;
  private _add: boolean = false;

  public get add(): boolean {
    return this._add;
  }

  public get edit(): boolean {
    return this._edit;
  }

  @ViewChild('newEditStructuresForm') public newEditStructuresForm: NgForm;


  @Input() public organization: Organization;
  @Input() public editServices: boolean;

  public organizationTreeStructures: Array<OrganizationTreeStructure>;

  public orgTypeSelections: Array<IOrgTypeRefSelection> = [];

  public selectableOrgTypes: Array<IOrgTypeRefSelection> = [];

  public organizationTreeStructure: OrganizationTreeStructure;


  constructor(private organizationService: OrganizationService,
              private utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes.organization) {
      this.cancelAddEditTreeStructure();
      this.loadData();
    }
  }

  public ngOnInit() {
    this.loadData();
  }

  private loadData() {
    // TODO what about where / when no structure has been assigned?
    if (this.organization) {
      this.organizationService.getOrganizationTreeStructures(this.organization.id)
        .pipe(
          map(structures => structures.map(s => {
            return {
              id: s.id,
              organizationRef: s.organizationRef,
              organizationTypeRef: this.convertTypeReference(s.organizationTypeRef),
              allowChildOrgTypeRefs: this.convertTypeReferences(s.allowChildOrgTypeRefs)
            };
          }))
        ).subscribe( structures => {
         this.organizationTreeStructures = structures;
      });

    }
    this.getAllOrgTypeSelections();
  }

  private getAllOrgTypeSelections() {
    this.organizationService.getAllNonRootOrganizationTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((types: Array<OrganizationTypeReference>) => {
        this.orgTypeSelections = types.map(t => {
          return new OrganizationTypeReference(t);
        });
      });
  }

  private convertTypeReferences(childTypes: Array<OrganizationTypeReference>): Array<OrganizationTypeReference> {
    const newChildTypes: Array<OrganizationTypeReference> = [];
    childTypes.forEach(c => {
      newChildTypes.push(this.convertTypeReference(c));
    });
    return newChildTypes;
  }

  private convertTypeReference(typeRef: OrganizationTypeReference):  OrganizationTypeReference {
    return new OrganizationTypeReference(typeRef);
  }



  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public trackOrganizationStructure(index: number, structure: OrganizationTreeStructure) {
    return structure.id;
  }

  public trackAllowedChildTypes(index: number, childType: OrganizationTypeReference) {
    return childType.id;
  }

  public hasAllowedChildTypes(structure: OrganizationTreeStructure): boolean {
    return structure != null && structure.allowChildOrgTypeRefs && structure.allowChildOrgTypeRefs.length > 0;
  }

  public get hasTreeStructures(): boolean {
    return this.organizationTreeStructures && this.organizationTreeStructures.length > 0;
  }

  public get addEdit(): boolean {
    return this._add || this._edit;
  }

  public goToStructureDetails(structure: OrganizationTreeStructure) {
    this._edit = true;
    this.organizationTreeStructure = structure;
  }

  public addTreeStructure() {
    this.organizationTreeStructure = new OrganizationTreeStructure();
    this.organizationTreeStructure.organizationRef = Organization.getRef(this.organization.id, this.organization.name,
      this.organization.organizationIdentifier, this.organization.ancestry);
    this.selectableOrgTypes = [];
    this.selectableOrgTypes = this.getUnusedOrganizationTreeStructureTypes();
    this._add = true;
  }

  public cancelAddEditTreeStructure() {
   this.clearFormAddEdit();
  }

  public submitTreeStructure() {
    if (this.newEditStructuresForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newEditStructuresForm));
    } else {
      if (this.edit && (!this.utilService.isNullOrEmpty(this.organizationTreeStructure.id))) {
        this.organizationService.updateOrganizationTreeStructure(this.organizationTreeStructure)
          .pipe(takeUntil(this.destroy$))
          .subscribe(s => {
            this.organizationTreeStructure = s;
            this.clearFormAddEdit();
          });
      } else {
        this.organizationService.createOrganizationTreeStructure(this.organizationTreeStructure)
          .pipe(takeUntil(this.destroy$))
          .subscribe(s => {
            this.organizationTreeStructure = s;
            this.clearFormAddEdit();
            this.loadData();
          });
      }
    }
  }


  private clearFormAddEdit() {
    this._add = false;
    this._edit = false;
  }


  public get addEditText(): string  {
    return this._add ? 'Add' : 'Edit';
  }

  public deleteTreeStructure(structure: OrganizationTreeStructure) {
    this.organizationService.deleteOrganizationTreeStructure(structure.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(s => {
        this.loadData();
      });
  }

  private getUnusedOrganizationTreeStructureTypes(): Array<IOrgTypeRefSelection> {
    const selectableOrganizationTypeReferences: Array<IOrgTypeRefSelection> = [];
    this.orgTypeSelections.forEach(orgRef => {
      const index: number = this.organizationTreeStructures.findIndex(s =>
        s.organizationTypeRef.id === orgRef.value.id
      );
      if (index < 0) {
        selectableOrganizationTypeReferences.push(orgRef);
      }
    });
    return selectableOrganizationTypeReferences;
  }



}
