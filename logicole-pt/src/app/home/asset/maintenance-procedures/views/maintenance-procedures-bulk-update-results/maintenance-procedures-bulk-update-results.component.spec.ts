import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceProceduresBulkUpdateResultsComponent} from './maintenance-procedures-bulk-update-results.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MaintenanceProcedureBulkUpdateServiceMock} from '../../services/maintenance-procedure-bulk-update.service.mock';

describe('MaintenanceProceduresBulkUpdateResultsComponent', () => {
  let component: MaintenanceProceduresBulkUpdateResultsComponent;
  let fixture: ComponentFixture<MaintenanceProceduresBulkUpdateResultsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [MaintenanceProceduresBulkUpdateResultsComponent],
      providers: [
        NgForm,
        LoggerService,
        {provide: MaintenanceProcedureBulkUpdateService, useClass: MaintenanceProcedureBulkUpdateServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceProceduresBulkUpdateResultsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});
