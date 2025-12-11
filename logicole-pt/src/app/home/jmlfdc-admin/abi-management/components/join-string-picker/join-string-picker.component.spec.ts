import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStringPickerComponent} from './join-string-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('JoinStringPickerComponent', () => {
  let component: JoinStringPickerComponent;
  let fixture: ComponentFixture<JoinStringPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinStringPickerComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStringPickerComponent);
    component = fixture.componentInstance;
    component.spId = 'test';
    component.spLabel = 'test';
    component.spDestinationModel = {recordIdentifier: 'A', test: 'one'};
    component.spPropertyName = 'test';
    component.spSourceModelList = [{recordIdentifier: 'A', test: 'one'}, {recordIdentifier: 'B', test: 'two'}];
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
