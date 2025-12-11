import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Nomenclature} from '../../models/nomenclature.model';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {RiskLevel} from '../../../../classification-request/models/risk-level.model';
import {Observable, of} from 'rxjs';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';

@Component({
  selector: 'nomenclature-detail-main-card',
  templateUrl: './nomenclature-detail-main-card.component.html',
  styles: [
  ]
})
export class NomenclatureDetailMainCardComponent implements OnInit {
  @Input() public nomenclature: Nomenclature;
  @Input() public riskLevels: Array<RiskLevel> = [];
  @Output() public updatedNomenclature: EventEmitter<Nomenclature> = new EventEmitter<Nomenclature>();

  public isEditingMainCard: boolean = false;
  public riskLevelOptions$: Observable<Array<RiskLevel>> = of([]);

  constructor(private assetService: AssetService,
              private nomenclatureDetailsService: NomenclatureDetailsService) { }

  public ngOnInit(): void {
    this.loadRiskLevels();
  }

  public setEdit(isEditing: boolean): void {
    this.isEditingMainCard = isEditing;
    this.nomenclatureDetailsService.isEditingAnyComponent = isEditing;
  }

  public updateNomenclature(nomenclature: Nomenclature): void {
    this.updatedNomenclature.emit(nomenclature);
  }

  public loadRiskLevels(): void {
    this.riskLevelOptions$ = this.assetService.getRiskLevels();
  }


}
