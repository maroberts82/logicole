import {TagRef} from '../../../../models/tag-ref.model';

export class RoomSummary {
  public id: string = '';
  public siteName: string = '';
  public facilityName: string = '';
  public facilityNumber: string = '';
  public floorNumber: string = '';
  public roomNumber: string = '';
  public localRoomNumber: string = '';
  public roomName: string = '';
  public roomType: string = '';
  public primaryRoomSize: number = 0.0;
  public primaryOrganizationName: string = '';
  public primaryOrganizationIdentifier: string = '';
  public primaryDepartmentName: string = '';
  public primaryDepartmentIdentifier: string = '';
  public dmisName: string = '';
  public isRoomActive: boolean = false;

  public zoneRefName: string = '';
  public lastAuditDate: Date;
  public lastAuditBy: string = '';
  public categoryCode: string = '';
  public cleaningRequirementRefName: string = '';
  public currentCode: string = '';
  public currentRoomType: string = '';
  public designCode: string = '';
  public designRoomType: string = '';
  public signageName: string = '';
  public tagRefList: Array<TagRef> = [];
  public isVacant: boolean = false;

  // PT only
  public isRoomActiveFormatted: string = '';
  public selected: boolean = false;
  public roomDropdownText: string = '';
  public primaryDepartmentDisplay: string = '';
  public primaryOrganizationDisplay: string = '';

  constructor(obj?: RoomSummary) {
    this.id = obj && obj.id || '';
    this.siteName = obj && obj.siteName || '';
    this.facilityName = obj && obj.facilityName || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.floorNumber = obj && obj.floorNumber || '';
    this.roomNumber = obj && obj.roomNumber || '';
    this.localRoomNumber = obj && obj.localRoomNumber || '';
    this.roomName = obj && obj.roomName || '';
    this.roomType = obj && obj.roomType || '';
    this.primaryRoomSize = obj && obj.primaryRoomSize || 0.0;
    this.primaryOrganizationName = obj && obj.primaryOrganizationName || '';
    this.primaryOrganizationIdentifier = obj && obj.primaryOrganizationIdentifier || '';
    this.primaryDepartmentName = obj && obj.primaryDepartmentName || '';
    this.primaryDepartmentIdentifier = obj && obj.primaryDepartmentIdentifier || '';
    this.dmisName = obj && obj.dmisName || '';
    this.isRoomActive = obj && obj.isRoomActive || false;

    this.zoneRefName = obj && obj.zoneRefName || '';
    this.lastAuditBy = obj && obj.lastAuditBy || '';
    this.lastAuditDate = obj && obj.lastAuditDate;
    this.categoryCode = obj && obj.categoryCode || '';
    this.cleaningRequirementRefName = obj && obj.cleaningRequirementRefName || '';
    this.currentCode = obj && obj.currentCode || '';
    this.currentRoomType = obj && obj.currentRoomType || '';
    this.designCode = obj && obj.designCode || '';
    this.designRoomType = obj && obj.designRoomType || '';
    this.signageName = obj && obj.signageName || '';
    this.tagRefList = obj && obj.tagRefList || [];
    this.isVacant = obj && obj.isVacant || false;

    this.isRoomActiveFormatted = obj && obj.isRoomActiveFormatted || '';
    this.selected = obj && obj.selected || false;
    this.roomDropdownText = obj && obj.roomDropdownText || '';

    this.primaryDepartmentDisplay =
      this.primaryDepartmentIdentifier
      + (this.primaryDepartmentIdentifier !== '' && this.primaryDepartmentName !== '' ? ' - ' : '')
      + this.primaryDepartmentName;

    this.primaryOrganizationDisplay =
      this.primaryOrganizationIdentifier
      + (this.primaryOrganizationIdentifier !== '' && this.primaryOrganizationName !== '' ? ' - ' : '')
      + this.primaryOrganizationName;
  }
}
