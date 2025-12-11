import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcSensitiveDataInputComponent} from './lc-sensitive-data-input.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('LcSensitiveDataInputComponent', () => {
  let component: LcSensitiveDataInputComponent;
  let fixture: ComponentFixture<LcSensitiveDataInputComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [ LcSensitiveDataInputComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [LoggerService]
    })
    .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSensitiveDataInputComponent);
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
