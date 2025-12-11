import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageAllowanceUploadCorrectionComponent} from './assemblage-allowance-upload-correction.component';
import {LoggerService} from '@lc-logger-service';
import {AllowanceUploadApiService} from '../../services/allowance-upload-api.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {AllowanceUploadApiServiceMock} from '../../services/allowance-upload-api.service.mock';
import {FormsModule} from '@angular/forms';

describe('AssemblageAllowanceUploadCorrectionComponent', () => {
  let component: AssemblageAllowanceUploadCorrectionComponent;
  let fixture: ComponentFixture<AssemblageAllowanceUploadCorrectionComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [AssemblageAllowanceUploadCorrectionComponent],
      providers: [
        LoggerService,
        {provide: AllowanceUploadApiService, useClass: AllowanceUploadApiServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: {params: function () {return {allowanceImport: '123', allowanceItemImport: '123'};}}},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageAllowanceUploadCorrectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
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
});
