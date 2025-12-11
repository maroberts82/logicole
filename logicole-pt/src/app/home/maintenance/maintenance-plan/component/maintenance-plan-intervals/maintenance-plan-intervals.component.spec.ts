import {fakeAsync, flush, TestBed} from '@angular/core/testing';
import {MaintenancePlanIntervalsComponent} from './maintenance-plan-intervals.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {By} from '@angular/platform-browser';
import {DebugElement} from '@angular/core';
import {MaintenanceInterval, MaintenancePlan} from '@lc-asset-maintenance-models';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {LcExpandCollapseComponent} from '../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';

const SCHEDULED_MAINTENANCE_TYPE: string = 'scheduledMaintenanceType';
const IN_USE_MONTHS: string = 'inUseMonths';
const MOBILITY_MONTHS: string = 'mobilityMonths';
const STORED_MONTHS: string = 'storedMonths';

const FIELD = {
  [SCHEDULED_MAINTENANCE_TYPE]: 'Scheduled Maintenance Type',
  [IN_USE_MONTHS]: 'In-Use',
  [MOBILITY_MONTHS]: 'Mobility',
  [STORED_MONTHS]: 'Stored'
};

class MaintenancePlanIntervalsComponentPageObject extends BasePageObject<MaintenancePlanIntervalsComponentPageObject> {

  public getMaintenanceIntervals(): DebugElement[] {
    return this.fixture.debugElement.queryAll(By.css('tr[id^=maintenanceInterval]'));
  }

  public getNumberFormattedInputElement(id: string, predicate: string): DebugElement {
    return this.fixture.debugElement.query(By.css(predicate + ` [id^=${id}] input`));
  }

  public getReadOnlyElement(id: string, predicate: string): DebugElement {
    return this.fixture.debugElement.query(By.css(predicate + ` [id^=${id}]`));
  }

  public getIntervalFieldInput(field: string): DebugElement {
    return this.getNumberFormattedInputElement(field, `#maintenancePlanIntervals tbody tr:nth-child(1)`);
  }

  public getIntervalFieldReadOnly(field: string): DebugElement {
    return this.getReadOnlyElement(field, `#maintenancePlanIntervals tbody tr:nth-child(1)`);
  }

  public getTitle(): string {
    return this.fixture.debugElement.query(By.directive(LcExpandCollapseComponent))
      .injector.get(LcExpandCollapseComponent).headerTitle;
  }

  public changeFieldValue(field: string, value: number): DebugElement {
    const fieldUnderTest: DebugElement = this.getIntervalFieldInput(field);
    fieldUnderTest.nativeElement.value = value;
    fieldUnderTest.nativeElement.dispatchEvent(new Event('input', {bubbles: true, cancelable: true}));
    fieldUnderTest.nativeElement.dispatchEvent(new Event('change', {bubbles: true, cancelable: true}));
    fieldUnderTest.nativeElement.dispatchEvent(new Event('keyup'));
    this.test.detectChanges();
    return fieldUnderTest;
  }

  public getColumnHeader(id: string): DebugElement {
    return this.fixture.debugElement.query(By.css(`#maintenancePlanIntervals th#${id}Header`));
  }
}

describe('MaintenancePlanIntervalsComponent', () => {
  let test: ComponentTestUtility<MaintenancePlanIntervalsComponent>;
  let pageObject: MaintenancePlanIntervalsComponentPageObject;
  let maintenancePlanApiService: MaintenancePlanApiService;
  let interval: MaintenanceInterval;

  describeComponentTests(MaintenancePlanIntervalsComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlanIntervalsComponentPageObject();
    maintenancePlanApiService = TestBed.inject(MaintenancePlanApiService);

    test.component.maintenancePlan = new MaintenancePlan();
    test.component.maintenancePlan.id = 'testId';
    interval = {intervalType: 'inspection', inUseMonths: 0, mobilityMonths: 0, storedMonths: 0};
    test.component.maintenancePlan.maintenanceIntervals = [interval];
  });


  it('Should have a header titled Maintenance Intervals', () => {
    test.initializeComponent();
    expect(pageObject.getTitle()).toEqual('Maintenance Intervals');
  });

  it('Should list maintenance intervals When a maintenance plan is provided', () => {
    test.initializeComponent();
    expect(pageObject.getMaintenanceIntervals().length).toBe(1);
  });

  describe('When Read Only', () => {
    beforeEach(() => {
      test.component.isInEdit = false;
      test.initializeComponent();
    });

    it('Should contain In-Use value field When Maintenance Interval is Read Only', () => {
      expect(pageObject.getIntervalFieldReadOnly(IN_USE_MONTHS).nativeElement.textContent.trim()).toEqual('' + interval.inUseMonths);
    });

    it('Should contain Mobility value field When Maintenance Interval is Read Only', () => {
      expect(pageObject.getIntervalFieldReadOnly(MOBILITY_MONTHS).nativeElement.textContent.trim()).toEqual('' + interval.mobilityMonths);
    });

    it('Should contain Stored value input field When Maintenance Interval is Read Only', () => {
      expect(pageObject.getIntervalFieldReadOnly(STORED_MONTHS).nativeElement.textContent.trim()).toEqual('' + interval.storedMonths);
    });

    [SCHEDULED_MAINTENANCE_TYPE, IN_USE_MONTHS, MOBILITY_MONTHS, STORED_MONTHS].forEach((field) => {
      it('Should have column labeled ' + FIELD[field], () => {
        expect(pageObject.getColumnHeader(field).nativeElement.textContent.trim()).toBe(FIELD[field]);
      });
    });
  });

  describe('When Editable', () => {
    beforeEach(fakeAsync(() => {
      test.component.isInEdit = true;
      test.initializeComponent();
      flush();
    }));

    [IN_USE_MONTHS, MOBILITY_MONTHS, STORED_MONTHS].forEach((field) => {

      describe('Input Field: ' + FIELD[field], () => {
        it('Should set value on maintenance plan', () => {
          pageObject.changeFieldValue(field, 1);
          test.detectChanges();
          expect(test.component.maintenancePlan.maintenanceIntervals[0][field]).toEqual(1);
        });

        it('Should allow for positive integers to be entered', () => {
          pageObject.changeFieldValue(field, 1);
          expect(test.component.maintenancePlan.maintenanceIntervals[0][field]).toBe(1);
        });

        it('Should allow for a value of 0 to be entered', () => {
          pageObject.changeFieldValue(field, 0);
          expect(test.component.maintenancePlan.maintenanceIntervals[0][field]).toBe(0);
        });

        it('Should not allow for a negative integer to be entered', () => {
          pageObject.changeFieldValue(field, -1);
          test.detectChanges();
          expect(test.component.maintenancePlanForm.valid).toBeFalsy();
        });

        it('Should not allow for a decimal number to be entered', () => {
          pageObject.changeFieldValue(field, 1.1);
          test.detectChanges();
          expect(test.component.maintenancePlanForm.valid).toBeFalsy();
        });

        it('Should only allow for values less than 99', () => {
          pageObject.changeFieldValue(field, 100);
          expect(test.component.maintenancePlanForm.valid).toBeFalsy();
        });
      });
    });
  });
});


