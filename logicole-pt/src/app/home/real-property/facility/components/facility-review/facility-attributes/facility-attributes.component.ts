import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {FacilityAttributeRef} from '../../../../models/facility-attribute-ref.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {FacilityAttribute} from '../../../../models/facility-attribute.model';
import {OrganizationRef} from '@lc-app-models';

interface FacilityAttributeEdit {
  facilityAttributeRef: FacilityAttributeRef;
  managedByNodeRef: OrganizationRef,
  isMarkedForDelete: boolean;
  isNewRecord: boolean;
}

@Component({
  selector: 'lc-facility-attributes',
  templateUrl: './facility-attributes.component.html'
})
export class FacilityAttributesComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  public collapsed: boolean = false;
  public editingAttributes: boolean = false;

  public facilityAttributeEdit: FacilityAttributeEdit[] = [];

  public attributeList: FacilityAttributeRef[] = [];
  public facilityAttributes: FacilityAttribute[] = [];
  public isLoadingAttributeList: boolean;

  public canEdit: boolean = false;

  @ViewChild('facilityAttributeForm') public facilityAttributeForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ATTRIBUTE_EDIT)){
      this.canEdit = true;
    }
    this.getAttributeList();

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getAttributeList() {
    if (this.attributeList.length === 0) {
      this.isLoadingAttributeList = true;
      this.realPropertyLookupService.getFacilityAttributes()
        .pipe(tap(() => {
            this.isLoadingAttributeList = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(codes => {
          this.facilityAttributes = this.utilService.sortByName(codes, 'code');
          this.facilityAttributes.forEach(attribute => {
            const ref: FacilityAttributeRef = new FacilityAttributeRef();
            ref.id = attribute.id;
            ref.code = attribute.code;
            ref.description = attribute.description;
            ref.managedByNodeRef = attribute.managedByNodeRef;
            this.attributeList.push(ref);
          })
          this.facilityService.selectedFacility.facilityAttributeList = this.utilService.sortByName(this.facilityService.selectedFacility.facilityAttributeList, 'code');
          this.facilityService.selectedFacility.facilityAttributeList.forEach(attribute => {
            attribute.managedByNodeRef = this.findManagedByNode(attribute);
          });
      });
    }
  }

  public findManagedByNode(facilityAttributeRef: FacilityAttributeRef): OrganizationRef{
    let ref: FacilityAttributeRef[];
    ref = this.attributeList.filter(attribute => attribute.code === facilityAttributeRef.code );
    return ref[0].managedByNodeRef;
  }

  public addFacilityAttribute(): void {
    this.collapsed = false;

    this.facilityAttributeEdit.splice(0, 0, {
      facilityAttributeRef: new FacilityAttributeRef(),
      managedByNodeRef: new OrganizationRef(),
      isMarkedForDelete: false,
      isNewRecord: true
    });
    this.facilityAttributeEdit = this.utilService.deepCopy(this.facilityAttributeEdit);
  }

  public cancelFacilityAttributeEdit(): void {
    this.setEditing(false);
    this.facilityAttributeEdit = [];
  }

  public editFacilityAttributes(): void {
    this.collapsed = false;
    this.facilityService.selectedFacility.facilityAttributeList.forEach(attribute => {

      const i: number = this.facilityAttributeEdit.push({
        facilityAttributeRef: this.utilService.deepCopy(attribute),
        managedByNodeRef: attribute.managedByNodeRef,
        isMarkedForDelete: false,
        isNewRecord: false
      });
    });

    this.setEditing(true);
  }

  public isValid(): boolean {
    let valid: boolean = false;
    if (this.checkFacilityHasDuplicateAttributes()) {
      this.notificationService.errorMsg('Attributes must be unique and cannot contain duplicates');
    } else {
      valid = true;
    }
    return valid;
  }

  private checkFacilityHasDuplicateAttributes(): boolean {
    if (!this.utilService.isNullOrEmpty(this.facilityAttributeEdit)) {
      for (let i = 0; i < this.facilityAttributeEdit.length; i++) {
        if (!this.facilityAttributeEdit[i].isMarkedForDelete) {
          if (this.facilityAttributeEdit.filter(r => r.facilityAttributeRef.code === this.facilityAttributeEdit[i].facilityAttributeRef.code).length > 1) {
            return true;
          }
        }
      }
    }
    return false;
  }

  public attributeValue_valueChanged(attribute: FacilityAttributeRef, facilityAttribute: FacilityAttributeEdit): void {
    facilityAttribute.facilityAttributeRef = new FacilityAttributeRef(attribute);
    if (attribute) {
      facilityAttribute.managedByNodeRef = attribute.managedByNodeRef;
    }
    if (facilityAttribute.facilityAttributeRef) {
      if (this.checkFacilityHasDuplicateAttributes()) {
        this.notificationService.errorMsg('Attributes must be unique and cannot contain duplicates');
      }
    }
  }

  public markForDelete(i: number) {
    if (!this.utilService.isNullOrEmpty(this.facilityAttributeEdit[i])) {
      if (this.facilityAttributeEdit[i].isNewRecord) {
        this.deleteRoomAttributes(i);
      } else {
        this.facilityAttributeEdit[i].isMarkedForDelete = true;
      }
    }
  }

  private deleteRoomAttributes(i: number) {
    if (!this.utilService.isNullOrEmpty(this.facilityAttributeEdit[i])) {
      this.facilityAttributeEdit.splice(i, 1);
    }
  }


  public save() {
    if (this.facilityAttributeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.facilityAttributeForm));
    } else {
      if (this.isValid()) {
        const facilityAttributesToSave: FacilityAttributeRef[] = [];
        this.facilityAttributeEdit.filter(attribute => !attribute.isMarkedForDelete).forEach(attribute => {
          const facilityAttributeRef = new FacilityAttributeRef;
          facilityAttributeRef.id = attribute.facilityAttributeRef.id;
          facilityAttributeRef.code = attribute.facilityAttributeRef.code;
          facilityAttributeRef.description = attribute.facilityAttributeRef.description;
          facilityAttributesToSave.push(facilityAttributeRef);
        });
        this.facilityService.updateFacilityAttributes(this.facilityService.selectedFacility.id, facilityAttributesToSave)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.facilityService.selectedFacility.facilityAttributeList = this.utilService.sortByName(result.facilityAttributeList, 'code');
            this.facilityService.selectedFacility.facilityAttributeList.forEach(attribute => {
              attribute.managedByNodeRef = this.findManagedByNode(attribute);
            });
            this.setEditing(false);
            this.facilityAttributeEdit = [];
          });
      }
    }
  }


  private setEditing(value: boolean) {
    this.editingAttributes = value;
    this.facilityService.editingAnyFacilitySection = value;
  }
}
