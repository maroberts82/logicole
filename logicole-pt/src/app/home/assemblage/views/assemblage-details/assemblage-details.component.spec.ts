import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageDetailsComponent} from './assemblage-details.component';
import {LoggerService} from '@lc-logger-service';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {NotificationService, ProfileService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ProfileServiceMock} from '../../../../services/core/profile.service.mock';

describe('AssemblageDetailsComponent', () => {
  let component: AssemblageDetailsComponent;
  let fixture: ComponentFixture<AssemblageDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AssemblageDetailsComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: Transition, useValue: { params: function () { return {id: 'xyz', type: 'Standard'}; }}}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageDetailsComponent);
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
