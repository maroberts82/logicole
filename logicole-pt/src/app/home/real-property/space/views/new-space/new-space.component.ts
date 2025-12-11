import {Component, OnDestroy, ViewChild} from '@angular/core';
import {SpaceDetailsComponent} from '../space-details/space-details.component';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SpaceService} from '../../../services/space.service';
import {Room} from '../../models/space.model';
import {RoomHeader} from '../../models/room-header.model';
import {RoomClassification} from '../../models/room-classification.model';
import {RoomMeasurement} from '../../models/room-measurement.model';
import {RouteConstants} from '@lc-constants/*';
import {Facility} from '../../../models/facility.model';
import {CleaningRequirementRef} from '../../models/cleaning-requirement-ref.model';
import {FacilityService} from '../../../services/facility.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RoomAdditional} from '../../models/room-additional.model';
import {RoomCleaningRequirement} from '../../models/room-cleaning-requirement.model';
import {OccupantSummary} from '../../models/occupant-summary.model';
import {RoomOccupancy} from '../../models/room-occupancy.model';
import {DmisIdRef} from '../../../models/dmis-id-ref.model';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-new-space',
  templateUrl: './new-space.component.html',
})
export class NewSpaceComponent implements OnDestroy {
  @ViewChild('newSpaceDetails', {static: true}) public newSpaceDetails: SpaceDetailsComponent;

