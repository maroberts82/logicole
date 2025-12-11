import {Injectable} from '@angular/core';
import {MilitaryStandard1691Summary} from '../asset-management-lookup/models/military-standard-1691-summary';
import {AuthoritativeSpaceEquipmentCriteria} from '../asset-management-lookup/models/authoritative-space-equipment-criteria';
import {SpaceEquipmentCriteria} from '../asset-management-lookup/models/space-equipment-criteria';

@Injectable()
export class AssetLookupService {

  public selectedId: string;

  public milStd1691Data: MilitaryStandard1691Summary[];
  public authoritativeSecData: AuthoritativeSpaceEquipmentCriteria[];
  public secData: SpaceEquipmentCriteria[];

  constructor() {
  }

}
