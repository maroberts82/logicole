import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDateRangeInputComponent} from './lc-date-range-input.component';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcDateRangeInputComponent', () => {
  let component: LcDateRangeInputComponent;
  let fixture: ComponentFixture<LcDateRangeInputComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcDateRangeInputComponent, LcButtonComponent],
      imports: [FormsModule, NgxBootstrapModule.forRoot()],
      providers: [LoggerService]
    })
    .compileComponents().then(() => {

    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDateRangeInputComponent);
    component = fixture.componentInstance;
    component.inputId = 'testDate';
    component.label = 'Test Date';

    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
