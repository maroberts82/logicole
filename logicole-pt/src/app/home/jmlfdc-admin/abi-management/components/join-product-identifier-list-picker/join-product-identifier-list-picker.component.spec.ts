import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinProductIdentifierListPickerComponent} from './join-product-identifier-list-picker.component';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinProductIdentifierListPickerComponent', () => {
  let component: JoinProductIdentifierListPickerComponent;
  let fixture: ComponentFixture<JoinProductIdentifierListPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinProductIdentifierListPickerComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinProductIdentifierListPickerComponent);
    component = fixture.componentInstance;
    component.pilpId = 'test';
    component.pilpLabel = 'test';
    component.pilpDestinationModel = {recordIdentifier: 'A', test: ['one']};
    component.pilpPropertyName = 'test';
    component.pilpSourceModelList = [{recordIdentifier: 'A', test: ['one']}, {recordIdentifier: 'B', test: ['two']}];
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
