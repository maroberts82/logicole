import {TestBed} from '@angular/core/testing';

import {MaintenanceTeamNewComponent} from './maintenance-team-new.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceTeamTestModule} from '../../test/maintenance-team-test.module';
import {RouteConstants} from '@lc-constants/*';
import anything = jasmine.anything;

class MaintenanceTeamNewPageObject extends BasePageObject<MaintenanceTeamNewComponent> {
  public readonly USER_PROFILE = 'userProfile';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getCancelButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#cancelButton'));
  }

  public getSaveButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#saveButton'));
  }
}


describe('MaintenanceTeamNewComponent', () => {
  let test: ComponentTestUtility<MaintenanceTeamNewComponent>;
  let pageObject: MaintenanceTeamNewPageObject;

  describeComponentTests(MaintenanceTeamNewComponent, MaintenanceTeamTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenanceTeamNewPageObject();
    test.initializeComponent();
  });

  it('Should have card title \'New Team\'', () => {
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
  });

  it('Should navigate back When clicking Cancel button', () => {
    pageObject.getCancelButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  it('Should navigate to details page After clicking Save button for valid form', () => {
    spyOnProperty(test.component.teamForm, 'valid').and.returnValue(true);
    pageObject.getSaveButton().nativeElement.click();
    expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TEAM_DETAILS, anything(), anything());
  });
});
