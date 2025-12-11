import {SpaceCode} from '../../home/real-property/space/models/space-code.model';
import {CategoryCode} from '../../home/real-property/models/category-code.model';
import {RoomAttribute} from '../../home/real-property/space/models/room-attribute.model';

export class RoomMetadata {
  public installationName: string = '';

  public facilityNumber: string = '';
  public facilityName: string = '';

  public floorNumber: string = '';
  public floorPlanName: string = '';

  public roomId: string = '';
  public roomType: string = '';
  public roomNumber: string = '';
  public localName: string = '';
  public currentCode: SpaceCode = null;
  public designCode: SpaceCode = null;
  public categoryCode: CategoryCode = null;
  public signageName: string = '';
  public lastAuditBy: string = '';
  public lastAuditDate: Date = null;
  public isVacant: boolean = false;
  public attributes: RoomAttribute[] = [];

  public area: number = 0;
  public areaUnit: string = '';
  public perimeter: number = 0;
  public perimeterUnit: string = '';

  public meprsCode: string = '';
  public officeSymbol: string = '';
  public departmentName: string = '';

  public areaCleaned: number = 0;
  public areaCleanedUom: string = '';
  public cleaningRequirementText: string = '';
  public cleaningRequirementNumber: string = '';

  constructor(obj?: RoomMetadata) {
    this.installationName = obj && obj.installationName || '';

    this.facilityNumber = obj && obj.facilityNumber || '';
    this.facilityName = obj && obj.facilityName || '';

    this.floorNumber = obj && obj.floorNumber || '';
    this.floorPlanName = obj && obj.floorPlanName || '';

    this.roomId = obj && obj.roomId || '';
    this.roomType = obj && obj.roomType || '';
    this.roomNumber = obj && obj.roomNumber || '';
    this.localName = obj && obj.localName || '';
    this.currentCode = obj && obj.currentCode || null;
    this.designCode = obj && obj.designCode || null;
    this.categoryCode = obj && obj.categoryCode || null;
    this.signageName = obj && obj.signageName || '';
    this.lastAuditBy = obj && obj.lastAuditBy || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.isVacant = obj && obj.isVacant || false;
    this.attributes = obj && obj.attributes || [];

    this.area = obj && obj.area || 0;
    this.areaUnit = obj && obj.areaUnit || '';
    this.perimeter = obj && obj.perimeter || 0;
    this.perimeterUnit = obj && obj.perimeterUnit || '';

    this.meprsCode = obj && obj.meprsCode || '';
    this.officeSymbol = obj && obj.officeSymbol || '';
    this.departmentName = obj && obj.departmentName || '';

    this.areaCleaned = obj && obj.areaCleaned || 0;
    this.areaCleanedUom = obj && obj.areaCleanedUom || '';
    this.cleaningRequirementText = obj && obj.cleaningRequirementText || '';
  }
}

