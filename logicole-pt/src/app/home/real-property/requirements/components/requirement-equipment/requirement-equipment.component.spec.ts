import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RequirementEquipmentComponent} from './requirement-equipment.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Requirement} from '../../models/requirement.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FormsModule} from '@angular/forms';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AssetApiService} from '../../../../asset/asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../../asset/asset-management/services/asset-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('RequirementAssetsComponent', () => {
  let component: RequirementEquipmentComponent;
  let fixture: ComponentFixture<RequirementEquipmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        RequirementEquipmentComponent,
      ],
      providers: [
        LoggerService,
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementEquipmentComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.requirement = new Requirement();
    component.requirement.id = 'xyz';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
