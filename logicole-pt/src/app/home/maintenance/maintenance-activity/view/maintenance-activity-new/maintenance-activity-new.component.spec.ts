import {TestBed} from '@angular/core/testing';
import {MaintenanceActivityNewComponent} from './maintenance-activity-new.component';
import {By} from '@angular/platform-browser';
import {RouteConstants} from '@lc-constants/*';
import {DebugElement} from '@angular/core';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceActivityTestModule} from '../../test/maintenance-activity-test.module';
import anything = jasmine.anything;

class MaintenanceActivityNewComponentSpec extends BasePageObject<MaintenanceActivityNewComponent> {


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


describe('MaintenanceActivityNewComponent', () => {
  let test: ComponentTestUtility<MaintenanceActivityNewComponent>;
  let pageObject: MaintenanceActivityNewComponentSpec;

  describeComponentTests(MaintenanceActivityNewComponent, MaintenanceActivityTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenanceActivityNewComponentSpec();
    test.initializeComponent();
  });

  it('Should have card title \'New Activity\'', () => {
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
  });

  it('Should navigate back When clicking Cancel button', () => {
    pageObject.getCancelButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  it('Should navigate to details page After clicking Save button for valid form', () => {
    spyOnProperty(test.component.activityForm, 'valid').and.returnValue(true);
    pageObject.getSaveButton().nativeElement.click();
    expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_ACTIVITY_DETAILS, anything(), anything());
  });

});
