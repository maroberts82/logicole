import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinTextAreaPickerComponent} from './join-text-area-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextAreaInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinTextAreaPickerComponent', () => {
  let component: JoinTextAreaPickerComponent;
  let fixture: ComponentFixture<JoinTextAreaPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinTextAreaPickerComponent,
        LcTextAreaInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinTextAreaPickerComponent);
    component = fixture.componentInstance;
    component.tapId = 'test';
    component.tapLabel = 'test';
    component.tapDestinationModel = {recordIdentifier: 'A', test: 'one'};
    component.tapPropertyName = 'test';
    component.tapSourceModelList = [{recordIdentifier: 'A', test: 'one'}, {recordIdentifier: 'B', test: 'two'}];
    component.tapRows = 4;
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