  public newRoom: Room = new Room();
  public selectedFacilityEdit: Facility = new Facility();
  public roomHeaderEdit: RoomHeader = new RoomHeader();
  public roomClassificationEdit: RoomClassification = new RoomClassification();
  public roomMeasurementEdit: RoomMeasurement = new RoomMeasurement();
  public roomOccupancyEdit: Array<OccupantSummary> = [];
  public roomAdditionalEdit: RoomAdditional = new RoomAdditional();
  public roomCustomFieldValuesEdit: CustomFieldValue[] = [];
  public roomCleaningRequirementEdit: RoomCleaningRequirement = new RoomCleaningRequirement();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public utilService: UtilService,
              public facilityService: FacilityService,
              public spaceService: SpaceService) {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelCreateRoom() {
    this.spaceService.editingAnyRoomComponent = false;
    this.spaceService.addingNewSpaceLikeSelectedSpace = false;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT);
  }

  public createRoom() {
    if (this.allChildComponentsAreValid()) {
      this.retrieveDataFromChildComponents();

      // convert the selected DmisId to a DmisIdRef - BT checks that the fields are correct per the BT model
      if (this.newRoom.dmisIdRef) {
        this.newRoom.dmisIdRef = new DmisIdRef(this.newRoom.dmisIdRef);
      }
      // convert the selected cleaningReqmt to a cleaningReqmtRef - BT checks that the fields are correct per the BT model
      if (this.newRoom.cleaningReq.cleaningReqmtRef) {
        this.newRoom.cleaningReq.cleaningReqmtRef = new CleaningRequirementRef(this.newRoom.cleaningReq.cleaningReqmtRef);
      }

      this.logger.debug(`createRoom() this.newRoom = ${JSON.stringify(this.newRoom)}`);
      this.spaceService.createRoom(this.newRoom).pipe(takeUntil(this.destroy$)).subscribe(createdRoom => {
        this.spaceService.selectedRoom = new Room(createdRoom);
        this.logger.debug(`createRoom this.spaceService.selectedRoom = ${JSON.stringify(this.spaceService.selectedRoom)}`);
        this.notificationService.successMsg('Room ' + this.spaceService.selectedRoom.localName + ' has been created');

        this.spaceService.updateRoomOccupancy(this.spaceService.selectedRoom.id, this.roomOccupancyEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
          this.spaceService.getRoomById(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(room => {
            this.spaceService.selectedRoom = new Room(room);
            this.spaceService.retrieveRoomOccupants();
            this.spaceService.determineRetrievedCategoryCode(this.spaceService.selectedRoom.categoryCodeRef.id);
            this.spaceService.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.spaceService.selectedRoom.currentSpaceTypeRef);
            this.newSpaceDetails.spaceCore.spaceClassification.currentRoomType = this.spaceService.selectedRoom.retrievedCurrentRoomType.name;
            this.newSpaceDetails.spaceCore.spaceClassification.currentCode.optionValue =
              this.spaceService.selectedRoom.retrievedCurrentCode.code + ' - ' + this.spaceService.selectedRoom.retrievedCurrentCode.description;
            this.newSpaceDetails.spaceCore.spaceClassification.designRoomType = this.spaceService.selectedRoom.retrievedDesignRoomType.name;
            if (!this.utilService.isNullOrEmpty(this.newSpaceDetails.spaceCore.spaceClassification.designCode)) {
              this.newSpaceDetails.spaceCore.spaceClassification.designCode.optionValue =
                this.spaceService.selectedRoom.retrievedDesignCode.code + ' - ' + this.spaceService.selectedRoom.retrievedDesignCode.description;
            }
            this.spaceService.addingNewSpaceLikeSelectedSpace = false;
            this.spaceService.editingAnyRoomComponent = false;
            this.spaceService.refreshSpaceManagementDataRequired$.next(true);
            this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_VIEW);
          }, () => {
            this.newSpaceDetails.spaceCore.spaceCustomFieldValues.getAllCustomFieldValuesCallback.emit();
          });
        }, () => {
          this.newSpaceDetails.spaceCore.spaceCustomFieldValues.getAllCustomFieldValuesCallback.emit();
        });
      }, error => {
        this.notificationService.errorMsg('Room ' + this.spaceService.selectedRoom.localName + ' could not be created');
        this.newSpaceDetails.spaceCore.spaceCustomFieldValues.getAllCustomFieldValuesCallback.emit();
      });
    }
  }

  // TODO: Needs to be refactored.
  private allChildComponentsAreValid(): boolean {
    let valid: boolean = false;
    // check one child component at a time - so errors are caught in user-friendly top-to-bottom order
    if (this.newSpaceDetails.isValid()) {
      if (this.newSpaceDetails.spaceCore.spaceClassification.isValid()) {
        if (this.newSpaceDetails.spaceCore.spaceMeasurement.isValid()) {
          if (this.newSpaceDetails.spaceCore.spaceOccupancy.isValid()) {
            if (this.newSpaceDetails.spaceCore.spaceAdditional.isValid()) {
              if (this.newSpaceDetails.spaceCore.spaceCustomFieldValues.isValid()) {
                if (this.newSpaceDetails.spaceCore.spaceCleaningRequirements.isValid()) {
                  valid = true;
                } else {
                  valid = false;
                }
              } else {
                valid = false;
              }
            } else {
              valid = false;
            }
          } else {
            valid = false;
          }
        } else {
          valid = false;
        }
      } else {
        valid = false;
      }
    } else {
      valid = false;
    }
    return valid;
  }

  private retrieveDataFromChildComponents() {
    // initialize
    this.selectedFacilityEdit = new Facility();
    this.roomHeaderEdit = new RoomHeader();
    this.roomClassificationEdit = new RoomClassification();
    this.roomMeasurementEdit = new RoomMeasurement();
    this.roomOccupancyEdit = [];
    this.roomAdditionalEdit = new RoomAdditional();
    this.roomCleaningRequirementEdit = new RoomCleaningRequirement();
    this.selectedFacilityEdit = new Facility(this.facilityService.selectedFacility);
    this.roomHeaderEdit = this.newSpaceDetails.getRoomHeaderEdit();
    this.roomClassificationEdit = this.newSpaceDetails.spaceCore.spaceClassification.getRoomClassificationEdit();
    this.roomMeasurementEdit = this.newSpaceDetails.spaceCore.spaceMeasurement.spaceRoomMeasurementEdit;
    this.roomOccupancyEdit = this.newSpaceDetails.spaceCore.spaceOccupancy.roomOccupancyEdit;
    this.roomAdditionalEdit = this.newSpaceDetails.spaceCore.spaceAdditional.getRoomAdditionalEdit();
    this.newSpaceDetails.spaceCore.spaceCustomFieldValues.stripNullAndEmptyCustomFieldValues();
    this.roomCustomFieldValuesEdit = this.newSpaceDetails.spaceCore.spaceCustomFieldValues.customFieldValuesEdit;
    this.roomCleaningRequirementEdit = this.newSpaceDetails.spaceCore.spaceCleaningRequirements.getRoomCleaningRequirementEdit();

    // build up the newRoom
    this.newRoom = new Room();
    this.newRoom.localName = this.roomHeaderEdit.localName;

    this.newRoom.identifier = this.roomHeaderEdit.identifier;
    this.newRoom.currentSpaceTypeRef = this.roomClassificationEdit.currentSpaceTypeRef;
    this.newRoom.currentCode = this.roomClassificationEdit.currentCode;
    this.newRoom.designSpaceTypeRef = this.roomClassificationEdit.designSpaceTypeRef;
    this.newRoom.designCode = this.roomClassificationEdit.designCode;
    this.newRoom.floorRef = this.roomHeaderEdit.floorRef;
    this.newRoom.facilityRef = this.newSpaceDetails.locationHierarchyContainer.facility.facilityRef;
    this.newRoom.zoneRefs = this.newSpaceDetails.roomHeaderEdit.zoneRefs;
    this.newRoom.categoryCodeRef = this.roomClassificationEdit.categoryCodeRef;
    this.newRoom.dmisIdRef = this.roomClassificationEdit.dmisIdRef;
    this.newRoom.localNumber = this.roomHeaderEdit.localNumber;
    this.newRoom.isRecordActive = this.roomHeaderEdit.isRecordActive;
    this.newRoom.measurement = this.roomMeasurementEdit;

    this.newRoom.occupants = [];
    for (let i = 0; i < this.roomOccupancyEdit.length; i++) {
      const newOccupant = new RoomOccupancy();
      newOccupant.isPrimary = this.roomOccupancyEdit[i].isPrimary;
      newOccupant.sharedSpace = this.roomOccupancyEdit[i].sharedSpace;
      newOccupant.occupantRef.customerId = this.roomOccupancyEdit[i].customerId;
      newOccupant.occupantRef.customerName = this.roomOccupancyEdit[i].customerName;
      newOccupant.occupantRef.id = this.roomOccupancyEdit[i].occupantId;
      newOccupant.occupantRef.meprsCode = this.roomOccupancyEdit[i].meprsCode;
    }

    this.newRoom.tagRefList = this.roomAdditionalEdit.tagRefList;
    this.newRoom.signageName = this.roomAdditionalEdit.signageName;
    this.newRoom.isVacant = this.roomAdditionalEdit.isVacant;
    this.newRoom.customFieldValues = this.roomCustomFieldValuesEdit;
    this.newRoom.cleaningReq.areaCleanedUom = this.roomCleaningRequirementEdit.areaCleanedUom;
    this.newRoom.cleaningReq.areaCleaned = this.roomCleaningRequirementEdit.areaCleaned;
    this.newRoom.cleaningReq.cleaningReqmtContact = this.roomCleaningRequirementEdit.cleaningReqmtContact;
    this.newRoom.cleaningReq.cleaningReqmtRef = this.roomCleaningRequirementEdit.cleaningReqmtRef;
    this.newRoom.cleaningReq.scheduledTime = this.roomCleaningRequirementEdit.scheduledTime;

    // delete the properties added to the Room model for PT-only use
    delete this.newRoom.retrievedCategoryCode;
    delete this.newRoom.retrievedCurrentRoomType;
    delete this.newRoom.retrievedCurrentCode;
    delete this.newRoom.retrievedDesignRoomType;
    delete this.newRoom.retrievedDesignCode;
    delete this.newRoom.retrievedOccupants;
    delete this.newRoom.isRoomActiveFormatted;

    // set a variable that is needed when we switch back to Room View mode - used by alternative breadcrumbs
    this.spaceService.selectedFacilityOnRoomManagementView = this.selectedFacilityEdit;
  }
}
