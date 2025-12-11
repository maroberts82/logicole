import {AuthoritativeAssemblageRef} from './authoritative-assemblage-ref.model';
import {CriticalRef} from './critical-ref.model';

export class AuthoritativeAssemblageProduct {
  public id: string = '';
  public externalReferenceNumber: number;
  public productIdentifier: string;
  public allowanceQuantity: number;
  public associatedSupportItemsOfEquipmentType: string;
  public medicalUnitAssemblageGroupCode: string;
  public criticalRef: CriticalRef;
  public criticalQuantity: number;
  public authoritativeAssemblageRef: AuthoritativeAssemblageRef;


  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.externalReferenceNumber = obj && obj.externalReferenceNumber || '';
    this.productIdentifier = obj && obj.productIdentifier || '';
    this.allowanceQuantity = obj && obj.allowanceQuantity || '';
    this.associatedSupportItemsOfEquipmentType = obj && obj.associatedSupportItemsOfEquipmentType || '';
    this.medicalUnitAssemblageGroupCode = obj && obj.medicalUnitAssemblageGroupCode || '';
    this.criticalRef = obj && obj.criticalRef || new CriticalRef();
    this.criticalQuantity = obj && obj.criticalQuantity || '';
    this.authoritativeAssemblageRef = obj && obj.authoritativeAssemblageRef || new AuthoritativeAssemblageRef();
  }
}
