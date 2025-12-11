import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SectionApiService} from '../../../../services/section-api.service';
import {SectionApiServiceMock} from '../../../../services/section-api.service.mock';
import {SectionService} from '../../../../services/section.service';
import {SectionServiceMock} from '../../../../services/section.service.mock';
import {Section} from '../../../models/section.model';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SectionAssetsComponent} from './section-assets.component';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('SectionAssetsComponent', () => {
  let component: SectionAssetsComponent;
  let fixture: ComponentFixture<SectionAssetsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        SectionAssetsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SectionApiService, useClass: SectionApiServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionAssetsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.section = new Section();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
