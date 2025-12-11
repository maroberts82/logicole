import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PermissionDetailsComponent} from './permission-details.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from '../../../../../services/services.module';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {PermissionSelectionService} from '../../services/permission-selection.service';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionInformationComponent} from '../../components/permission-information/permission-information.component';
import {PermissionElementsComponent} from '../../components/permission-elements/permission-elements.component';
import {PermissionEndpointsComponent} from '../../components/permission-endpoints/permission-endpoints.component';
import {PermissionStatesComponent} from '../../components/permission-states/permission-states.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionDetailed} from '@lc-app-models';
import {PermissionSelectionServiceMock} from '../../services/permission-selection.service.mock';
import {PermissionBiReportsComponent} from '../../components/permission-bireports/permission-bi-reports.component';

describe('PermissionDetailsComponent', () => {
  let component: PermissionDetailsComponent;
  let fixture: ComponentFixture<PermissionDetailsComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule
      ],
      declarations: [
        PermissionDetailsComponent,
        PermissionInformationComponent,
        PermissionElementsComponent,
        PermissionEndpointsComponent,
        PermissionStatesComponent,
        PermissionBiReportsComponent
      ],
      providers: [
        LoggerService,
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionSelectionService, useClass: PermissionSelectionServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PermissionDetailsComponent);
    component = fixture.componentInstance;
    component.permission = new PermissionDetailed();
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
