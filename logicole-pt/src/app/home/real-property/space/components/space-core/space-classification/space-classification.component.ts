import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {RoomClassification} from '../../../models/room-classification.model';
import {CategoryCode} from '../../../../models/category-code.model';
import {NotificationService} from '@lc-services/*';
import {LoggerService} from '@lc-logger-service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {NgControl, NgForm} from '@angular/forms';
import {RoomCodeDropdown} from '../../../models/room-code-dropdown.model';
import {SpaceType} from '../../../models/space-type.model';
import {SpaceTypeRef} from '../../../models/space-type-ref.model';
import {SpaceCode} from '../../../models/space-code.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {DmisIdRef} from '../../../../models/dmis-id-ref.model';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {CategoryCodeRef} from '../../../../models/category-code-ref.model';
import {FacCode} from '../../../../models/fac-code.model';

@Component({
  selector: 'lc-space-classification',
  templateUrl: './space-classification.component.html',
  styles: []
})
export class SpaceClassificationComponent implements OnInit, OnDestroy {

  @ViewChild('editRoomClassificationForm') public editRoomClassificationForm: NgForm;
  @ViewChild('selectedCatCode') public selectedCatCodeInput: NgControl;
  @Input() public newRoom: boolean = false;

  public collapsed: boolean = false;
  public roomClassificationEdit: RoomClassification;
  public editingClassification: boolean = false;

  public currentCodeList: Array<RoomCodeDropdown> = [];
  public designCodeList: Array<RoomCodeDropdown> = [];
  public currentRoomType: string = '';
  public currentCode: RoomCodeDropdown = new RoomCodeDropdown();
  public designRoomType: string = '';
  public designCode: RoomCodeDropdown = new RoomCodeDropdown();

  public loadingDmisIds: boolean = false;
  public dmisIdRefs: DmisIdRef[] = [];
  public dmisIdList: Array<any> = [];
  public selectedDmisId: string = '';

