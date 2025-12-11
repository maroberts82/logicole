import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EnterpriseSourcingDetailsComponent} from './enterprise-sourcing-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {HttpTestModule} from '@lc-test-modules';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {FormsModule} from '@angular/forms';
import {Transition} from '@uirouter/angular';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {EnterpriseSourcingService} from '../../services/enterprise-sourcing.service';
import {EnterpriseSourcingServiceMock} from '../../services/enterprise-sourcing.service.mock';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {ToolsAndMaterialsComponent} from '../../../../asset/maintenance-procedures/components/tools-and-materials/tools-and-materials.component';
import {TasksComponent} from '../../../../asset/maintenance-procedures/components/tasks/tasks.component';
import {SafetyPrecautionsComponent} from '../../../../asset/maintenance-procedures/components/safety-precautions/safety-precautions.component';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {EnterpriseSourcingSearchComponent} from '../../enterprise-sourcing-search.component';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';

describe('EnterpriseSourcingDetailComponent', () => {
  let component: EnterpriseSourcingDetailsComponent;
  let fixture: ComponentFixture<EnterpriseSourcingDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        DragDropModule,
        FormsModule,
        DirectivesModule,
        BrowserAnimationsModule
      ],
      declarations: [
        EnterpriseSourcingDetailsComponent,
        TasksComponent,
        ToolsAndMaterialsComponent,
        SafetyPrecautionsComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: EnterpriseSourcingService, useClass: EnterpriseSourcingServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        SidePanelService,
        EnterpriseSourcingSearchComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EnterpriseSourcingDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

});
