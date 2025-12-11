import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementsFormGenerationComponent} from './requirements-form-generation.component';
import {RequirementsService} from '../../../services/requirements.service';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';

describe('RequirementsFormGenerationComponent', () => {
  let component: RequirementsFormGenerationComponent;
  let fixture: ComponentFixture<RequirementsFormGenerationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [ RequirementsFormGenerationComponent ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsFormGenerationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
