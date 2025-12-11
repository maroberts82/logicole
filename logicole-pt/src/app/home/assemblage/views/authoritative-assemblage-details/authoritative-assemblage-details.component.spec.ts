import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthoritativeAssemblageDetailsComponent} from './authoritative-assemblage-details.component';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';
import {AuthoritativeAssemblageStagingServiceMock} from '../../services/authoritative-assemblage-staging.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';

describe('AuthoritativeAssemblageDetailsComponent', () => {
  let component: AuthoritativeAssemblageDetailsComponent;
  let fixture: ComponentFixture<AuthoritativeAssemblageDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AuthoritativeAssemblageDetailsComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: {params: function () {return {id: 'xyz', type: 'Standard'};}}},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeAssemblageDetailsComponent);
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
