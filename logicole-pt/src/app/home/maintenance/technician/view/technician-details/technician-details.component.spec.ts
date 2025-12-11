import {TechnicianDetailsComponent} from './technician-details.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TechnicianTestModule} from '../../test/technician-test.module';
import {JobClassRef, Technician, TechnicianNode} from '@lc-maintenance-technician-models';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';
import {TestBed} from '@angular/core/testing';
import {of} from 'rxjs';
import {TechnicianApiService} from '../../services/technician-api.service';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {Transition} from '@uirouter/core';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {OrganizationRef} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';
import {LcActiveInactivePipe} from '../../../../../pipes/lc-active-inactive.pipe';
import Spy = jasmine.Spy;

class TechnicianDetailsPageObject extends BasePageObject<TechnicianDetailsComponent> {

  public readonly JOB_CLASS: string = 'jobClass';
  public readonly EMPLOYEE_TYPE: string = 'employeeType';
  public readonly RANK_GRADE: string = 'rankGrade';
  public readonly TITLE: string = 'title';
  public readonly EMAIL: string = 'email';
  public readonly WORK_PHONE: string = 'workPhoneNumber';
  public readonly FULL_NAME: string = 'fullName';
  public readonly ARRIVAL_DATE: string = 'arrivalDate';
  public readonly DEPARTURE_DATE: string = 'departureDate';
  public readonly STATUS: string = 'status';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getBackButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#backButton'));
  }

  public getEditTechnicianButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#editTechnicianButton');
  }

  public getSaveTechnicianButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#saveTechnicianButton');
  }

  public getCancelTechnicianButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#cancelEditTechnicianButton');
  }
}

