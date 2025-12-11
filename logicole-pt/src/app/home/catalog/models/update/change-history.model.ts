import {FieldChange} from './field-change.model';
import {CurrentUserBtRef} from '../../../../common-components/lc-workflow/models/current-user-bt-ref.model';
import {Metadata} from '../../../../models/metadata.model';

export class ChangeHistory {
  public id: string;
  public changedRecordId: string;
  public changedBy: CurrentUserBtRef;
  public operation: string;
  public fieldChanges: Array<FieldChange>;
  public _metadata: Metadata;


  constructor(obj: ChangeHistory){
    this.id = obj && obj.id || '';
    this.changedRecordId = obj && obj.changedRecordId || '';
    this.changedBy = obj && obj.changedBy || new CurrentUserBtRef();
    this.operation = obj && obj.operation || '';
    this.fieldChanges = obj && obj.fieldChanges || [];
    this._metadata = obj && obj._metadata || new Metadata();
  }
}
