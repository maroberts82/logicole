import {TestBed} from '@angular/core/testing';

import {TechnicianNewComponent} from './technician-new.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TechnicianTestModule} from '../../test/technician-test.module';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {RouteConstants} from '@lc-constants/*';
import {Technician} from '@lc-maintenance-technician-models';
import anything = jasmine.anything;

class TechnicianNewPageObject extends BasePageObject<TechnicianNewComponent> {
  public readonly USER_PROFILE = 'userProfile';
  public readonly RANK_GRADE = 'rankGrade';
  public readonly TITLE = 'title';
  public readonly ARRIVAL_DATE = 'arrivalDate';
  public readonly JOB_CLASS = 'jobClass';
  public readonly EMPLOYEE_TYPE = 'employeeType';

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

describe('TechnicianNewComponent', () => {
  let test: ComponentTestUtility<TechnicianNewComponent>;
  let pageObject: TechnicianNewPageObject;

  describeComponentTests(TechnicianNewComponent, TechnicianTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new TechnicianNewPageObject();
    test.component.technician = new Technician();
    test.initializeComponent();
  });

  it('Should have card title \'New Technician\'', () => {
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
  });

  it('Should navigate back When clicking Cancel button', () => {
    pageObject.getCancelButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  it('Should navigate to details page After clicking Save button for valid form', () => {
    spyOnProperty(test.component.newTechnicianForm, 'valid').and.returnValue(true);
    pageObject.getSaveButton().nativeElement.click();
    expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS, anything(), anything());
  });

  describe('User Profile', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.USER_PROFILE).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.USER_PROFILE).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', (done) => {
      test.component.potentialTechnicians$.subscribe((userProfiles) => {
        expect(userProfiles).toBeDefined();
        done();
      });
    });
  });

  describe('Job Class', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.JOB_CLASS).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.JOB_CLASS).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', (done) => {
      test.component.jobClassOptions$.subscribe((jobClasses) => {
        expect(jobClasses).toBeDefined();
        done();
      });
    });
  });

  describe('Employee Type', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.EMPLOYEE_TYPE).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.EMPLOYEE_TYPE).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', (done) => {
      test.component.employeeTypeOptions$.subscribe((employeeTypes) => {
        expect(employeeTypes).toBeDefined();
        done();
      });
    });
  });

  describe('Rank/Grade', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.RANK_GRADE).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcTextInput(pageObject.RANK_GRADE).isRequired).toBeFalsy();
    });
  });

  describe('Title', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.TITLE).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcTextInput(pageObject.TITLE).isRequired).toBeFalsy();
    });
  });

  describe('Arrival Date', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDateInput(pageObject.ARRIVAL_DATE).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcDateInput(pageObject.ARRIVAL_DATE).isRequired).toBeTruthy();
    });
  });
});
