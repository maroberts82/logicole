import {Component, Input, OnInit} from '@angular/core';
import {PermissionService} from '../../services/permission.service';
import {StateNavigationService} from '../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-maintenance-procedure-domain-selector',
  templateUrl: './lc-maintenance-procedure-domain-selector.component.html'
})
export class LcMaintenanceProcedureDomainSelectorComponent implements OnInit {
  // Common component (for now) so that it can be utilized by Asset/RealProperty Maintenance Procedures OR by MedicalEquipment Maintenance Procedures

  @Input()
  public activeFilter: string;
  public isDisplayed: boolean;

  public readonly ASSET_MAINTENANCE_PROCEDURES = ElementConstants.ASSET_MAINTENANCE_PROCEDURES;
  public readonly MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES = ElementConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES;


  constructor(private permissionService: PermissionService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    const isAllowedToViewAssetMaintProcedures = this.permissionService.checkElements(this.ASSET_MAINTENANCE_PROCEDURES);
    const isAllowedToViewMedEquipmentMaintProcedures = this.permissionService.checkElements(this.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES);

    this.isDisplayed = isAllowedToViewAssetMaintProcedures && isAllowedToViewMedEquipmentMaintProcedures;
  }

  public onSelectType(selectedType: string): void {
    const options = {location: 'replace'};

    if (selectedType === this.ASSET_MAINTENANCE_PROCEDURES) {
      this.navigationService.navigateToStateWithOptions(RouteConstants.ASSET_MAINTENANCE_PROCEDURES, options);
    } else {
      this.navigationService.navigateToStateWithOptions(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, options);
    }
  }

}
