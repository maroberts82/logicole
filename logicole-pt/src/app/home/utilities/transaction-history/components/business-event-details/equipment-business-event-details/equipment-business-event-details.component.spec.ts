import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EquipmentBusinessEventDetailsComponent } from './equipment-business-event-details.component';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';

describe('EquipmentBusinessEventDetailsComponent', () => {
  let component: EquipmentBusinessEventDetailsComponent;
  let fixture: ComponentFixture<EquipmentBusinessEventDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ EquipmentBusinessEventDetailsComponent ],
      imports: [
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService

      ]

    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentBusinessEventDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
