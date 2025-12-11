import {OccupantRef} from '../../real-property/space/models/occupant-ref.model';

export class ImpactOccupant {
  public id: string;
  public occupantRef: OccupantRef;
  public pointOfContact: string;
  public date: Date;

  public customerList: OccupantRef[] = [];
  public selectedCustomer: OccupantRef;
  public departmentIdNameDisplay: string;
  public serviceIdNameDisplay: string;
  public isMarkedForDelete: boolean;
  public isNewOccupant: boolean;

  public constructor(obj?: ImpactOccupant) {
    this.id = obj && obj.id;
    this.occupantRef = obj && obj.occupantRef || new OccupantRef();
    this.pointOfContact = obj && obj.pointOfContact;
    this.date = obj && obj.date;
    this.customerList = obj && obj.customerList || [];
    this.selectedCustomer = obj && obj.selectedCustomer || new OccupantRef();
    this.departmentIdNameDisplay = obj && obj.departmentIdNameDisplay || '';
    this.serviceIdNameDisplay = obj && obj.serviceIdNameDisplay || '';
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.isNewOccupant = obj && obj.isNewOccupant || false;
  }
}
