import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinDropDownListPickerComponent} from './join-drop-down-list-picker.component';
import {LcButtonComponent, LcSelectInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinDropDownListPickerComponent', () => {
  let component: JoinDropDownListPickerComponent;
  let fixture: ComponentFixture<JoinDropDownListPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinDropDownListPickerComponent,
        LcSelectInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinDropDownListPickerComponent);
    component = fixture.componentInstance;
    component.ddlId = 'test';
    component.ddlLabel = 'test';
    component.ddlDestinationModel = {recordIdentifier: 'A', test: 'one'};
    component.ddlPropertyName = 'test';
    component.ddlSourceModelList = [{recordIdentifier: 'A', test: 'one'}, {recordIdentifier: 'B', test: 'two'}];
    component.ddlValueList = ['one', 'two'];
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
