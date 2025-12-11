import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DdForm1391Component} from './dd-form1391.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../../directives/directives.module';
import {NgxBarcodeModule} from 'ngx-barcode';
import {LcHtmlReportService} from '../../../../../../common-components/lc-html-report/services/lc-html-report.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {RequirementsService} from '../../../../services/requirements.service';
import {RequirementServiceMock} from '../../../../services/requirements.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('DdForm1391Component', () => {
  let component: DdForm1391Component;
  let fixture: ComponentFixture<DdForm1391Component>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        NgxBarcodeModule
      ],
      declarations: [DdForm1391Component],
      providers: [
        LoggerService,
        LcHtmlReportService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DdForm1391Component);
    component = fixture.componentInstance;
    component.requirementIds = [];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
