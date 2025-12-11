import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {JoinDatePickerComponent} from './join-date-picker.component';
import {LcButtonComponent, LcDateInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinDatePickerComponent', () => {
  let component: JoinDatePickerComponent;
  let fixture: ComponentFixture<JoinDatePickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BsDatepickerModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinDatePickerComponent,
        LcDateInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinDatePickerComponent);
    component = fixture.componentInstance;
    component.dpId = 'test';
    component.dpLabel = 'test';
    component.dpDestinationModel = {recordIdentifier: 'A', test: new Date()};
    component.dpPropertyName = 'test';
    component.dpSourceModelList = [{recordIdentifier: 'A', test: new Date()}, {
      recordIdentifier: 'B',
      test: new Date()
    }];
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
