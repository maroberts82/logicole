import {Room} from './space.model';
import {SpaceTypeRef} from './space-type-ref.model';
import {CategoryCodeRef} from '../../models/category-code-ref.model';
import {DmisIdRef} from '../../models/dmis-id-ref.model';

export class RoomClassification {
  public roomId: string = '';
  public currentSpaceTypeRef: SpaceTypeRef;
  public currentCode: string = '';
  public designSpaceTypeRef: SpaceTypeRef;
  public designCode: string = '';
  public dmisIdRef: DmisIdRef;
  public categoryCodeRef: CategoryCodeRef;

  constructor(obj?: Room) {
    this.roomId = obj && obj.id || '';

    this.currentSpaceTypeRef = obj && obj.currentSpaceTypeRef || new SpaceTypeRef();
    this.currentCode = obj && obj.currentCode || '';
    this.designSpaceTypeRef = obj && obj.designSpaceTypeRef || new SpaceTypeRef();

    this.designCode = obj && obj.designCode || '';
    this.dmisIdRef = obj && obj.dmisIdRef || new DmisIdRef();
    this.categoryCodeRef = obj && obj.categoryCodeRef || new CategoryCodeRef();
  }
}
