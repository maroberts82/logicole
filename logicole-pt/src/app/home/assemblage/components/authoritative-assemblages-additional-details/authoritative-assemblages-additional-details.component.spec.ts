import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AuthoritativeAssemblagesAdditionalDetailsComponent} from './authoritative-assemblages-additional-details.component';
import {LoggerService} from '@lc-logger-service';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AuthoritativeAssemblageStagingApiService} from '../../services/authoritative-assemblage-staging-api.service';
import {AuthoritativeAssemblageStagingApiServiceMock} from '../../services/authoritative-assemblage-staging-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('AuthoritativeAssemblagesAdditionalDetailsComponent', () => {
  let component: AuthoritativeAssemblagesAdditionalDetailsComponent;
  let fixture: ComponentFixture<AuthoritativeAssemblagesAdditionalDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule],
      declarations: [AuthoritativeAssemblagesAdditionalDetailsComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthoritativeAssemblageStagingApiService, useClass: AuthoritativeAssemblageStagingApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeAssemblagesAdditionalDetailsComponent);
    component = fixture.componentInstance;
    component.authoritativeAssemblage = new AuthoritativeAssemblage({id: '123'} as any);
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

