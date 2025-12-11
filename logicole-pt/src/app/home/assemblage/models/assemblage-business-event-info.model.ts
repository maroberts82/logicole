import {Assemblage} from './assemblage.model';
import {InvRecord} from '../../inventory/models/inv-record.model';

export class AssemblageBusinessEventInfo {

  public assemblage: Assemblage;
  public inventoryRecord: InvRecord;
  public businessEventType: string;
  public quantity: number;
  public reasonCode: string;
  public reasonText: string;
  public stratificationName: string;
  public legacyCode: string;

  constructor(obj?: any) {
    this.assemblage = obj && obj.assemblage || new Assemblage();
    this.inventoryRecord = obj && obj.inventoryRecord || new InvRecord();
    this.businessEventType = obj && obj.businessEventType || '';
    this.quantity = obj && obj.quantity || 0;
    this.reasonCode = obj && obj.reasonCode || '';
    this.reasonText = obj && obj.reasonText || '';
    this.stratificationName = obj && obj.stratificationName || '';
    this.legacyCode = obj && obj.legacyCode || '';
  }
}