describe('TechnicianDetailsComponent', () => {
  let pageObject: TechnicianDetailsPageObject;
  let test: ComponentTestUtility<TechnicianDetailsComponent>;
  let technicianApiService: TechnicianApiService;
  let datePipe: DmlesDatePipe;
  let activeInactivePipe: LcActiveInactivePipe;
  let technician: Technician;
  let userProfileRef: UserProfileRef;
  let technicianNode: TechnicianNode;
  let updateTechnicianApiSpy: Spy;

  describeComponentTests(TechnicianDetailsComponent, TechnicianTestModule.forRoot(), () => {
    pageObject = new TechnicianDetailsPageObject();
    test = TestBed.inject(ComponentTestUtility);
    technicianApiService = TestBed.inject(TechnicianApiService);
    datePipe = TestBed.inject(DmlesDatePipe);
    activeInactivePipe = TestBed.inject(LcActiveInactivePipe);

    technician = new Technician();
    technician.id = 'testId';

    userProfileRef = {id: 'testUserId', fullName: 'Test user'} as UserProfileRef;
    technician.userProfileRefs.push(userProfileRef);

    const jobClassRef: JobClassRef = new JobClassRef();
    jobClassRef.code = 'test';
    jobClassRef.description = 'Testing description';

    technicianNode = new TechnicianNode();
    technicianNode.arrivalDate = new Date();
    technicianNode.departureDate = new Date();
    technicianNode.isPrimary = true;
    technicianNode.nodeRef = new OrganizationRef();
    technician.technicianNodes.push(technicianNode);
    technician.employeeType = 'testEmployeeType';
    technician.jobClassRef = jobClassRef;
    technician.fullName = 'Test user';
    technician.email = 'technican@mail.mil';
    technician.workPhoneNumber = '999';

    const transition: Transition = TestBed.inject(Transition);
    spyOn(transition, 'params').and.returnValue({'id': technician.id});
    spyOn(technicianApiService, 'findById').withArgs(technician.id).and.returnValue(of(technician));

    updateTechnicianApiSpy = spyOn(technicianApiService, 'updateTechnician').and.callThrough();
  });

  it('Should be titled as Technician Details', () => {
    test.initializeComponent();
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe('Technician Details');
  });

  it('Should navigate back When clicking Back button', () => {
    test.initializeComponent();
    pageObject.getBackButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  describe('When Read Only', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    function expectReadOnlyLabelValueToBe(field: string, label: string, value: string): void {
      const readOnlyLabelValue = pageObject.getLcReadonlyLabelValue(field);
      expect(readOnlyLabelValue.label).toEqual(label);
      expect(readOnlyLabelValue.value).toEqual(value);
    }

    it('Should display technician Full Name', () => {
      expectReadOnlyLabelValueToBe(pageObject.FULL_NAME, 'Full Name', technician.fullName);
    });

    it('Should display technician Work Phone', () => {
      expectReadOnlyLabelValueToBe(pageObject.WORK_PHONE, 'Work Phone', technician.workPhoneNumber);
    });

    it('Should display technician Email Address', () => {
      expectReadOnlyLabelValueToBe(pageObject.EMAIL, 'E-mail', technician.email);
    });

    it('Should display technician Arrival Date', () => {
      expectReadOnlyLabelValueToBe(pageObject.ARRIVAL_DATE, 'Arrival Date', '' + datePipe.transform(technician.technicianNodes[0].arrivalDate));
    });

    it('Should display technician Departure Date', () => {
      expectReadOnlyLabelValueToBe(pageObject.DEPARTURE_DATE, 'Departure Date', '' + datePipe.transform(technician.technicianNodes[0].departureDate));
    });

    it('Should display technician Job Class', () => {
      expectReadOnlyLabelValueToBe(pageObject.JOB_CLASS, 'Job Class', technician.jobClassRef.description);
    });

    it('Should display technician Employee Type', () => {
      expectReadOnlyLabelValueToBe(pageObject.EMPLOYEE_TYPE, 'Employee Type', technician.employeeType);
    });

    it('Should display technician Rank/Grade', () => {
      expectReadOnlyLabelValueToBe(pageObject.RANK_GRADE, 'Rank/Grade', technician.rankGrade);
    });

    it('Should display technician Title', () => {
      expectReadOnlyLabelValueToBe(pageObject.TITLE, 'Title', technician.title);
    });

    it('Should display technician Status', () => {
      expectReadOnlyLabelValueToBe(pageObject.STATUS, 'Status', activeInactivePipe.transform(technician.technicianNodes[0].isActive));
    });
  });

  describe('Edit Technician Button', () => {
    it('Should exist when allowed to edit technician', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(true);
      test.initializeComponent();
      expect(pageObject.getEditTechnicianButton()).toBeTruthy();
    });

    it('Should not exist when not allowed to edit technician', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(false);
      test.initializeComponent();
      expect(pageObject.getEditTechnicianButton()).toBeFalsy();
    });

    it('Should enable edit mode when clicked', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(true);
      test.initializeComponent();
      pageObject.getEditTechnicianButton().click();
      expect(test.component.isInEdit).toBeTruthy();
    });

    it('Should not exist when in edit mode', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(true);
      test.component.onEditTechnician(technician);
      test.initializeComponent();
      expect(pageObject.getEditTechnicianButton()).toBeFalsy();
    });
  });

  describe('Save Technician Button', () => {
    beforeEach(() => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(true);
      test.component.onEditTechnician(technician);
      test.initializeComponent();
    });

    it('Should not exist when not in edit mode', () => {
      test.component.isInEdit = false;
      test.detectChanges();
      expect(pageObject.getSaveTechnicianButton()).toBeFalsy();
    });

    it('Should exist when in edit mode', () => {
      expect(pageObject.getSaveTechnicianButton()).toBeTruthy();
    });


    it('Should save when valid form submitted', () => {
      spyOnProperty(test.component.technicianForm, 'valid').and.returnValue(true);
      spyOn(test.component, 'updateTechnician').and.callThrough();
      test.initializeComponent();
      pageObject.getSaveTechnicianButton().click(technician);

      expect(test.component.updateTechnician).toHaveBeenCalled();
      expect(updateTechnicianApiSpy).toHaveBeenCalled();
    });

    it('Should not save when invalid form submitted', () => {
      spyOnProperty(test.component.technicianForm, 'valid').and.returnValue(false);
      spyOn(test.component, 'updateTechnician').and.callThrough();
      pageObject.getSaveTechnicianButton().click(technician);
      expect(test.component.updateTechnician).toHaveBeenCalledTimes(0);
      expect(updateTechnicianApiSpy).toHaveBeenCalledTimes(0);
    });

    it('Should return to view mode after successful save', () => {
      spyOnProperty(test.component.technicianForm, 'valid').and.returnValue(true);
      pageObject.getSaveTechnicianButton().click();
      expect(test.component.isInEdit).toBeFalsy();
    });
  });

  describe('Cancel Edit Technician Button', () => {
    beforeEach(() => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_EDIT).and.returnValue(true);
      test.component.onEditTechnician(technician);
      test.initializeComponent();
    });

    it('Should not exist when not in edit mode', () => {
      test.component.isInEdit = false;
      test.detectChanges();
      expect(pageObject.getCancelTechnicianButton()).toBeFalsy();
    });

    it('Should exist when in edit mode', () => {
      expect(pageObject.getCancelTechnicianButton()).toBeTruthy();
    });

    it('Should return to view mode when clicked', () => {
      pageObject.getCancelTechnicianButton().click();
      expect(test.component.isInEdit).toBeFalsy();
    });
  });

  describe('Technician Edit', () => {
    beforeEach(() => {
      test.initializeComponent();
      test.component.onEditTechnician(technician);
      test.detectChanges();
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

    describe('JobClass', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcDropdown(pageObject.JOB_CLASS).isReadOnly).toBeFalsy();
      });

      it('Should be required', () => {
        expect(pageObject.getLcDropdown(pageObject.JOB_CLASS).isRequired).toBeTruthy();
      });
    });

    describe('EmployeeType', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcDropdown(pageObject.EMPLOYEE_TYPE).isReadOnly).toBeFalsy();
      });

      it('Should be required', () => {
        expect(pageObject.getLcDropdown(pageObject.EMPLOYEE_TYPE).isRequired).toBeTruthy();
      });
    });

    describe('ArrivalDate', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcDateInput(pageObject.ARRIVAL_DATE).isReadOnly).toBeFalsy();
      });

      it('Should be required', () => {
        expect(pageObject.getLcDateInput(pageObject.ARRIVAL_DATE).isRequired).toBeTruthy();
      });
    });

    describe('Status', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcSwitch(pageObject.STATUS).isDisabled).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcSwitch(pageObject.STATUS).isRequired).toBeFalsy();
      });
    });

    describe('Email', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcTextInput(pageObject.EMAIL).isReadOnly).toBeFalsy();
      });

      it('Should be required', () => {
        expect(pageObject.getLcTextInput(pageObject.EMAIL).isRequired).toBeTruthy();
      });
    });

    describe('Work Phone Number', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcTextInput(pageObject.WORK_PHONE).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcTextInput(pageObject.WORK_PHONE).isRequired).toBeFalsy();
      });
    });

    describe('DepartureDate', () => {
      beforeEach(() => {
        test.component.editTechnician.technicianNodes[0].isActive = true;
        test.detectChanges();
      });

      it('Should be editable', () => {
        expect(pageObject.getLcDateInput(pageObject.DEPARTURE_DATE).isReadOnly).toBeFalsy();
      });

      it('Should not be required when Status is Active', () => {
        expect(pageObject.getLcDateInput(pageObject.DEPARTURE_DATE).isRequired).toBeFalsy();
      });

      it('Should be required when Status is Active', () => {
        test.component.editTechnician.technicianNodes[0].isActive = false;
        test.detectChanges();
        expect(pageObject.getLcDateInput(pageObject.DEPARTURE_DATE).isRequired).toBeTruthy();
      });
    });
  });

});
