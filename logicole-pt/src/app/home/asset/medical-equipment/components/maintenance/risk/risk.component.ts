import {Component, OnDestroy, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Observable, Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {RiskLevel} from '../../../../classification-request/models/risk-level.model';
import {AssetApiService} from '../../../../asset-management/services/asset-api.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-risk',
  templateUrl: './risk.component.html'
})

export class RiskComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public equipmentCopy: Asset;
  public riskLevel: any[];
  public riskLevelOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingRiskLevels: boolean = false;
  public isRiskEditing: boolean = false;

  constructor(public assetApiService: AssetApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.loadRiskLevels();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelRiskEdit() {
    this.isRiskEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditRiskInformation() {
    this.isRiskEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveRiskInformation() {
    this.isRiskEditing = false;
  }

  // TODO: change to medicalEquipmentApiService
  private getRiskLevels(): Observable<Array<RiskLevel>> {
    return this.assetApiService.getRiskLevels();
  }

  private loadRiskLevels() {
    this.isLoadingRiskLevels = true;
    this.getRiskLevels().pipe(
      tap(() => this.isLoadingRiskLevels = false),
      takeUntil(this.destroy$)).
      subscribe(types => {
        this.riskLevel = this.utilService.sortByName(types, 'name');
        this.riskLevelOptions = this.riskLevel.map(type => {
          return {
            text: type.name,
            value: type.code
          };
      });
    });
  }
}
