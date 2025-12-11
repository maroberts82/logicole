import {ReportEquipmentSpecification} from './report-equipment-specification.model';

export class ReportEquipment {
  public identifier: string;
  public facilitySystem: string;
  public nomenclature: string;
  public groupName: string;
  public roomNumber: string;
  public otherLocation: string;
  public riskFactor: string;
  public serialNumber: string;
  public modelNumber: string;
  public manufacturer: string;
  public condition: string;
  public serviceLifeRemaining: string;
  public engineeringId: string;
  public specification: ReportEquipmentSpecification;
  public totalSpecifications: number;
}
