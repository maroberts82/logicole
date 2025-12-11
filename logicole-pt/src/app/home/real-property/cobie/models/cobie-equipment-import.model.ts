import {COBieComponentImport} from './cobie-component-import.model';
import {COBieTypeImport} from './cobie-type-import.model';

export class COBieEquipmentImport {
  public componentImport: COBieComponentImport;
  public typeImport: COBieTypeImport;

  // PT ONLY
  public selected: boolean = false;

  constructor(obj?: COBieEquipmentImport) {
    this.componentImport = obj && obj.componentImport || null;
    this.typeImport = obj && obj.typeImport || null;
    this.selected = obj && obj.selected || false;
  }
}
