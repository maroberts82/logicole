import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {Assemblage} from '../../models/assemblage.model';
import {AssemblageHeaderComponent} from './assemblage-header.component';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AuthoritativeAssemblageStagingServiceMock} from '../../services/authoritative-assemblage-staging.service.mock';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';

describe('AssemblageHeaderComponent', () => {
  let component: AssemblageHeaderComponent;
  let fixture: ComponentFixture<AssemblageHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, FormsModule, PipesModule],
      declarations: [AssemblageHeaderComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageHeaderComponent);
    component = fixture.componentInstance;
    component.assemblage = new Assemblage({type: 'Non-Standard'} as any);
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