  public selectedCategoryCode: CategoryCode;

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public facilityCategoryName: string;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupApiService: RealPropertyLookupApiService,
              public spaceService: SpaceService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_CLASSIFICATION_UPDATE)) {
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      this.roomClassificationEdit = new RoomClassification();
      // when creating a new room/space from scratch, we explicitly set these required fields to null
      // so that their associated select validations work
      this.roomClassificationEdit.currentSpaceTypeRef = null;
      this.roomClassificationEdit.designSpaceTypeRef = null;
      this.selectedCategoryCode = null;
      if (this.spaceService.addingNewSpaceLikeSelectedSpace) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.editRoomClassificationInfo();
      }
    }
    this.initCurrentCodes(null);
    this.initDesignCodes(null);
    this.initDmisIds();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public initCurrentCodes(roomType: SpaceType): void {
    this.currentCodeList = [];
    if (!this.utilService.isNullOrEmpty(roomType)) {
      if (this.utilService.isNullOrEmpty(roomType.subtypes)) {
        roomType.subtypes = [];
      }
      for (let i: number = 0; i < roomType.subtypes.length; i++) {
        this.currentCodeList.push({
          optionValue: roomType.subtypes[i].code + ' - ' + roomType.subtypes[i].description,
          code: roomType.subtypes[i].code,
          roomType: roomType
        });
      }
    } else {
      this.currentCodeList = this.getAllRoomCodes();
    }

    this.currentCodeList.sort((currentCode1, currentCode2) => {
      return currentCode1.optionValue.localeCompare(currentCode2.optionValue);
    });
  }

  public initDesignCodes(roomType: SpaceType): void {
    this.designCodeList = [];
    if (!this.utilService.isNullOrEmpty(roomType)) {
      if (this.utilService.isNullOrEmpty(roomType.subtypes)) {
        roomType.subtypes = [];
      }
      for (let i: number = 0; i < roomType.subtypes.length; i++) {
        this.designCodeList.push({
          optionValue: roomType.subtypes[i].code + ' - ' + roomType.subtypes[i].description,
          code: roomType.subtypes[i].code,
          roomType: roomType
        });
      }
    } else {
      this.designCodeList = this.getAllRoomCodes();
    }

    this.designCodeList.sort((designCode1, designCode2) => {
      return designCode1.optionValue.localeCompare(designCode2.optionValue);
    });
  }

  public initDmisIds(): void {
    this.loadingDmisIds = true;

    this.spaceService.getFacilityAllocations().pipe(tap(() => {
      this.loadingDmisIds = false;
    }), takeUntil(this.destroy$)).subscribe(result => {
      this.dmisIdRefs = [];
      for (let i = 0; i < result.length; i++) {
        this.dmisIdRefs.push(result[i].dmisIdRef);
      }

      for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
        this.dmisIdList.push({
          optionValue: this.dmisIdRefs[i].dmisId + ' - ' + this.dmisIdRefs[i].facilityName,
          dmisId: this.dmisIdRefs[i].dmisId
        });
      }

      this.dmisIdList = this.spaceService.removeDuplicateDmisIds(this.dmisIdList);
      this.spaceService.dmisIdList = this.dmisIdList;
    });
  }

  public setCurrentRoomType(currentRoomType: SpaceType): void {
    // this.logger.debug(`setCurrentRoomType() currentRoomType: ${JSON.stringify(currentRoomType)}`);
    if (!this.utilService.isNullOrEmpty(currentRoomType)) {
      this.roomClassificationEdit.currentSpaceTypeRef = new SpaceTypeRef();
      this.roomClassificationEdit.currentSpaceTypeRef.id = currentRoomType.id;
      this.roomClassificationEdit.currentSpaceTypeRef.name = currentRoomType.name;

      this.currentCode = new RoomCodeDropdown();
      this.roomClassificationEdit.currentCode = '';
      this.initCurrentCodes(currentRoomType);

      // Default Design room type with the same Current room type when creating a new Room record
      if (this.newRoom && !this.utilService.isNullOrEmpty(currentRoomType.name)) {
        this.designRoomType = currentRoomType.name;
        this.setDesignRoomType(currentRoomType);
      }
    } else {
      this.currentCode = null;
      this.initCurrentCodes(null);
    }
  }

  public setCurrentCode(currentCode: RoomCodeDropdown): void {
    // this.logger.debug(`setCurrentCode() currentCode: ${JSON.stringify(currentCode)}`);
    if (!this.utilService.isNullOrEmpty(currentCode)) {
      this.roomClassificationEdit.currentCode = currentCode.code;

      // Back-fill Current Room Type
      if (currentCode.roomType) {
        this.currentRoomType = currentCode.roomType.name;
        this.roomClassificationEdit.currentSpaceTypeRef = new SpaceTypeRef();
        this.roomClassificationEdit.currentSpaceTypeRef.id = currentCode.roomType.id;
        this.roomClassificationEdit.currentSpaceTypeRef.name = currentCode.roomType.name;
        this.initCurrentCodes(currentCode.roomType);
      }

      // Default Design code with the same Current code when creating a new Room record
      if (this.newRoom && !this.utilService.isNullOrEmpty(currentCode.optionValue)) {
        this.designCode.optionValue = currentCode.optionValue;
        this.setDesignCode(currentCode);
      }
    }
  }


  public setDesignRoomType(designRoomType: SpaceType): void {
    // this.logger.debug(`setDesignRoomType() designRoomType: ${JSON.stringify(designRoomType)}`);
    if (!this.utilService.isNullOrEmpty(designRoomType)) {
      this.roomClassificationEdit.designSpaceTypeRef = new SpaceTypeRef();
      this.roomClassificationEdit.designSpaceTypeRef.id = designRoomType.id;
      this.roomClassificationEdit.designSpaceTypeRef.name = designRoomType.name;

      this.designCode = new RoomCodeDropdown();
      this.roomClassificationEdit.designCode = '';
      this.initDesignCodes(designRoomType);
    } else {
      this.roomClassificationEdit.designSpaceTypeRef = new SpaceTypeRef();
      this.designCode = new RoomCodeDropdown();
      this.roomClassificationEdit.designCode = '';
    }
  }

  public setDesignCode(designCode: RoomCodeDropdown): void {
    // this.logger.debug(`setDesignCode() designCode: ${JSON.stringify(designCode)}`);
    if (!this.utilService.isNullOrEmpty(designCode)) {
      this.roomClassificationEdit.designCode = designCode.code;

      // Back-fill Design Room Type
      if (designCode.roomType) {
        this.designRoomType = designCode.roomType.name;
        this.roomClassificationEdit.designSpaceTypeRef = new SpaceTypeRef();
        this.roomClassificationEdit.designSpaceTypeRef.id = designCode.roomType.id;
        this.roomClassificationEdit.designSpaceTypeRef.name = designCode.roomType.name;
        this.initDesignCodes(designCode.roomType);
      }
    }
  }

  public setDmisId(dmisId: any): void {
    // this.logger.debug(`setDmisId() dmisId: ${JSON.stringify(dmisId)}`);
    if (this.utilService.isNullOrEmpty(dmisId)) {
      this.roomClassificationEdit.dmisIdRef = new DmisIdRef();
    } else {
      if (typeof dmisId === 'string') {
        for (let i: number = 0; i < this.dmisIdList.length; i++) {
          if (this.dmisIdList[i].optionValue === dmisId) {
            dmisId = this.dmisIdList[i];
            break;
          }
        }
      }

      if (!this.utilService.isNullOrEmpty(this.dmisIdRefs)) {
        for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
          if (this.dmisIdRefs[i].dmisId === dmisId.dmisId) {
            this.roomClassificationEdit.dmisIdRef = this.dmisIdRefs[i];
            break;
          }
        }
      }
    }
  }

  public getRoomClassificationEdit() {
    if (!this.utilService.isNullOrEmpty(this.selectedCategoryCode)) {
      this.roomClassificationEdit.categoryCodeRef.id = this.selectedCategoryCode.id;
    }
    return this.roomClassificationEdit;
  }

  public editRoomClassificationInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.selectedCategoryCode = this.spaceService.selectedRoom.retrievedCategoryCode;
    this.currentRoomType = this.spaceService.selectedRoom.retrievedCurrentRoomType.name;
    this.designRoomType = this.spaceService.selectedRoom.retrievedDesignRoomType.name;

    if (this.spaceService.selectedRoom.retrievedCurrentCode.code) {
      this.currentCode.optionValue = this.spaceService.selectedRoom.retrievedCurrentCode.code + ' - ' + this.spaceService.selectedRoom.retrievedCurrentCode.description;
    }


    if (this.spaceService.selectedRoom.retrievedDesignCode.code != null) {
      this.designCode.optionValue = this.spaceService.selectedRoom.retrievedDesignCode.code + ' - ' + this.spaceService.selectedRoom.retrievedDesignCode.description;
    } else {
      this.designCode.optionValue = '';
    }

    this.roomClassificationEdit = new RoomClassification(this.spaceService.selectedRoom);
    this.setEditing(true);
    if (this.roomClassificationEdit.dmisIdRef.dmisId === null || this.roomClassificationEdit.dmisIdRef.dmisId === '') {
      this.selectedDmisId = '';
    } else {
      this.selectedDmisId = this.roomClassificationEdit.dmisIdRef.dmisId + ' - ' + this.roomClassificationEdit.dmisIdRef.facilityName;
    }

    this.initCurrentCodes(this.spaceService.selectedRoom.retrievedCurrentRoomType);
    this.initDesignCodes(this.spaceService.selectedRoom.retrievedDesignRoomType);
    this.initDmisIds();
    this.spaceService.facilityFunctionCategoryCodes = this.spaceService.removeDuplicateCategoryCodes(this.spaceService.facilityFunctionCategoryCodes);
  }

  public cancelEditRoomClassificationInfo(): void {
    this.setEditing(false);
  }

  public save(): void {
    this.saveRoomClassificationInfo();
  }

  public saveRoomClassificationInfo(): void {
    if (this.isValid()) {
      if (this.utilService.isNullOrEmpty(this.selectedCategoryCode)) {
        this.roomClassificationEdit.categoryCodeRef = new CategoryCodeRef();
      } else {
        this.roomClassificationEdit.categoryCodeRef.id = this.selectedCategoryCode.id;
      }
      // convert the selected DmisId to a DmisIdRef - BT checks that the fields are correct per the BT model
      if (this.roomClassificationEdit.dmisIdRef) {
        this.roomClassificationEdit.dmisIdRef = new DmisIdRef(this.roomClassificationEdit.dmisIdRef);
      }

      this.spaceService.updateRoomClassification(this.roomClassificationEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomClassification(room);
        this.notificationService.successMsg('Classification Information has been updated');
        this.setEditing(false);

        // refresh Room Summaries list - since Room Type and/or DMIS Name could be changed
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
      });
    }
  }

  private setRoomClassification(room: Room): void {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.displayCategoryValues(room);
  }

  public isValid(): boolean {
    return true;
  }

  private getAllRoomCodes(): Array<any> {
    const roomCodes: Array<any> = [];
    if (!this.utilService.isNullOrEmpty(this.spaceService.spaceTypes)) {
      for (let i: number = 0; i < this.spaceService.spaceTypes.length; i++) {
        const roomType: SpaceType = this.spaceService.spaceTypes[i];

        if (!this.utilService.isNullOrEmpty(roomType.subtypes)) {
          for (let j: number = 0; j < roomType.subtypes.length; j++) {
            const roomCode: SpaceCode = roomType.subtypes[j];
            roomCodes.push({
              optionValue: roomCode.code + ' - ' + roomCode.description,
              code: roomCode.code,
              roomType: roomType
            });
          }
        }
      }
    }
    return roomCodes;
  }

  private setEditing(value: boolean) {
    this.editingClassification = value;
    this.spaceService.editingAnyRoomComponent = value;
  }

  public getAssetCategory(facCodeCode: string): string {
    let facCode: FacCode = null;
    if (facCodeCode) {
      facCode = this.spaceService.facCodes.find( (el) => {
        return facCodeCode === el.code;
      });
      if (facCode) {
        this.facilityCategoryName = facCode?.facilityCategoryRef?.name;
      }
    }
    return this.facilityCategoryName ? this.facilityCategoryName : '';
  }

  public onCategoryChange(categoryCode: CategoryCode) {
    const facCodeCode = categoryCode.facCodeRef?.code;
    let facCode: FacCode = null;
    if (facCodeCode) {
      facCode = this.spaceService.facCodes.find((el) => {
        return facCodeCode === el.code;
      });
    }
    if (facCode) {
      this.facilityCategoryName = facCode.facilityCategoryRef?.name ? facCode.facilityCategoryRef.name : '';
    } else {
      this.facilityCategoryName = '';
    }
  }
}
