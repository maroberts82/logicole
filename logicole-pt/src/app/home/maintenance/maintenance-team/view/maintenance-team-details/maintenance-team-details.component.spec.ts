import {TestBed} from '@angular/core/testing';
import {MaintenanceTeamDetailsComponent} from './maintenance-team-details.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceTeamTestModule} from '../../test/maintenance-team-test.module';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {of} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';

class MaintenanceTeamDetailsPageObject extends BasePageObject<MaintenanceTeamDetailsComponent> {
  public readonly NAME: string = 'name';
  public readonly BACK: string = 'backButton';
  public readonly DELETE: string = 'deleteButton';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }
}


describe('MaintenanceTeamDetailsComponent', () => {
  let test: ComponentTestUtility<MaintenanceTeamDetailsComponent>;
  let pageObject: MaintenanceTeamDetailsPageObject;
  let team: MaintenanceTeam;

  describeComponentTests(MaintenanceTeamDetailsComponent, MaintenanceTeamTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenanceTeamDetailsPageObject();
    const maintenanceTeamApiService: MaintenanceTeamApiService = TestBed.inject(MaintenanceTeamApiService);

    team = new MaintenanceTeam();
    team.id = 'testId';
    team.name = 'test name';
    spyOn(maintenanceTeamApiService, 'findById').and.returnValue(of(team));
    test.initializeComponent();
  });

  it('Should be titled as Team Details', () => {
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe('Team Details');
  });

  it('Should navigate back When clicking Back button', () => {
    pageObject.getButton(pageObject.BACK).click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  describe('When Read Only', () => {
    function expectReadOnlyLabelValueToBe(field: string, label: string, value: string): void {
      const readOnlyLabelValue = pageObject.getLcReadonlyLabelValue(field);
      expect(readOnlyLabelValue.label).toEqual(label);
      expect(readOnlyLabelValue.value).toEqual(value);
    }

    it('Should display team Name', () => {
      expectReadOnlyLabelValueToBe(pageObject.NAME, 'Name', team.name);
    });
  });

  describe('Delete', () => {
    it('Should be available when allowed to delete', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_EDIT).and.returnValue(true);
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_DELETE).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.DELETE)).toBeTruthy();
    });

    it('Should be NOT available when NOT allowed to delete', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_EDIT).and.returnValue(true);
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_DELETE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.DELETE)).toBeFalsy();
    });
  });
});
