import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinObjectPickerComponent} from './join-object-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('JoinObjectPickerComponent', () => {
  let component: JoinObjectPickerComponent;
  let fixture: ComponentFixture<JoinObjectPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinObjectPickerComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService, {provide: UtilService, useClass: UtilServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinObjectPickerComponent);
    component = fixture.componentInstance;
    component.opId = 'test';
    component.opLabel = 'test';
    component.opDestinationModel = {recordIdentifier: 'A', testOne: 'one', testTwo: 'one'};
    component.opLabelPropertyObjectArray = [{label: 'Test One', property: 'testOne'}, {
      label: 'Test Two',
      property: 'testTwo'
    }];
    component.opSourceModelList = [{recordIdentifier: 'A', testOne: 'one', testTwo: 'one'}, {
      recordIdentifier: 'B',
      testOne: 'two',
      testTwo: 'two'
    }];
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
