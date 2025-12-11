import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Nomenclature} from '../../../models/nomenclature.model';
import {ElementConstants} from '@lc-constants/*';
import {RiskLevel} from '../../../../../classification-request/models/risk-level.model';
import {PermissionService} from '../../../../../../../services/permission.service';

@Component({
  selector: 'nomenclature-detail-main-card-view',
  templateUrl: './view.component.html',
  styles: [
  ]
})
export class NomenclatureDetailMainCardViewComponent implements OnInit {
  @Input() public nomenclature: Nomenclature = new Nomenclature();
  @Input() public riskLevelOptions: Array<RiskLevel> = [];
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  public riskLevelText: string = '';

  public canEdit: boolean = false;

  constructor(private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.riskLevelText = this.getRiskLevelText(this.nomenclature.riskLevel);
    this.checkPermissions();
  }

  private checkPermissions(): void {
    this.canEdit = this.permissionService.checkElements(ElementConstants.ASSET_NOMENCLATURE_EDIT);
  }

  public getRiskLevelText(riskLevelName: string): string {
    const riskLevel: RiskLevel = this.riskLevelOptions.find(x => x.name === riskLevelName);
    return (riskLevel)
      ? [riskLevel.code, riskLevel.name].join(' - ')
      : '';
  }

  public clickEdit() {
    this.editChange.emit(true);
  }

}
