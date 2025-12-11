import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceCostComponent} from './maintenance-cost.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {EquipmentRecord} from '../../models/equipment-record.model';

describe('MaintenanceCostComponent', () => {
  let component: MaintenanceCostComponent;
  let fixture: ComponentFixture<MaintenanceCostComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MaintenanceCostComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceCostComponent);
    component = fixture.componentInstance;
    component.currentEquipmentRecord = new EquipmentRecord();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
