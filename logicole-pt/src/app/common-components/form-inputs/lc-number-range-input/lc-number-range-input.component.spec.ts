import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcNumberRangeInputComponent} from './lc-number-range-input.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcNumberRangeInputComponent', () => {
  let component: LcNumberRangeInputComponent;
  let fixture: ComponentFixture<LcNumberRangeInputComponent>;

  let logger: LoggerService;
  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcNumberRangeInputComponent],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNumberRangeInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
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
