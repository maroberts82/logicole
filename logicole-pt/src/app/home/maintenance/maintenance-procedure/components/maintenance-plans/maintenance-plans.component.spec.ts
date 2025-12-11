import {TestBed} from '@angular/core/testing';

import {MaintenancePlansComponent} from './maintenance-plans.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {of} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ButtonTypeEnum} from '@lc-common-components';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';

class MaintenancePlansPageObject extends BasePageObject<MaintenancePlansComponent> {
  public getCreateNewMaintenancePlanButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#maintenancePlanDataWrapperheaderButton0'));
  }
}

describe('MaintenancePlansComponent', () => {
  let test: ComponentTestUtility<MaintenancePlansComponent>;
  let pageObject: MaintenancePlansPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(MaintenancePlansComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlansPageObject();
    test.checkElements.and.returnValue(true);

    test.component.maintenanceProcedure = new MaintenanceProcedure(
      {
        id: 'testId', procedureIdentifier: 'identifier', procedureTitle: 'title', versionNumber: 1,
        nomenclatureRef: {
          id: 'nomenclatureId', nomenclatureCode: 'nomenclatureCode', nomenclatureText: 'nomenclatureText'
        }
      } as MaintenanceProcedure);


    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.initializeComponent();
  });

  it('should call api endpoint to load maintenance plans when loaded', () => {
    spyOn(maintenanceProcedureApiService, 'getMaintenancePlansForMaintenanceProcedure').and.returnValue(of([]));
    test.component.onLoadMaintenancePlans();
    test.detectChanges();
    expect(maintenanceProcedureApiService.getMaintenancePlansForMaintenanceProcedure).toHaveBeenCalled();
  });

  it('Should not show New Maintenance Plan button when not allowed to create new', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_FROM_PROCEDURE).and.returnValue(false);
    test.initializeComponent();
    expect(pageObject.getCreateNewMaintenancePlanButton()).toBeFalsy();
  });

  it('should navigate to New Maintenance Plan when button is clicked and it is allowed', () => {
    test.component.onConfirmCreateNewMaintenancePlanClicked(ButtonTypeEnum.Yes);

    expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(
      RouteConstants.NEW_MAINTENANCE_PLAN, {
        procedureSummary: {
          id: test.component.maintenanceProcedure.id,
          procedureIdentifier: test.component.maintenanceProcedure.procedureIdentifier,
          procedureTitle: test.component.maintenanceProcedure.procedureTitle,
          versionNumber: test.component.maintenanceProcedure.versionNumber
        }
      }, {location: 'replace'});
  });

});
