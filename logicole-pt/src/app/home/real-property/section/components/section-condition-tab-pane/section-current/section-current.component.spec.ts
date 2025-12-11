import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SectionCurrentComponent} from './section-current.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SectionApiService} from '../../../../services/section-api.service';
import {SectionApiServiceMock} from '../../../../services/section-api.service.mock';
import {SectionService} from '../../../../services/section.service';
import {SectionServiceMock} from '../../../../services/section.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {SectionsLookupServiceMock} from '../../../../services/sections-lookup.service.mock';

describe('SectionCurrentComponent', () => {
  let component: SectionCurrentComponent;
  let fixture: ComponentFixture<SectionCurrentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        SectionCurrentComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: SectionsLookupService, useClass: SectionsLookupServiceMock},
        {provide: SectionApiService, useClass: SectionApiServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionCurrentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
