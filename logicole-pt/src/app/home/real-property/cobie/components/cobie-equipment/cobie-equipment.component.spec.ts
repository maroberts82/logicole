import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieApiServiceMock} from '../../../services/cobie-api.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {COBieEquipmentComponent} from './cobie-equipment.component';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {AssetApiService} from '../../../../asset/asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../../asset/asset-management/services/asset-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('COBieEquipmentComponent', () => {
  let component: COBieEquipmentComponent;
  let fixture: ComponentFixture<COBieEquipmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        COBieEquipmentComponent
      ],
      providers: [
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: COBieApiService, useClass: COBieApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(COBieEquipmentComponent);
    component = fixture.componentInstance;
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
