import {Component, OnInit} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {AssetService} from '../../services/asset.service';
import {Zone} from '../../../../real-property/space/models/zone.model';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {NomenclatureDetail} from '../../../classification/nomenclature/models/nomenclature-detail.model';

@Component({
  selector: 'lc-new-equipment-asset',
  templateUrl: './new-equipment-asset.component.html',
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }]
})
export class NewEquipmentAssetComponent implements OnInit {

  constructor(public assetService: AssetService) {
  }

  public ngOnInit() {
    this.assetService.loadConditionCodes();
    this.assetService.loadFacilities();
    this.assetService.loadQaQcInspectionMethods();
    this.assetService.loadRiskFactors();
  }

  public setNomenclatureRefData(id: string) {
    this.assetService.selectedAsset.nomenclatureRef = this.findNomenclatureRef(id);
  }

  public setZoneRef(zoneName: string): void {
    const zone: Zone = this.assetService.zones.find(x => x.name === zoneName);
    const zoneRef: any = {
      description: zone.description,
      id: zone.id,
      name: zone.name
    };
    this.assetService.selectedAsset.locationInformation.zoneRef = zoneRef;
  }

  private findNomenclatureRef(id: string): NomenclatureRef {
    const nomenclatureRef: NomenclatureRef = new NomenclatureRef();

    if (id) {
      const nomenclature: NomenclatureDetail = this.assetService.nomenclature.find(x => x.id === id);
      nomenclatureRef.id = id;
      nomenclatureRef.nomenclatureCode = nomenclature.nomenclatureCode;
      nomenclatureRef.nomenclatureText = nomenclature.nomenclatureText;
    }
    return  nomenclatureRef;
  }
}
