import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {OccupantSummary} from '../../../models/occupant-summary.model';
import {Occupant} from '../../../models/occupant.model';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {SpaceApiService} from '../../../../services/space-api.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-occupancy',
  templateUrl: './space-occupancy.component.html',
  styles: []
})
export class SpaceOccupancyComponent implements OnInit, OnDestroy {

  @Input() public newRoom: boolean = false;

  public collapsed: boolean = false;
  public roomOccupancyEdit: Array<OccupantSummary> = [];
  public editingOccupancies: boolean = false;
  public minValue = 1;
  public maxValue = 99;
  public totalSharedSpace = 100;
  public totalSharedOccupantSpace: number = 0;
  public warningMessage: string = 'Warning : Primary no longer claims the greatest % of shared space.';

  public loadingDepartments: boolean;
  public occupantList: Occupant[] = [];
  public departmentList: any[] = [];

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private spaceApiService: SpaceApiService,
              public spaceService: SpaceService,
              private permissionService: PermissionService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_OCCUPANCY_UPDATE)){
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      if (!this.roomOccupancyEdit) {
        this.roomOccupancyEdit = [];
      }
      if (this.spaceService.addingNewSpaceLikeSelectedSpace) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.editRoomOccupancies();
      } else {
        const roomOccupant = new OccupantSummary();
        roomOccupant.isPrimary = true;
        roomOccupant.sharedSpace = 100;
        this.roomOccupancyEdit.push(roomOccupant);
        this.occupantSharedSpace_QuantityChange();
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addRoomOccupancy(): void {
    this.collapsed = false;

    if (!this.roomOccupancyEdit) {
      this.roomOccupancyEdit = [];
    }
    const roomOccupant = new OccupantSummary();
    roomOccupant.isNewRecord = true;
    this.roomOccupancyEdit.push(roomOccupant);
  }

  public cancelRoomOccupancyEdit(): void {
    this.setEditing(false);
    this.roomOccupancyEdit = [];
    this.totalSharedSpace = 100;
  }

  public editRoomOccupancies(): void {
    this.collapsed = false;
    this.roomOccupancyEdit = [];

    const isClone: boolean = this.spaceService.addingNewSpaceLikeSelectedSpace;

    this.roomOccupancyEdit = this.spaceService.selectedRoom.retrievedOccupants
      .filter(occupant => !isClone || (isClone && occupant.isPrimary))
      .map(occupant => new OccupantSummary({
          ...occupant,
          selectedDepartment: occupant.departmentId + ' - ' + occupant.departmentName,
          selectedCustomer: occupant.customerId + ' - ' + occupant.customerName,
          sharedSpace: isClone ? 100 : occupant.sharedSpace
        })
      );

    this.loadDepartments(this.roomOccupancyEdit[0].siteRef.id);

    this.setEditing(true);
  }

  public isValid(): boolean {
    let valid: boolean = false;

    if (this.roomOccupancyEdit.length === 0) {
      this.notificationService.errorMsg('Must have a least one occupant');
    } else if (this.hasMissingOrganization()) {
      this.notificationService.errorMsg('All occupants must have an Service');
    } else if (!this.hasPrimaryOccupant()) {
      this.notificationService.errorMsg('One occupant must have a Primary');
    } else if (this.roomHasDuplicateOccupants()) {
      this.notificationService.errorMsg('Occupants must be unique and cannot contain duplicates');
    } else if (this.totalSharedSpace !== 100) {
      this.notificationService.errorMsg('Total Occupied must equal 100%');
    } else if (this.hasZeroSharedSpace()) {
      this.notificationService.errorMsg('% Occupied must be greater than zero');
    } else {
      valid = true;
    }
    return valid;
  }

  private hasPrimaryOccupant(): boolean {
    let hasPrimary: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit)) {
      for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
        if (this.roomOccupancyEdit[i].isPrimary === true) {
          hasPrimary = true;
          break;
        }
      }
    }
    return hasPrimary;
  }

  private hasMissingOrganization(): boolean {
    let hasMissingOrganization: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit)) {
      for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
        if (this.roomOccupancyEdit[i].occupantId === null || this.roomOccupancyEdit[i].occupantId === '') {
          hasMissingOrganization = true;
          break;
        }
      }
    }
    return hasMissingOrganization;
  }

  private roomHasDuplicateOccupants(): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit)) {
      for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
        isDuplicate = this.checkDuplicateOccupant(i, this.roomOccupancyEdit[i].occupantId);
        if (isDuplicate) {
          break;
        }
      }
    }
    return isDuplicate;
  }

  private checkDuplicateOccupant(index: number, occupantId: string = null): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(occupantId)) {
      for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
        if (i !== index && this.roomOccupancyEdit[i].occupantId === occupantId) {
          isDuplicate = true;
          break;
        }
      }
    }
    return isDuplicate;
  }

  private hasZeroSharedSpace(): boolean {
    let isZero: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit)) {
      for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
        if (this.roomOccupancyEdit[i].sharedSpace === 0) {
          isZero = true;
          break;
        }
      }
    }
    return isZero;
  }

  public removeRoomOccupancy(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit[index])) {
      if (this.roomOccupancyEdit[index].isNewRecord) {
        this.deleteRoomOccupancy(index);
      } else {
        this.roomOccupancyEdit[index].isMarkedForDelete = true;
      }
    }
  }

  private deleteRoomOccupancy(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomOccupancyEdit[index])) {
      this.roomOccupancyEdit.splice(index, 1);
      this.occupantSharedSpace_QuantityChange();
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.roomOccupancyEdit.length - 1; i >= 0; i--) {
      if (this.roomOccupancyEdit[i].isMarkedForDelete) {
        this.deleteRoomOccupancy(i);
      }
    }
  }

  public occupantDepartmentChanged(event, index: number) {
    if (event) {
      this.roomOccupancyEdit[index].departmentId = event.departmentId;
      this.roomOccupancyEdit[index].departmentName = event.departmentName;
    } else {
      this.roomOccupancyEdit[index].departmentId = null;
      this.roomOccupancyEdit[index].departmentName = null;
    }

    this.roomOccupancyEdit[index].customerId = null;
    this.roomOccupancyEdit[index].customerName = null;
    this.roomOccupancyEdit[index].meprsCode = null;
    this.roomOccupancyEdit[index].officeSymbol = null;
    this.roomOccupancyEdit[index].selectedCustomer = null;

    this.loadCustomerList(this.roomOccupancyEdit[index]);
  }

  public occupantCustomerChanged(event, index: number) {
    if (event) {
      this.roomOccupancyEdit[index].occupantId = event.occupantId;
      this.roomOccupancyEdit[index].customerId = event.customerId;
      this.roomOccupancyEdit[index].customerName = event.customerName;
      this.roomOccupancyEdit[index].meprsCode = event.meprsCode;
      this.roomOccupancyEdit[index].officeSymbol = event.officeSymbol;
    } else {
      this.roomOccupancyEdit[index].occupantId = null;
      this.roomOccupancyEdit[index].customerId = null;
      this.roomOccupancyEdit[index].customerName = null;
      this.roomOccupancyEdit[index].meprsCode = null;
      this.roomOccupancyEdit[index].officeSymbol = null;
    }

    if (this.newRoom && this.roomOccupancyEdit[index].isPrimary) {
      this.roomOccupancyEdit[index].sharedSpace = 100;
    } else if (!this.roomOccupancyEdit[index].isPrimary) {
      this.roomOccupancyEdit[index].sharedSpace = 0;    // Automatically calculate in BT after save
      this.roomOccupancyEdit[index].sharedRoomSize = 0; // Automatically calculate in BT after save
    }
    if (this.roomHasDuplicateOccupants()) {
      this.notificationService.errorMsg('Occupants must be unique and cannot contain duplicates');
    }
  }

  public occupantSharedSpace_QuantityChange() {
    this.setTotalSharedOccupantSpace();
    this.setPrimaryOccupantSharedSpace();
    this.setShowWarning();
    this.setOccupantSharedRoomSize();
    this.setTotalSharedSpace();
  }

  private setTotalSharedOccupantSpace() {
    this.totalSharedOccupantSpace = 0;
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      if (!this.roomOccupancyEdit[i].isPrimary) {
        this.totalSharedOccupantSpace += this.roomOccupancyEdit[i].sharedSpace;
      }
    }
    // this.logger.debug(`setTotalSharedOccupantSpace() this.totalSharedOccupantSpace: ${JSON.stringify(this.totalSharedOccupantSpace)}`);
  }

  private setPrimaryOccupantSharedSpace() {
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      if (this.roomOccupancyEdit[i].isPrimary) {
        this.roomOccupancyEdit[i].sharedSpace = (this.totalSharedOccupantSpace >= 100) ? 0 : 100 - this.totalSharedOccupantSpace;
        break;
      }
    }
  }

  private setShowWarning() {
    this.spaceService.selectedRoom.showPrimaryOccupantWarning = false;
    let primarySharedSpace: number = 0;
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      if (this.roomOccupancyEdit[i].isPrimary) {
        primarySharedSpace = this.roomOccupancyEdit[i].sharedSpace;
        break;
      }
    }
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      if (!this.roomOccupancyEdit[i].isPrimary && (this.roomOccupancyEdit[i].sharedSpace >= primarySharedSpace)) {
        this.spaceService.selectedRoom.showPrimaryOccupantWarning = true;
      }
    }
  }

  private setOccupantSharedRoomSize() {
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      this.roomOccupancyEdit[i].sharedRoomSize = (this.spaceService.selectedRoom.measurement.size * (this.roomOccupancyEdit[i].sharedSpace / 100));
    }
  }

  private setTotalSharedSpace() {
    this.totalSharedSpace = 0;
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      this.totalSharedSpace += this.roomOccupancyEdit[i].sharedSpace;
    }
  }

  public save() {
    if (this.isValid()) {
      this.deleteAnyMarkedForDelete();
      this.updateRoomOccupancy(this.spaceService.selectedRoom.id, this.roomOccupancyEdit);
    }
  }

  public loadDepartments(siteId: string) {
    this.loadingDepartments = true;
    this.departmentList = [];
    this.spaceApiService.getActiveOccupantsBySite(siteId)
      .pipe(
        tap(() => {
          this.loadingDepartments = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(occupants => {
        this.occupantList = occupants;

        for (let i = 0; i < occupants.length; i++) {
          const occupant: Occupant = occupants[i];
          let needsAdded: boolean = true;
          for (let j: number = 0; j < this.departmentList.length; j++) {
            if (this.departmentList[j].departmentId === occupant.departmentId) {
              needsAdded = false;
            }
          }

          if (needsAdded) {
            this.departmentList.push({
              optionValue: occupant.departmentId + ' - ' + occupant.departmentName,
              departmentId: occupant.departmentId,
              departmentName: occupant.departmentName
            });
          }
        }

        this.departmentList = this.stringArrayCaseInsensitiveSortPipe.transform(this.departmentList, 'departmentId');

        for (let i: number = 0; i < this.roomOccupancyEdit.length; i++) {
          this.loadCustomerList(this.roomOccupancyEdit[i]);
        }
      });
  }

  private loadCustomerList(occupantSummary: OccupantSummary): void {
    occupantSummary.customerList = [];

    for (let i = 0; i < this.occupantList.length; i++) {
      const occupant: Occupant = this.occupantList[i];
      let needsAdded: boolean = true;
      for (let j: number = 0; j < occupantSummary.customerList.length; j++) {
        if (occupantSummary.customerList[j].customerId === occupant.customerId) {
          needsAdded = false;
        }
      }

      if (needsAdded && this.occupantList[i].departmentId === occupantSummary.departmentId) {
        occupantSummary.customerList.push({
          optionValue: occupant.customerId + ' - ' + occupant.customerName,
          occupantId: occupant.id,
          departmentId: occupant.departmentId,
          departmentName: occupant.departmentName,
          customerId: occupant.customerId,
          customerName: occupant.customerName,
          meprsCode: occupant.meprsCode,
          officeSymbol: occupant.officeSymbol
        });
      }
    }

    occupantSummary.customerList = this.stringArrayCaseInsensitiveSortPipe.transform(occupantSummary.customerList, 'customerName');
  }

  private updateRoomOccupancy(roomId: string, occupants: OccupantSummary[]) {
    this.spaceService.updateRoomOccupancy(roomId, occupants).pipe(takeUntil(this.destroy$)).subscribe(room => {
      this.notificationService.successMsg('Room Occupancies saved');
      this.spaceService.displayCategoryValues(room);
      this.setEditing(false);
      this.spaceService.refreshSpaceManagementDataRequired$.next(true);
    });
  }

  private setEditing(value: boolean) {
    this.editingOccupancies = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}

