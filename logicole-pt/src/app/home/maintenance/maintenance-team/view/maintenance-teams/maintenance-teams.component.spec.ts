import {TestBed} from '@angular/core/testing';

import {MaintenanceTeamsComponent} from './maintenance-teams.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MaintenanceTeamTestModule} from '../../test/maintenance-team-test.module';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {of} from 'rxjs';
import Spy = jasmine.Spy;

class MaintenanceTeamsPageObject extends BasePageObject<MaintenanceTeamsComponent> {
  public getNewButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#newTeamButton'));
  }

  public getRefreshButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#refresh_maintenanceTeamDataWrapper');
  }
}


describe('MaintenanceTeamsComponent', () => {
  let test: ComponentTestUtility<MaintenanceTeamsComponent>;
  let pageObject: MaintenanceTeamsPageObject;
  let getMaintenanceTeams: Spy;

  describeComponentTests(MaintenanceTeamsComponent, MaintenanceTeamTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenanceTeamsPageObject();

    const maintenanceTeamApiService: MaintenanceTeamApiService = TestBed.inject(MaintenanceTeamApiService);
    getMaintenanceTeams = spyOn(maintenanceTeamApiService, 'getMaintenanceTeams').and.returnValue(of([]));
  });

  describe('New Team Button', () => {
    it('Should navigate to new team When clicked', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_CREATE).and.returnValue(true);
      test.initializeComponent();
      pageObject.getNewButton().nativeElement.click();
      expect(test.navigateToState).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TEAM_NEW);
    });

    it('Should not exist when NOT allowed to create a team', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TEAM_CREATE).and.returnValue(false);
      test.initializeComponent();
      expect(pageObject.getNewButton()).toBeFalsy();
    });
  });

  describe('Team Results', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should load records When initialized', () => {
      expect(getMaintenanceTeams).toHaveBeenCalled();
    });

    describe('Refresh Button', () => {
      it('Should Exist', () => {
        expect(pageObject.getRefreshButton()).toBeTruthy();
      });
    });

    it('Should navigate to detail page when trying to view Team details', () => {
      const id = '123';
      test.component.viewTeam(id);
      expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TEAM_DETAILS, {id});
    });
  });
});
