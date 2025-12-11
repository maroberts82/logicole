import {NomenclatureRef} from "@lc-asset-classification-models";
import {AssetRef} from "@lc-asset-management-models";
import {ItemRef} from "@lc-abi-models";

export class MaintenancePlanRef {
  public nomenclatureRef: NomenclatureRef;
  public assetRef: AssetRef;
  public itemRef: ItemRef;

  constructor(obj?: MaintenancePlanRef) {
    this.nomenclatureRef = obj && obj.nomenclatureRef;
    this.assetRef = obj && obj.assetRef;
    this.itemRef = obj && obj.itemRef;
  }
}
