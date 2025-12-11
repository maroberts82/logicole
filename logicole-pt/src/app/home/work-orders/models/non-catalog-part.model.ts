import {ProvidedBy} from '../constants/provided-by.enum';

export class NonCatalogPart {
  public id: string;
  public partNumber: string;
  public partDescription: string;
  public providedBy: ProvidedBy;
  public source: string;
  public unitCost: number;
  public quantityUsed: number;
  public isMarkedForDelete: boolean = false; // PT only
  public totalCost: number; // PT only

  constructor(obj?: NonCatalogPart) {
    this.id = obj && obj.id;
    this.partNumber = obj && obj.partNumber;
    this.partDescription = obj && obj.partDescription;
    this.providedBy = obj && obj.providedBy;
    this.source = obj && obj.source;
    this.unitCost = obj && obj.unitCost;
    this.quantityUsed = obj && obj.quantityUsed;
  }

}
