import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStringListPickerComponent} from './join-string-list-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinStringListPickerComponent', () => {
  let component: JoinStringListPickerComponent;
  let fixture: ComponentFixture<JoinStringListPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinStringListPickerComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStringListPickerComponent);
    component = fixture.componentInstance;
    component.slpId = 'test';
    component.slpLabel = 'test';
    component.slpDestinationModel = {recordIdentifier: 'A', test: ['one']};
    component.slpPropertyName = 'test';
    component.slpSourceModelList = [{recordIdentifier: 'A', test: ['one']}, {recordIdentifier: 'B', test: ['two']}];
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
