import {Directive, Input} from '@angular/core';
import {BaseMaintenanceComponent} from '../../../components/base-maintenance/base-maintenance.component';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';

@Directive()
// tslint:disable-next-line:directive-class-suffix
export abstract class BaseMaintenanceProcedureComponent extends BaseMaintenanceComponent<MaintenanceProcedure> {
  private _maintenanceProcedure: MaintenanceProcedure;

  @Input('maintenanceProcedure')
  public set maintenanceProcedure(maintenanceProcedure: MaintenanceProcedure) {
    this._maintenanceProcedure = maintenanceProcedure;
    this.isChildInEdit = false;
  }

  public get maintenanceProcedure(): MaintenanceProcedure {
    return this._maintenanceProcedure;
  }

  public isMaintenanceProcedureAtUsersNode(userNodeId: string): boolean {
    return this.maintenanceProcedure.managedByNodeRef.id === userNodeId;
  }

  public updateModel(model: MaintenanceProcedure): void {
    this.maintenanceProcedure = model;
  }
}
