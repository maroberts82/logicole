import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceProceduresBulkUpdateConfirmComponent} from './maintenance-procedures-bulk-update-confirm.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {MaintenanceProcedureBulkUpdateServiceMock} from '../../services/maintenance-procedure-bulk-update.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProcedureServiceMock} from '../../services/maintenance-procedure-service.mock';

describe('MaintenanceProceduresBulkUpdateConfirmComponent', () => {
  let component: MaintenanceProceduresBulkUpdateConfirmComponent;
  let fixture: ComponentFixture<MaintenanceProceduresBulkUpdateConfirmComponent>;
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
      declarations: [MaintenanceProceduresBulkUpdateConfirmComponent],
      providers: [
        NgForm,
        LoggerService,
        {provide: MaintenanceProcedureBulkUpdateService, useClass: MaintenanceProcedureBulkUpdateServiceMock},
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));


  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceProceduresBulkUpdateConfirmComponent);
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
