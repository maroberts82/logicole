import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcCurrencyInputComponent} from './lc-currency-input.component';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';

describe('LcCurrencyInputComponent', () => {
  let component: LcCurrencyInputComponent;
  let fixture: ComponentFixture<LcCurrencyInputComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcCurrencyInputComponent],
      providers: [CurrencyPipe, LoggerService, UtilService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcCurrencyInputComponent);
    component = fixture.componentInstance;
    component.inputId = 'testInput';
    component.label = 'Test Input';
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
