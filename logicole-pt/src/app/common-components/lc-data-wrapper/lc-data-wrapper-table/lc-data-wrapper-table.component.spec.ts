import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDataWrapperTableComponent} from './lc-data-wrapper-table.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcDataWrapperTableComponent', () => {
  let component: LcDataWrapperTableComponent;
  let fixture: ComponentFixture<LcDataWrapperTableComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [LcDataWrapperTableComponent],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDataWrapperTableComponent);
    component = fixture.componentInstance;
    component.recordIdentifier = 'id';
    component.tableId = 'testTable';
    component.dataFields = [
      {name: 'firstName', label: 'First Name'},
      {name: 'lastName', label: 'Last Name'},
      {name: 'quantity', label: 'Quantity', dataType: 'number'},
      {name: 'amount', label: 'Amount', dataType: 'money'},
      {name: 'yesNo', label: 'Yes/No', dataType: 'boolean'},
      {name: 'active', label: 'Active', dataType: 'boolean', booleanTrue: 'Active', booleanFalse: 'Inactive'},
      {name: 'date', label: 'Date', dataType: 'date'},
      {name: 'date', label: 'Date Time', dataType: 'dateTime'},
      {name: 'dontShow', label: 'Dont Show', tableViewable: false},
    ];
    component.dataList = [
      {firstName: 'John', lastName: 'Doe', quantity: 2.5, amount: 1.25, yesNo: true, active: true, date: new Date()},
      {firstName: '', lastName: 'Doe', quantity: 2.5, amount: 1.25, yesNo: false, active: false, date: new Date()},
      {firstName: 'John', lastName: '', quantity: -2.5, amount: 1.25, yesNo: false, active: true, date: new Date()},
      {firstName: 'John', lastName: 'Doe', quantity: 2.5, amount: 0, yesNo: true, active: false, date: new Date()},
    ];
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
        loggerService.error(`${error}`);
      });
  }));
});
